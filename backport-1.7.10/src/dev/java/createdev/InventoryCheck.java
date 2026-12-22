package createdev;

import java.util.Arrays;
import java.util.Random;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.tick.ServerTickEvent;
import com.akashic.modern.neoforge.items.ItemStackHandler;

import createdev.TestMachine.Machine;

/**
 * Confere se um funil e um cano de outro mod tratam as máquinas do port como inventários e tanques, sem perder nem
 * duplicar nada. Uso: {@code FICAR=20 dev/servidor.sh -Dcreatedev.inventory=true}; rode duas vezes para conferir também o
 * que ficou gravado no mundo.
 */
final class InventoryCheck extends EventScript {

    private static final int FLOOR = 210;
    private static final int DOWN = 0;
    private static final int UP = 1;
    private static final int NORTH = 2;
    private static final int EAST = 5;

    private final WorldServer world;
    private final int x;
    private final int z;

    private InventoryCheck(WorldServer world) {
        this.world = world;
        x = world.getSpawnPoint().posX;
        z = world.getSpawnPoint().posZ;
    }

    static void run(MinecraftServer server) {
        InventoryCheck check = new InventoryCheck(server.worldServerForDimension(0));
        check.plan();
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, e -> check.tick());
    }

    private Machine machine(int dx) {
        world.setBlock(x + dx, FLOOR, z, Blocks.air, 0, 3);
        world.setBlock(x + dx, FLOOR, z, TestMachine.block.get(), 0, 3);
        return (Machine) world.getTileEntity(x + dx, FLOOR, z);
    }

    private TileEntityHopper hopper(int dx, int dy) {
        world.setBlock(x + dx, FLOOR + dy, z, Blocks.hopper, 0, 3);
        return (TileEntityHopper) world.getTileEntity(x + dx, FLOOR + dy, z);
    }

    private static int count(ItemStackHandler items) {
        int n = 0;
        for (ItemStack stack : items.getStacks()) if (!stack.isEmpty()) n += stack.stackSize;
        return n;
    }

    private static int count(TileEntityHopper hopper, Item item) {
        int n = 0;
        for (int i = 0; i < hopper.getSizeInventory(); i++) {
            ItemStack stack = hopper.getStackInSlot(i);
            if (stack != null && stack.getItem() == item) n += stack.stackSize;
        }
        return n;
    }

    private static int returned(Machine m) {
        NBTTagCompound kept = m.getPersistentData()
            .getCompoundTag("create_layer:returned");
        int n = 0;
        for (Object key : kept.func_150296_c())
            n += ItemStack.loadItemStackFromNBT(kept.getCompoundTag((String) key)).stackSize;
        return n;
    }

    private static int total(Machine m) {
        return count(m.input) + count(m.output) + count(m.plain) + returned(m);
    }

    private void plan() {
        step(1, () -> {
            if (world.getTileEntity(x + 20, FLOOR, z) instanceof Machine old) {
                System.out.println("CREATEDEV conferindo o mundo gravado");
                same("o que ficou guardado voltou do disco", 5, returned(old));
                same("e aparece no espaço", 5, old.getStackInSlot(old.getAccessibleSlotsFromSide(DOWN)[0]).stackSize);
            }
        });
        slots();
        hoppers();
        writing();
        random();
        fluids();
        step(0, () -> {
            for (int dx = 0; dx < 16; dx++)
                for (int dy = -1; dy <= 1; dy++) world.setBlock(x + dx, FLOOR + dy, z, Blocks.air, 0, 3);
            for (Object e : world.getEntitiesWithinAABB(EntityItem.class, around())) ((EntityItem) e).setDead();
            Machine kept = machine(20);
            kept.output.setStackInSlot(0, new ItemStack(Items.apple, 5));
            int slot = kept.getAccessibleSlotsFromSide(DOWN)[0];
            ItemStack before = kept.getStackInSlot(slot)
                .copy();
            kept.decrStackSize(slot, 5);
            kept.setInventorySlotContents(slot, before);
        });
    }

    private AxisAlignedBB around() {
        return AxisAlignedBB.getBoundingBox(x - 4, FLOOR - 10, z - 4, x + 26, FLOOR + 6, z + 5);
    }

    private void slots() {
        step(1, () -> {
            Machine m = machine(0);
            same("espaços por cima", "[0]", Arrays.toString(m.getAccessibleSlotsFromSide(UP)));
            same("espaços por baixo", "[1, 2, 3]", Arrays.toString(m.getAccessibleSlotsFromSide(DOWN)));
            same("espaços a leste", "[4, 5]", Arrays.toString(m.getAccessibleSlotsFromSide(EAST)));
            same("nenhum ao norte", "[]", Arrays.toString(m.getAccessibleSlotsFromSide(NORTH)));
            same("tamanho", 6, m.getSizeInventory());
            ItemStack apple = new ItemStack(Items.apple, 64);
            check("entra por cima", m.canInsertItem(0, apple, UP));
            check("não entra por baixo", !m.canInsertItem(1, apple, DOWN));
            check("nem no espaço de outro lado", !m.canInsertItem(0, apple, DOWN));
            m.setInventorySlotContents(0, new ItemStack(Items.apple, 10));
            same("entrou", 10, count(m.input));
            check("com algo dentro não entra mais", !m.canInsertItem(0, new ItemStack(Items.apple), UP));
            check("e não sai por cima", !m.canExtractItem(0, apple, UP));
            m.output.setStackInSlot(1, new ItemStack(Items.bone, 7));
            check("sai por baixo", m.canExtractItem(2, m.getStackInSlot(2), DOWN));
            check("outro item não sai", !m.canExtractItem(2, apple, DOWN));
            same("tirou", 3, m.decrStackSize(2, 3).stackSize);
            same("ficou", 4, count(m.output));
            check("espaço vazio é nulo", m.getStackInSlot(1) == null);
        });
    }

    private void hoppers() {
        Machine[] m = new Machine[3];
        TileEntityHopper[] h = new TileEntityHopper[4];
        step(120, () -> {
            m[0] = machine(4);
            m[0].output.setStackInSlot(0, new ItemStack(Items.bone, 9));
            h[0] = hopper(4, 1);
            h[0].setInventorySlotContents(0, new ItemStack(Items.apple, 5));
            h[1] = hopper(4, -1);
            // Tem espaço, mas não para o que a máquina oferece.
            m[1] = machine(8);
            m[1].output.setStackInSlot(0, new ItemStack(Items.bone, 9));
            h[2] = hopper(8, -1);
            for (int i = 0; i < 5; i++) h[2].setInventorySlotContents(i, new ItemStack(Items.apple, 1));
            m[2] = machine(12);
            m[2].plain.setStackInSlot(0, new ItemStack(Items.bone, 9));
            h[3] = hopper(12, -1);
        });
        step(1, () -> {
            same("o funil de cima entregou uma", 1, count(m[0].input));
            same("e ficou com o resto", 4, count(h[0], Items.apple));
            same("o funil de baixo levou tudo", 9, count(h[1], Items.bone));
            same("e a saída esvaziou", 0, count(m[0].output));
            same("sem lugar, o funil não tira nada", 9, count(m[1].output));
            same("nem deixa nada guardado", 0, returned(m[1]));
            same("e não pega de outro lado", 9, count(m[2].plain));
        });
    }

    private void writing() {
        step(1, () -> {
            Machine m = machine(0);
            m.output.setStackInSlot(0, new ItemStack(Items.bone, 64));
            ItemStack before = m.getStackInSlot(1)
                .copy();
            m.decrStackSize(1, 1);
            m.setInventorySlotContents(1, before);
            same("devolvido a quem só entrega: nada some", 64, total(m));
            same("o devolvido fica guardado", 1, returned(m));
            same("e sai antes do resto", 1, m.decrStackSize(1, 64).stackSize);
            same("depois sai o resto", 63, m.decrStackSize(1, 64).stackSize);
            same("e acabou", 0, total(m));

            m.plain.setStackInSlot(0, new ItemStack(Items.bone, 64));
            before = m.getStackInSlot(4)
                .copy();
            m.decrStackSize(4, 1);
            m.setInventorySlotContents(4, before);
            same("num inventário comum volta para o lugar", 64, count(m.plain));

            m.output.setStackInSlot(2, new ItemStack(Items.apple, 20));
            ItemStack live = m.getStackInSlot(3);
            live.stackSize -= 8;
            m.markDirty();
            same("tirado direto da pilha", 12, count(m.output));
            live.stackSize = 0;
            m.markDirty();
            same("e zerado", 0, count(m.output));

            m.output.setStackInSlot(0, new ItemStack(Items.apple, 5));
            before = m.getStackInSlot(1)
                .copy();
            m.decrStackSize(1, 5);
            m.setInventorySlotContents(1, before);
            NBTTagCompound saved = new NBTTagCompound();
            m.writeToNBT(saved);
            Machine again = machine(2);
            again.getStackInSlot(1);
            again.readFromNBT(saved);
            same("o guardado é gravado", 5, returned(again));
            same("e lido", 5, again.getStackInSlot(1).stackSize);

            world.removeTileEntity(x + 2, FLOOR, z);
            for (Object e : world.getEntitiesWithinAABB(EntityItem.class, around())) ((EntityItem) e).setDead();
            world.setBlockToAir(x, FLOOR, z);
            int fell = 0;
            for (Object e : world.getEntitiesWithinAABB(EntityItem.class, around())) {
                ItemStack stack = ((EntityItem) e).getEntityItem();
                if (stack.getItem() == Items.apple) fell += stack.stackSize;
            }
            same("e cai no chão com o bloco quebrado", 5, fell);
        });
    }

    /** Um cano qualquer, com os três jeitos de mexer num inventário, contra um saco que também conta. */
    private void random() {
        for (int round = 0; round < 40; round++) {
            int seed = round;
            step(1, () -> {
                Random random = new Random(seed);
                Machine m = machine(0);
                Item[] kinds = { Items.apple, Items.bone, Items.ender_pearl };
                int bag = 5000;
                int all = bag;
                String wrong = null;
                for (int i = 0; i < 1500 && wrong == null; i++) {
                    int side = random.nextInt(6);
                    int[] slots = m.getAccessibleSlotsFromSide(side);
                    if (slots.length == 0) continue;
                    int slot = slots[random.nextInt(slots.length)];
                    if (random.nextInt(20) == 0) craft(m);
                    switch (random.nextInt(4)) {
                        case 0 -> bag -= insert(m, slot, side, new ItemStack(kinds[random.nextInt(3)], 1 + random.nextInt(16)));
                        case 1 -> bag += extract(m, slot, side, 1 + random.nextInt(64), random);
                        case 2 -> {
                            ItemStack there = m.getStackInSlot(slot);
                            if (there == null || !m.canExtractItem(slot, there, side)) continue;
                            int n = 1 + random.nextInt(there.stackSize);
                            there.stackSize -= n;
                            if (there.stackSize == 0) m.setInventorySlotContents(slot, null);
                            m.markDirty();
                            bag += n;
                        }
                        default -> {
                            ItemStack there = m.getStackInSlot(slot);
                            if (there == null || !m.canExtractItem(slot, there, side)) continue;
                            m.setInventorySlotContents(slot, null);
                            bag += there.stackSize;
                        }
                    }
                    if (bag + total(m) != all) wrong = "passo " + i + ": " + (bag + total(m) - all);
                }
                same("conta fechada na rodada " + seed, null, wrong);
            });
        }
    }

    /** A máquina trabalha por conta própria: o que entrou vira saída. */
    private static void craft(Machine m) {
        ItemStack in = m.input.getStackInSlot(0);
        if (in.isEmpty()) return;
        ItemStackHandler to = in.stackSize % 2 == 0 ? m.output : m.plain;
        for (int i = 0; i < to.getSlots(); i++) if (to.getStackInSlot(i)
            .isEmpty()) {
                to.setStackInSlot(i, in.copy());
                m.input.setStackInSlot(0, com.akashic.modern.world.item.ItemStacks.EMPTY);
                return;
            }
    }

    private static int insert(ISidedInventory to, int slot, int side, ItemStack stack) {
        if (!to.canInsertItem(slot, stack, side)) return 0;
        ItemStack there = to.getStackInSlot(slot);
        int room = Math.min(to.getInventoryStackLimit(), stack.getMaxStackSize()) - (there == null ? 0 : there.stackSize);
        int moved = Math.min(room, stack.stackSize);
        if (there == null) {
            stack.stackSize = moved;
            to.setInventorySlotContents(slot, stack);
        } else there.stackSize += moved;
        to.markDirty();
        return moved;
    }

    private static int extract(ISidedInventory from, int slot, int side, int amount, Random random) {
        ItemStack there = from.getStackInSlot(slot);
        if (there == null || !from.canExtractItem(slot, there, side)) return 0;
        ItemStack before = there.copy();
        ItemStack taken = from.decrStackSize(slot, amount);
        if (random.nextInt(3) == 0) {
            from.setInventorySlotContents(slot, before);
            return 0;
        }
        return taken == null ? 0 : taken.stackSize;
    }

    private void fluids() {
        step(1, () -> {
            Machine m = machine(0);
            FluidStack water = new FluidStack(FluidRegistry.WATER, 1500);
            same("fluido simulado", 1500, m.fill(ForgeDirection.UP, water, false));
            same("não entrou", 0, m.tank.getFluidAmount());
            same("fluido posto", 1500, m.fill(ForgeDirection.UP, water, true));
            same("ao norte não há tanque", 0, m.fill(ForgeDirection.NORTH, water, true));
            same("nem informação", 0, m.getTankInfo(ForgeDirection.NORTH).length);
            same("capacidade", 4000, m.getTankInfo(ForgeDirection.UNKNOWN)[0].capacity);
            same("quantidade", 1500, m.getTankInfo(ForgeDirection.DOWN)[0].fluid.amount);
            check("sai água", m.canDrain(ForgeDirection.DOWN, FluidRegistry.WATER));
            check("não sai lava", !m.canDrain(ForgeDirection.DOWN, FluidRegistry.LAVA));
            check("lava não é tirada", m.drain(ForgeDirection.DOWN, new FluidStack(FluidRegistry.LAVA, 10), true) == null);
            same("tirado", 1000, m.drain(ForgeDirection.DOWN, 1000, true).amount);
            same("sobrou", 500, m.tank.getFluidAmount());
        });
    }
}
