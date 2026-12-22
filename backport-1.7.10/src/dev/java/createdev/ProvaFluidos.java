package createdev;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.dispenser.BlockSource;
import com.akashic.modern.core.dispenser.DefaultDispenseItemBehavior;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.capabilities.Capabilities;
import com.akashic.modern.neoforge.capabilities.CapabilityHooks;
import com.akashic.modern.neoforge.fluids.BaseFlowingFluid;
import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandler;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandlerItem;
import com.akashic.modern.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import com.akashic.modern.world.item.DispensibleContainerItem;
import com.akashic.modern.world.item.ModernBucketItem;
import com.akashic.modern.world.level.block.DispenserBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.levelgen.structure.BoundingBox;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.FluidEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Confere no servidor um fluido como o mel do Create: balde, ejetor, escoamento e o que sobra depois de recarregar. */
public final class ProvaFluidos {

    private static final class Registrate extends AbstractRegistrate<Registrate> {

        Registrate() {
            super("createdev");
        }
    }

    private static final Registrate REGISTRATE = new Registrate();

    static final FluidEntry<BaseFlowingFluid.Flowing> MEL = REGISTRATE.fluid("mel", textura("still"), textura("flow"))
        .properties(
            p -> p.viscosity(2000)
                .density(1400))
        .fluidProperties(
            p -> p.levelDecreasePerBlock(2)
                .tickRate(5)
                .slopeFindDistance(3)
                .explosionResistance(100))
        .block()
        .build()
        .bucket()
        .build()
        .register();

    private static ResourceLocation textura(String kind) {
        return new ResourceLocation("create", "fluid/honey_" + kind);
    }

    private static final int Y = 200;
    /** Tempo de sobra para o fluido chegar até onde vai. */
    private static final int WAIT = 100;

    private final WorldServer world = MinecraftServer.getServer().worldServers[0];
    // Longe do começo do mundo, onde a EventCheck põe e tira blocos.
    private final BlockPos center = new BlockPos(world.getSpawnPoint().posX + 64, Y, world.getSpawnPoint().posZ);
    private final ProvaAgua agua = new ProvaAgua();
    private final ProvaNado nado = new ProvaNado();
    private int ticks;

    static void registrar() {
        REGISTRATE.registerAll();
        for (RegistryEntry<Block, Block> entry : REGISTRATE.getAll(Registries.BLOCK))
            if (entry.get() instanceof ModernBlock block) block.finishRegistration();
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        ticks++;
        if (ticks == 1) {
            ProvaVizinhos.rodar();
            ProvaAusentes.rodar();
            agua.comecar();
            ProvaNado.registrar();
            nado.comecar();
            recarregado();
            baldeNoItem();
            montar();
            baldeNaMao();
            ejetor();
            derramar();
            parar();
        }
        if (ticks == WAIT) {
            escoamento();
            parado();
            Prova.resumo("fluidos");
            agua.terminar();
            nado.terminar();
            new ProvaPortal().comecar();
            Prova.resumo("portais");
            ProvaCorais.rodar();
            ProvaReinicio.rodar();
        }
    }

    static BlockState fonte() {
        return FluidState.source(MEL.get())
            .createLegacyBlock();
    }

    static ModernBucketItem balde() {
        return (ModernBucketItem) MEL.get()
            .getBucket();
    }

    /** O fluido que a rodada anterior deixou no mundo tem de ter voltado do disco como estava. */
    private void recarregado() {
        if (world.getBlock(center.getX(), Y - 1, center.getZ()) != Blocks.stone) {
            System.out.println("CREATEDEV mundo sem a rodada anterior: rode de novo para conferir a gravação");
            return;
        }
        niveis("depois de recarregar");
    }

    /** Enquanto o ponto de entrada do mod não chama o carregamento completo, a prova liga as capacidades sozinha. */
    private static void ligarCapacidades() {
        try {
            CapabilityHooks.init();
        } catch (IllegalStateException alreadyDone) {}
    }

