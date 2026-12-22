package createdev;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSapling;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Vec3i;
import com.akashic.modern.world.level.block.EntityBlock;
import com.akashic.modern.world.level.block.state.BlockState;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Confere no servidor os mundos virtuais do Catnip e do Create: o que se põe de um jeito se lê do outro, e nada chega ao
 * mundo de verdade. Precisa do Create no jar, por isso as classes são achadas pelo nome.
 */
public class VirtualWorldCheck {

    private static final String CATNIP = "net.createmod.catnip.levelWrappers.";

    private final Map<String, Boolean> results = new HashMap<>();
    private int loads;

    public static void run(MinecraftServer server) {
        VirtualWorldCheck check = new VirtualWorldCheck();
        MinecraftForge.EVENT_BUS.register(check);
        try {
            check.all(server.worldServerForDimension(0));
        } catch (Throwable e) {
            System.out.println("CREATEDEV mundos virtuais FALHOU: " + e);
            e.printStackTrace(System.out);
        }
        MinecraftForge.EVENT_BUS.unregister(check);
        long failed = check.results.values()
            .stream()
            .filter(ok -> !ok)
            .count();
        System.out.println("CREATEDEV mundos virtuais: " + check.results.size() + " conferidos, " + failed + " errados");
    }

    @SubscribeEvent
    public void onLoad(WorldEvent.Load event) {
        loads++;
    }

    private void check(String what, boolean ok) {
        results.put(what, ok);
        if (!ok) System.out.println("CREATEDEV mundos virtuais ERRADO: " + what);
    }

    private static World create(String type, World origin) throws ReflectiveOperationException {
        return (World) Class.forName(type)
            .getConstructor(World.class)
            .newInstance(origin);
    }

    private void all(WorldServer real) throws ReflectiveOperationException {
        int chunks = real.theChunkProviderServer.getLoadedChunkCount();
        long start = System.nanoTime();
        for (int i = 0; i < 1000; i++) create(CATNIP + "WrappedLevel", real);
        System.out.println("CREATEDEV mundos virtuais: 1000 criados em " + (System.nanoTime() - start) / 1000000 + " ms");

        schematic(real);
        tree(real);
        wrapped(real);
        render(real);

        check("a dimensão continua sendo a de verdade", DimensionManager.getWorld(0) == real);
        check("a dimensão continua ligada ao mundo dela", real.provider.worldObj == real);
        check("nenhum aviso de mundo novo", loads == 0);
        check("nenhum chunk carregado", real.theChunkProviderServer.getLoadedChunkCount() == chunks);
    }

    private void schematic(World real) throws ReflectiveOperationException {
        World level = create(CATNIP + "SchematicLevel", real);
        BlockPos far = new BlockPos(30000, 70, 30000);
        level.setBlock(far, Blocks.wool.defaultBlockState()
            .withMeta(14), 3);
        check("moderno para antigo", level.getBlock(30000, 70, 30000) == Blocks.wool);
        check("metadata", level.getBlockMetadata(30000, 70, 30000) == 14);
        level.setBlock(30001, 70, 30000, Blocks.chest, 3, 3);
        BlockPos chestPos = new BlockPos(30001, 70, 30000);
        check("antigo para moderno", level.getBlockState(chestPos)
            .equals(BlockState.of(Blocks.chest, 3)));
        TileEntity be = level.getTileEntity(30001, 70, 30000);
        check("entidade do baú", be instanceof TileEntityChest && be == level.getBlockEntity(chestPos));
        check("mundo e lugar da entidade", be.getWorldObj() == level && be.xCoord == 30001 && be.yCoord == 70);
        check("a entidade lê o seu bloco", be.getBlockMetadata() == 3 && be.getBlockType() == Blocks.chest);
        ((TileEntityChest) be).setInventorySlotContents(2, new ItemStack(Items.apple, 5));
        check("a entidade fica guardada", ((TileEntityChest) level.getBlockEntity(chestPos)).getStackInSlot(2).stackSize == 5);
        check("o chunk responde igual", level.getChunkFromBlockCoords(30001, 30000)
            .getBlock(30001 & 15, 70, 30000 & 15) == Blocks.chest);
        level.setBlockMetadataWithNotify(30001, 70, 30000, 4, 3);
        check("trocar só o metadata mantém a entidade", level.getTileEntity(30001, 70, 30000) == be
            && level.getBlockMetadata(30001, 70, 30000) == 4);

        MovingObjectPosition hit = level.rayTraceBlocks(
            Vec3.createVectorHelper(29995.5, 70.5, 30000.5),
            Vec3.createVectorHelper(30005.5, 70.5, 30000.5));
        check("mirar", hit != null && hit.blockX == 30000);
        check("colisão", level.func_147461_a(AxisAlignedBB.getBoundingBox(30000, 70, 30000, 30002, 71, 30001))
            .size() == 2);
        check("luz cheia", level.getBlockLightValue(30000, 71, 30000) == 15);

        level.setBlockToAir(30001, 70, 30000);
        check("tirar o bloco", level.isAirBlock(30001, 70, 30000) && level.getBlockEntity(chestPos) == null);
        level.setBlock(30002, 70, 30000, Blocks.lit_furnace, 2, 3);
        check("a fornalha acesa aparece apagada", level.getBlock(30002, 70, 30000) == Blocks.furnace);
        check("as entidades não vão para o mundo", level.spawnEntityInWorld(new EntityItem(level)));

        for (Object o : Block.blockRegistry) {
            if (!(o instanceof EntityBlock)) continue;
            BlockPos pos = far.above(2);
            level.setBlock(pos, BlockState.of((Block) o), 3);
            TileEntity ours = level.getTileEntity(30000, 72, 30000);
            check("entidade de " + Block.blockRegistry.getNameForObject(o),
                ours != null && ours.getWorldObj() == level && ours.getBlockPos()
                    .equals(pos) && ours == level.getBlockEntity(pos));
            level.setBlockToAir(30000, 72, 30000);
        }
    }

