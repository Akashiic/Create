package createdev;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.world.item.crafting.RecipeManager;
import com.akashic.modern.world.level.block.LightningRodBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/** Confere no servidor os blocos do jogo moderno que o port traz por conta própria. */
final class ProvaAusentes {

    private static final int Y = 220;

    private final WorldServer world = MinecraftServer.getServer().worldServers[0];
    private final BlockPos pos = new BlockPos(world.getSpawnPoint().posX, Y, world.getSpawnPoint().posZ);
    private final Random random = new Random(7);

    private ProvaAusentes() {}

    static void rodar() {
        ProvaAusentes prova = new ProvaAusentes();
        prova.nomes();
        prova.paraRaios();
        prova.coral();
        prova.limpar();
        Prova.resumo("blocos ausentes");
    }

    private void limpar() {
        for (int x = -2; x <= 2; x++) for (int y = -2; y <= 2; y++) for (int z = -2; z <= 2; z++)
            world.setBlock(pos.getX() + x, Y + y, pos.getZ() + z, Blocks.air, 0, 2);
    }

    private static Block moderno(String name) {
        return Flattening.block(name);
    }

    /** Cada nome moderno leva a um bloco de verdade, com item e algo que caia dele. */
    private void nomes() {
        for (String name : new String[] { "dried_kelp_block", "dripstone_block", "lightning_rod", "tube_coral",
            "brain_coral", "bubble_coral", "fire_coral", "horn_coral" }) {
            Block block = moderno(name);
            Prova.igual(name + " existe", block != null && block != Blocks.air, true);
            Prova.igual(name + " tem item", Item.getItemFromBlock(block) != null, true);
        }
        for (String recipe : new String[] { "lightning_rod" }) Prova.igual(
            "receita " + recipe,
            RecipeManager.get()
                .getRecipes()
                .stream()
                .anyMatch(
                    r -> r.id()
                        .toString()
                        .equals("create:absent/" + recipe)),
            true);
    }

    private void paraRaios() {
        limpar();
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.stone, 0, 3);
        LightningRodBlock rod = (LightningRodBlock) moderno("lightning_rod");
        BlockState base = rod.defaultBlockState();
        world.setBlock(pos, base, 3);
        Prova.igual("para-raios achado a 100 blocos", LightningRodBlock.findNear(world, pos.getX() + 60, pos.getZ() - 80), pos);
        world.addWeatherEffect(new EntityLightningBolt(world, pos.getX(), Y + 1, pos.getZ()));
        BlockState hit = world.getBlockState(pos);
        Prova.igual("para-raios ligado pelo raio", hit.getValue(LightningRodBlock.POWERED), true);
        Prova.igual("sinal do para-raios", world.getSignal(pos, Direction.NORTH), 15);
        rod.tick(hit, world, pos, random);
        Prova.igual("para-raios desligado", world.getBlockState(pos), base);
        // Só picareta de pedra em diante.
        Prova.igual("para-raios com picareta de madeira", rod.getHarvestLevel(0), 1);
        cai("para-raios", base, new ItemStack(rod));
    }

    private void coral() {
        limpar();
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.stone, 0, 3);
        ModernBlock coral = (ModernBlock) moderno("tube_coral");
        ModernBlock dead = (ModernBlock) moderno("dead_tube_coral");
        world.setBlock(pos.getX(), Y, pos.getZ(), coral, 0, 2);
        coral.tick(world.getBlockState(pos), world, pos, random);
        Prova.igual("coral seco morre", world.getBlock(pos.getX(), Y, pos.getZ()), dead);
        world.setBlock(pos.getX() + 1, Y, pos.getZ(), Blocks.water, 0, 2);
        world.setBlock(pos.getX(), Y, pos.getZ(), coral, 0, 2);
        coral.tick(world.getBlockState(pos), world, pos, random);
        Prova.igual("coral molhado vive", world.getBlock(pos.getX(), Y, pos.getZ()), coral);
        cai("coral sem toque suave", world.getBlockState(pos));
        world.setBlock(pos.getX(), Y - 1, pos.getZ(), Blocks.air, 0, 3);
        Prova.igual("coral sem chão some", world.isAirBlock(pos.getX(), Y, pos.getZ()), true);
    }

    @SuppressWarnings("unchecked")
    private void cai(String what, BlockState state, ItemStack... expected) {
        List<ItemStack> drops = (List<ItemStack>) (List<?>) state.getBlock()
            .getDrops(world, pos.getX(), pos.getY(), pos.getZ(), state.getMeta(), 0);
        Prova.igual("quantas coisas caem de " + what, drops.size(), expected.length);
        for (int i = 0; i < Math.min(drops.size(), expected.length); i++)
            Prova.igual("cai de " + what, drops.get(i).toString(), expected[i].toString());
    }
}