    private void baldeNoItem() {
        ligarCapacidades();
        ItemStack empty = new ItemStack(Items.bucket);
        IFluidHandlerItem handler = empty.getCapability(Capabilities.FluidHandler.ITEM);
        Prova.igual("tanque do balde", handler.getClass(), FluidBucketWrapper.class);
        FluidStack mel = new FluidStack(MEL.get().getSource(), 1000);
        Prova.igual("encher o balde", handler.fill(mel, IFluidHandler.FluidAction.EXECUTE), 1000);
        Prova.igual("balde cheio", handler.getContainer().getItem(), balde());
        Prova.igual("conteúdo do balde", handler.getFluidInTank(0).getFluid(), MEL.get().getSource());
        Prova.igual("esvaziar o balde", handler.drain(1000, IFluidHandler.FluidAction.EXECUTE).getAmount(), 1000);
        Prova.igual("balde esvaziado", handler.getContainer().getItem(), Items.bucket);
        Prova.igual("sobra do balde na bancada", balde().getContainerItem(new ItemStack(balde())).getItem(), Items.bucket);
        Prova.igual("balde de água", ((com.akashic.modern.world.item.BucketItem) (Object) Items.water_bucket).content(), Fluids.WATER);
    }

    /** Um chão de pedra limpo, longe de tudo. */
    private void montar() {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -1, -8), center.offset(24, 4, 8)))
            world.setBlock(pos.getX(), pos.getY(), pos.getZ(), pos.getY() == Y - 1 ? Blocks.stone : Blocks.air, 0, 2);
    }

    private void baldeNaMao() {
        BlockPos pos = center.offset(16, 0, 0);
        FakePlayer player = FakePlayerFactory.getMinecraft(world);
        player.setPositionAndRotation(pos.getX() + 0.5, Y + 1, pos.getZ() + 0.5, 0, 90);
        ItemStack left = usar(player, new ItemStack(balde()));
        Prova.igual("mel posto com o balde", world.getFluidState(pos), FluidState.source(MEL.get()));
        Prova.igual("balde depois de pôr", left.getItem(), Items.bucket);
        left = usar(player, new ItemStack(Items.bucket, 3));
        Prova.igual("mel tirado com o balde", world.getFluidState(pos).isEmpty(), true);
        Prova.igual("baldes vazios que sobraram", left.getItem() + " x" + left.stackSize, Items.bucket + " x2");
        Prova.igual("balde cheio no inventário", player.inventory.hasItem(balde()), true);
        player.inventory.clearInventory(null, -1);
        // Um tufo de mato dá lugar ao fluido; um bloco inteiro, não.
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.tallgrass, 1, 2);
        Prova.igual("mel aceito no mato", balde().emptyContents(null, world, pos, null), true);
        Prova.igual("mel no lugar do mato", world.getFluidState(pos).isSource(), true);
        Prova.igual("mel recusado na pedra", balde().emptyContents(null, world, pos.below(), null), false);
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.air, 0, 2);
    }

    private ItemStack usar(FakePlayer player, ItemStack stack) {
        player.setCurrentItemOrArmor(0, stack);
        ItemStack left = stack.useItemRightClick(world, player);
        player.setCurrentItemOrArmor(0, null);
        return left;
    }

    private void ejetor() {
        BlockPos pos = center.offset(16, 0, 5);
        BlockPos front = pos.offset(1, 0, 0);
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.dispenser, 0, 2);
        // Ao ser posto, o ejetor escolhe sozinho para onde olhar.
        world.setBlockMetadataWithNotify(pos.getX(), Y, pos.getZ(), 5, 2);
        TileEntityDispenser dispenser = (TileEntityDispenser) world.getTileEntity(pos.getX(), Y, pos.getZ());

        DispenserBlock.registerBehavior(balde(), ESVAZIAR);
        dispenser.setInventorySlotContents(0, new ItemStack(Items.bucket));
        world.setBlock(front, FluidState.source(MEL.get()).createLegacyBlock(), 2);
        ejetar(pos);
        Prova.igual("mel tirado pelo ejetor", world.getFluidState(front).isEmpty(), true);
        Prova.igual("balde no ejetor", item(dispenser), balde());

        ejetar(pos);
        Prova.igual("mel posto pelo ejetor", world.getFluidState(front).isSource(), true);
        Prova.igual("balde esvaziado no ejetor", item(dispenser), Items.bucket);

        // Com mais de um balde na pilha, o cheio vai para outro lugar do ejetor e nada some.
        dispenser.setInventorySlotContents(0, new ItemStack(Items.bucket, 3));
        ejetar(pos);
        Prova.igual("baldes que sobram na pilha", dispenser.getStackInSlot(0).stackSize, 2);
        Prova.igual("balde cheio ao lado da pilha", dispenser.getStackInSlot(1).getItem(), balde());

        // Fora dos blocos do port, vale o que o jogo sempre fez.
        dispenser.setInventorySlotContents(1, null);
        dispenser.setInventorySlotContents(0, new ItemStack(Items.bucket));
        world.setBlock(front.getX(), Y, front.getZ(), Blocks.water, 0, 2);
        ejetar(pos);
        Prova.igual("água tirada pelo ejetor", item(dispenser), Items.water_bucket);

        dispenser.setInventorySlotContents(0, null);
        world.setBlock(front.getX(), Y, front.getZ(), Blocks.air, 0, 2);
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.air, 0, 2);
    }

    /** O mesmo que o Create registra para os baldes dele. */
    private static final DefaultDispenseItemBehavior ESVAZIAR = new DefaultDispenseItemBehavior() {

        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            BlockPos pos = source.pos()
                .relative(
                    source.state()
                        .getValue(DispenserBlock.FACING));
            return ((DispensibleContainerItem) stack.getItem()).emptyContents(null, source.level(), pos, null, stack)
                ? new ItemStack(Items.bucket)
                : new DefaultDispenseItemBehavior().dispense(source, stack);
        }
    };

    private void ejetar(BlockPos pos) {
        Blocks.dispenser.updateTick(world, pos.getX(), pos.getY(), pos.getZ(), world.rand);
    }

    private static Item item(TileEntityDispenser dispenser) {
        ItemStack stack = dispenser.getStackInSlot(0);
        return stack == null ? null : stack.getItem();
    }

    private void derramar() {
        balde().emptyContents(null, world, center, null);
    }

    /** A polia de mangueira enche e cancela o escoamento, para o lago não transbordar enquanto ela trabalha. */
    private void parar() {
        for (int i = 0; i < 2; i++) {
            BlockPos pos = center.offset(16, 0, -6 + 4 * i);
            world.setBlock(pos, (i == 0 ? Blocks.water : MEL.get().getSource().getBlock()).defaultBlockState(), 2 | 16);
            Prova.igual("agendado " + i, world.getFluidTicks().hasScheduledTick(pos, world.getFluidState(pos).getType()), true);
            world.getFluidTicks()
                .clearArea(new BoundingBox(pos));
            Prova.igual("cancelado " + i, world.getFluidTicks().hasScheduledTick(pos, world.getFluidState(pos).getType()), false);
        }
    }

    private void parado() {
        for (int i = 0; i < 2; i++) {
            BlockPos pos = center.offset(16, 0, -6 + 4 * i);
            Prova.igual("fonte parada " + i, world.getFluidState(pos).isSource(), true);
            Prova.igual("nada escorreu " + i, world.getFluidState(pos.offset(1, 0, 0)).isEmpty(), true);
            world.setBlock(pos.offset(-1, 0, 0), Blocks.stone.defaultBlockState(), 3);
            Prova.igual("acorda com uma mudança ao lado " + i, world.getFluidTicks().hasScheduledTick(pos, world.getFluidState(pos).getType()), true);
        }
    }

    private void escoamento() {
        niveis("depois de escoar");
    }

    /** Fonte no meio e, com perda de 2 por bloco, níveis 6, 4 e 2 em volta. Nada além disso. */
    private void niveis(String when) {
        int[] expected = { 8, 6, 4, 2, 0 };
        for (int i = 0; i < expected.length; i++) for (BlockPos pos : List
            .of(center.offset(i, 0, 0), center.offset(-i, 0, 0), center.offset(0, 0, i), center.offset(0, 0, -i)))
            Prova.igual("nível a " + i + " da fonte " + when, world.getFluidState(pos).getAmount(), expected[i]);
        Prova.igual("nível na diagonal " + when, world.getFluidState(center.offset(1, 0, 1)).getAmount(), 4);
        Prova.igual("fonte " + when, world.getFluidState(center).isSource(), true);
    }
}