    private void tree(WorldServer real) throws ReflectiveOperationException {
        World level = create(CATNIP + "PlacementSimulationServerLevel", real);
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) level.setBlock(x, 9, z, Blocks.dirt, 0, 3);
        level.setBlock(0, 10, 0, Blocks.sapling, 0, 3);
        ((BlockSapling) Blocks.sapling).func_149878_d(level, 0, 10, 0, new Random(1));
        check("árvore de mentira", level.getBlock(0, 11, 0) == Blocks.log && level.getBlock(1, 14, 0) == Blocks.leaves);
    }

    private void wrapped(WorldServer real) throws ReflectiveOperationException {
        World level = create(CATNIP + "WrappedLevel", real);
        int x = real.getSpawnPoint().posX, z = real.getSpawnPoint().posZ;
        Block before = real.getBlock(x, 200, z);
        int meta = real.getBlockMetadata(x, 200, z);
        level.setBlock(x, 200, z, Blocks.chest, 2, 2);
        check("repassa o bloco", real.getBlock(x, 200, z) == Blocks.chest && level.getBlock(x, 200, z) == Blocks.chest);
        check("repassa a entidade", level.getTileEntity(x, 200, z) == real.getTileEntity(x, 200, z)
            && real.getTileEntity(x, 200, z) != null);
        level.setBlock(x, 200, z, before, meta, 2);
        check("o bioma é o de verdade", level.getBiomeGenForCoords(x, z) == real.getBiomeGenForCoords(x, z));
        check("a hora é a de verdade", level.getWorldTime() == real.getWorldTime());
    }

    private void render(WorldServer real) throws ReflectiveOperationException {
        Runnable nothing = () -> {};
        World level = (World) Class.forName("com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld")
            .getConstructor(World.class, int.class, int.class, Vec3i.class, Runnable.class)
            .newInstance(real, -20, 40, new Vec3i(0, 0, 0), nothing);
        level.setBlock(0, -5, 0, Blocks.glowstone, 0, 0);
        level.setBlock(2, -5, 0, Blocks.stone, 0, 0);
        level.getClass()
            .getMethod("runLightEngine")
            .invoke(level);
        check("bloco abaixo da altura zero", level.getBlock(0, -5, 0) == Blocks.glowstone);
        check("luz ao lado", level.getSavedLightValue(EnumSkyBlock.Block, 1, -5, 0) == 14);
        check("luz que contorna a pedra", level.getSavedLightValue(EnumSkyBlock.Block, 3, -5, 0) == 10);
        check("dentro da pedra é escuro", level.getSavedLightValue(EnumSkyBlock.Block, 2, -5, 0) == 0);
    }
}
