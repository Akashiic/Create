package createdev;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.capabilities.Capabilities;
import com.akashic.modern.neoforge.capabilities.LegacyItemAccess;
import com.akashic.modern.neoforge.capabilities.LegacyItemView;
import com.akashic.modern.neoforge.capabilities.LegacyTankAccess;
import com.akashic.modern.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.akashic.modern.neoforge.fluids.capability.templates.FluidTank;
import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.neoforge.items.ItemStackHandler;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.neoforge.registries.DeferredRegister;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.fml.common.Mod;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.block.EntityBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

/**
 * Máquina com as mesmas manias das do Create, para testar os canos dos outros mods sem depender dele: por cima só entra, e
 * só com o espaço vazio; por baixo só sai; a leste sai de um inventário comum que não aceita nada; ao norte não há nada.
 */
@Mod("createdevmachine")
public final class TestMachine {

    static final boolean ON = Boolean.getBoolean("createdev.inventory");

    static DeferredHolder<Block, MachineBlock> block;
    static DeferredHolder<BlockEntityType<?>, BlockEntityType<Machine>> type;

    public TestMachine(IEventBus bus) {
        if (!ON) return;
        DeferredRegister<Block> blocks = DeferredRegister.create(Registries.BLOCK, "createdevmachine");
        DeferredRegister<BlockEntityType<?>> types = DeferredRegister
            .create(Registries.BLOCK_ENTITY_TYPE, "createdevmachine");
        block = blocks.register("machine", () -> new MachineBlock(ModernBlock.Properties.of()));
        type = types.register(
            "machine",
            () -> BlockEntityType.Builder.<Machine>of(Machine::new, block.get())
                .build(null));
        blocks.register(bus);
        types.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type.get(), Machine::items);
            event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                type.get(),
                (be, side) -> side == Direction.NORTH ? null : be.tank);
        });
    }

    static final class MachineBlock extends ModernBlock implements EntityBlock {

        MachineBlock(Properties properties) {
            super(properties);
        }

        @Override
        public TileEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new Machine(pos, state);
        }
    }

    static final class Machine extends ModernBlockEntity implements LegacyItemAccess, LegacyTankAccess {

        final ItemStackHandler input = new ItemStackHandler(1);
        final ItemStackHandler output = new ItemStackHandler(3);
        final ItemStackHandler plain = new ItemStackHandler(2) {

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                return stack;
            }
        };
        final FluidTank tank = new FluidTank(4000);

        private final IItemHandler top = new OneWay(input, true);
        private final IItemHandler bottom = new OneWay(output, false);
        private LegacyItemView view;

        Machine(BlockPos pos, BlockState state) {
            super(type.get(), pos, state);
        }

        @Override
        public LegacyItemView port$items() {
            if (view == null) view = new LegacyItemView(this);
            return view;
        }

        IItemHandler items(Direction side) {
            if (side == null || side == Direction.UP) return top;
            return side == Direction.DOWN ? bottom : side == Direction.EAST ? plain : null;
        }

        @Override
        protected void saveAdditional(NBTTagCompound tag) {
            super.saveAdditional(tag);
            tag.setTag("Input", input.serializeNBT());
            tag.setTag("Output", output.serializeNBT());
            tag.setTag("Plain", plain.serializeNBT());
        }

        @Override
        protected void loadAdditional(NBTTagCompound tag) {
            super.loadAdditional(tag);
            input.deserializeNBT(tag.getCompoundTag("Input"));
            output.deserializeNBT(tag.getCompoundTag("Output"));
            plain.deserializeNBT(tag.getCompoundTag("Plain"));
        }
    }

    /** Só entrada, com o espaço vazio, ou só saída. Não deixa escrever direto. */
    private record OneWay(ItemStackHandler inside, boolean in) implements IItemHandler {

        @Override
        public int getSlots() {
            return inside.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inside.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return in && inside.getStackInSlot(slot)
                .isEmpty() ? inside.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return in ? ItemStacks.EMPTY : inside.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inside.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return in;
        }
    }
}
