package createdev;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.fluids.FluidInteractionRegistry;
import com.akashic.modern.world.level.material.Fluids;

/** Confere quem cai no fluido de teste e o encontro dele com a água e a lava do jogo. */
final class ProvaNado {

    private static final int Y = 240;

    private final WorldServer world = MinecraftServer.getServer().worldServers[0];
    private final BlockPos pool = new BlockPos(world.getSpawnPoint().posX - 60, Y, world.getSpawnPoint().posZ);
    private final BlockPos water = pool.offset(0, 0, 20);
    private final BlockPos above = pool.offset(0, 0, 30);
    private final BlockPos lava = pool.offset(0, 0, -20);

    static void registrar() {
        FluidInteractionRegistry.addInteraction(
            Fluids.LAVA.getFluidType(),
            new FluidInteractionRegistry.InteractionInformation(
                ProvaFluidos.MEL.get()
                    .getFluidType(),
                state -> (state.isSource() ? Blocks.obsidian : Blocks.netherrack).defaultBlockState()));
    }

    void comecar() {
        tanque(pool, 3);
        nadar();
        afogar();
        item();
        cair();
        encontros();
    }

    private void bloco(BlockPos at, Block block) {
        world.setBlock(at.getX(), at.getY(), at.getZ(), block, 0, 2);
    }

    /** Um poço de 3 por 3 com fluido parado até {@code depth} blocos. */
    private void tanque(BlockPos at, int depth) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = -1; y <= depth + 1; y++) {
            boolean wall = y < 0 || Math.abs(x) == 2 || Math.abs(z) == 2;
            if (wall) bloco(at.offset(x, y, z), Blocks.stone);
            else if (y < depth) world.setBlock(at.offset(x, y, z), ProvaFluidos.fonte(), 2);
            else bloco(at.offset(x, y, z), Blocks.air);
        }
    }

    private <T extends Entity> T em(T entity, double y) {
        entity.setLocationAndAngles(pool.getX() + 0.5, Y + y, pool.getZ() + 0.5, 0, 0);
        return entity;
    }

    private void nadar() {
        EntityPig pig = em(new EntityPig(world), 0.1);
        for (int i = 0; i < 100; i++) pig.onUpdate();
        Prova.igual("o porco nada até a superfície do mel", pig.boundingBox.minY > Y + 1.8, true);
        Prova.igual("o porco não sai voando", pig.boundingBox.minY < Y + 3.5, true);
        Prova.igual("o porco respira na superfície", pig.getHealth(), pig.getMaxHealth());
    }

    private void afogar() {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) bloco(pool.offset(x, 2, z), Blocks.stone);
        EntityPig pig = em(new EntityPig(world), 0.1);
        for (int i = 0; i < 330; i++) pig.onUpdate();
        Prova.igual("o porco preso no mel se afoga", pig.getHealth() < pig.getMaxHealth(), true);
        tanque(pool, 3);
    }

    private void item() {
        EntityItem item = em(new EntityItem(world, 0, 0, 0, new ItemStack(Items.apple)), 0.5);
        for (int i = 0; i < 200; i++) item.onUpdate();
        Prova.igual("o item boia no mel", item.boundingBox.minY > Y + 2.3, true);
        Prova.igual("o item fica na superfície", item.boundingBox.minY < Y + 3.2, true);
    }

    private void cair() {
        EntityPig pig = em(new EntityPig(world), 9);
        for (int i = 0; i < 60; i++) pig.onUpdate();
        Prova.igual("o mel amortece a queda", pig.getHealth(), pig.getMaxHealth());
    }

    /** A água não empurra o mel para o lado, mas o substitui quando cai em cima. A lava ao lado do mel endurece. */
    private void encontros() {
        for (BlockPos at : new BlockPos[] { water, above, lava }) for (int x = -1; x <= 2; x++)
            for (int z = -1; z <= 1; z++) for (int y = -1; y <= 1; y++) {
                boolean hole = z == 0 && (x == 0 || x == 1) && y >= 0;
                bloco(at.offset(x, y, z), hole ? Blocks.air : Blocks.stone);
            }
        world.setBlock(water, ProvaFluidos.fonte(), 3);
        world.setBlock(water.getX() + 1, Y, water.getZ(), Blocks.flowing_water, 0, 3);
        world.setBlock(above, ProvaFluidos.fonte(), 3);
        bloco(above.offset(1, 0, 0), Blocks.stone);
        bloco(above.offset(1, 1, 0), Blocks.stone);
        world.setBlock(above.getX(), Y + 1, above.getZ(), Blocks.flowing_water, 0, 3);
        world.setBlock(lava.getX() + 1, Y, lava.getZ(), Blocks.flowing_lava, 0, 3);
        world.setBlock(lava, ProvaFluidos.fonte(), 3);
    }

    void terminar() {
        Prova.igual("a água não toma o lugar do mel ao lado", world.getBlockState(water), ProvaFluidos.fonte());
        Prova.igual(
            "a água cai no lugar do mel",
            world.getFluidState(above)
                .getType()
                .isSame(Fluids.WATER),
            true);
        Prova.igual("a lava vira obsidiana ao lado do mel", world.getBlock(lava.getX() + 1, Y, lava.getZ()), Blocks.obsidian);
        Prova.igual("o mel fica depois da reação", world.getBlockState(lava), ProvaFluidos.fonte());
        Prova.resumo("fluidos com criaturas e lava");
    }
}
