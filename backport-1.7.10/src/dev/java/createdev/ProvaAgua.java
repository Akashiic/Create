package createdev;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.world.level.block.CampfireBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;

/** Confere no servidor a água dentro dos blocos do port, guardada pela NeoStates. */
final class ProvaAgua {

    private static final int Y = 230;

    private final WorldServer world = MinecraftServer.getServer().worldServers[0];
    private final BlockPos pos = new BlockPos(world.getSpawnPoint().posX - 40, Y, world.getSpawnPoint().posZ);
    private final BlockPos saved = pos.offset(0, 8, 0);
    private final BlockPos spill = pos.offset(0, 0, 20);
    private final BlockPos pond = pos.offset(0, 0, -20);
    private final Block rod = Flattening.block("lightning_rod");
    private final Block campfire = Flattening.block("campfire");
    private final Block coral = Flattening.block("tube_coral");

    void comecar() {
        guardado();
        estado();
        balde();
        quebra();
        escorrer();
        encher();
        corais();
    }

    private boolean alagado(BlockPos at) {
        BlockState state = world.getBlockState(at);
        return state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED);
    }

    private static BlockState com(Block block, boolean water) {
        return block.defaultBlockState()
            .setValue(BlockStateProperties.WATERLOGGED, water);
    }

    /** O para-raios alagado da vez anterior do servidor continua alagado. */
    private void guardado() {
        boolean before = world.getBlock(saved.getX(), saved.getY(), saved.getZ()) == rod;
        System.out.println("CREATEDEV água guardada: " + (before ? alagado(saved) : "primeira vez"));
        if (before) Prova.igual("água depois de reiniciar o servidor", alagado(saved), true);
        world.setBlock(saved.below(), Blocks.glass.defaultBlockState(), 2);
        for (int i = 0; i < 4; i++) world.setBlock(
            saved.offset(i == 0 ? 1 : i == 1 ? -1 : 0, 0, i == 2 ? 1 : i == 3 ? -1 : 0),
            Blocks.glass.defaultBlockState(),
            2);
        world.setBlock(saved, com(rod, true), 2);
    }

    private void estado() {
        world.setBlock(pos, com(rod, true), 2);
        Prova.igual("alagado ao pôr", alagado(pos), true);
        Prova.igual("fluido do bloco alagado", world.getFluidState(pos).isSource(), true);
        Prova.igual("água molha", world.isAABBInMaterial(caixa(pos), Material.water), true);
        world.setBlock(pos, com(rod, false), 2);
        Prova.igual("seco ao trocar o estado", alagado(pos), false);
        Prova.igual("seco não molha", world.isAABBInMaterial(caixa(pos), Material.water), false);
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.water, 0, 2);
        world.setBlock(pos, com(rod, false), 2);
        Prova.igual("bloco seco posto numa fonte", alagado(pos), false);

        world.setBlock(pos.below(), Blocks.stone.defaultBlockState(), 2);
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.water, 0, 2);
        EntityPlayer player = FakePlayerFactory.getMinecraft(world);
        ItemStack stack = new ItemStack(rod);
        player.setCurrentItemOrArmor(0, stack);
        stack.getItem()
            .onItemUse(stack, player, world, pos.getX(), Y - 1, pos.getZ(), 1, 0.5F, 1, 0.5F);
        player.setCurrentItemOrArmor(0, null);
        Prova.igual("posto pela mão na água", world.getBlock(pos.getX(), Y, pos.getZ()), rod);
        Prova.igual("a mão alaga o bloco posto na água", alagado(pos), true);
        world.setBlock(pos, com(rod, false), 2);
    }

    private static AxisAlignedBB caixa(BlockPos at) {
        return AxisAlignedBB.getBoundingBox(
            at.getX() + 0.1,
            at.getY() + 0.1,
            at.getZ() + 0.1,
            at.getX() + 0.9,
            at.getY() + 0.5,
            at.getZ() + 0.9);
    }

    private void balde() {
        FakePlayer player = FakePlayerFactory.getMinecraft(world);
        player.setPositionAndRotation(pos.getX() + 0.5, Y + 1.5, pos.getZ() + 0.5, 0, 90);
        Prova.igual("balde que alagou", usar(player, Items.water_bucket), Items.bucket);
        Prova.igual("balde alaga", alagado(pos), true);
        Prova.igual("balde que secou", usar(player, Items.bucket), Items.water_bucket);
        Prova.igual("balde seca", alagado(pos), false);
        player.inventory.clearInventory(null, -1);
    }

    private Object usar(FakePlayer player, net.minecraft.item.Item item) {
        ItemStack stack = new ItemStack(item);
        player.setCurrentItemOrArmor(0, stack);
        ItemStack left = stack.useItemRightClick(world, player);
        player.setCurrentItemOrArmor(0, null);
        return left == null ? null : left.getItem();
    }

    private void quebra() {
        world.setBlock(pos, com(rod, true), 2);
        world.destroyBlock(pos, false);
        Prova.igual("água fica ao destruir", world.getFluidState(pos).isSource(), true);
        world.setBlock(pos, com(rod, true), 2);
        FakePlayer player = FakePlayerFactory.getMinecraft(world);
        rod.removedByPlayer(world, player, pos.getX(), Y, pos.getZ(), false);
        Prova.igual("água fica ao quebrar com a mão", world.getFluidState(pos).isSource(), true);
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.air, 0, 2);

        world.setBlock(pos, Blocks.stone_slab.defaultBlockState(), 2);
        com.akashic.modern.world.level.material.WaterBridge.get()
            .setWaterlogged(world, pos, true);
        Prova.igual("laje do jogo alagada", world.getFluidState(pos).isSource(), true);
        world.setBlock(pos.getX(), Y, pos.getZ(), Blocks.air, 0, 2);
    }

    /** A água sai pelos lados da fogueira, e não pelo fundo, que é fechado. O para-raios deixa sair por baixo. */
    private void escorrer() {
        for (int x = -3; x <= 9; x++) for (int z = -3; z <= 3; z++)
            world.setBlock(spill.getX() + x, Y - 2, spill.getZ() + z, Blocks.stone, 0, 2);
        world.setBlock(spill, com(campfire, true).setValue(CampfireBlock.LIT, false), 3);
        world.setBlock(spill.offset(6, 0, 0), com(rod, true), 3);
    }

    private void encher() {
        for (int x = -2; x <= 2; x++) for (int z = -1; z <= 1; z++) for (int y = -1; y <= 0; y++)
            world.setBlock(pond.getX() + x, Y + y, pond.getZ() + z, Blocks.stone, 0, 2);
        world.setBlock(pond.getX() - 1, Y, pond.getZ(), Blocks.water, 0, 2);
        world.setBlock(pond.getX() + 1, Y, pond.getZ(), Blocks.water, 0, 2);
        world.setBlock(pond, com(campfire, false).setValue(CampfireBlock.LIT, true), 3);
        world.notifyBlockOfNeighborChange(pond.getX(), Y, pond.getZ(), Blocks.water);
    }

    private void corais() {
        BlockPos at = pos.offset(0, 0, 6);
        world.setBlock(at.below(), Blocks.stone.defaultBlockState(), 2);
        world.setBlock(at, com(coral, true), 3);
    }

    void terminar() {
        Prova.igual("a água da fogueira sai pelo lado", world.getFluidState(spill.offset(1, 0, 0)).isEmpty(), false);
        Prova.igual("o fundo da fogueira segura a água", world.getFluidState(spill.below()).isEmpty(), true);
        Prova.igual("a água do para-raios desce", world.getFluidState(spill.offset(6, -1, 0)).isEmpty(), false);
        Prova.igual("duas fontes alagam a fogueira", alagado(pond), true);
        Prova.igual("a água apaga a fogueira", world.getBlockState(pond).getValue(CampfireBlock.LIT), false);
        BlockPos at = pos.offset(0, 0, 6);
        Prova.igual("coral na água continua vivo", world.getBlock(at.getX(), Y, at.getZ()), coral);
        Prova.igual("coral alagado", alagado(at), true);
        Prova.resumo("blocos com água");
    }
}
