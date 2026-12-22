package createdev;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.Portal;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.portal.DimensionTransition;

/** Confere para onde um portal do Nether leva, ida e volta, como os trilhos do Create perguntam. */
final class ProvaPortal {

    private final WorldServer world = MinecraftServer.getServer().worldServers[0];
    private final BlockPos corner = new BlockPos(world.getSpawnPoint().posX, 200, world.getSpawnPoint().posZ + 60);

    void comecar() {
        construir(Direction.Axis.Z);
        BlockState portal = world.getBlockState(corner);
        Prova.igual("o portal acendeu", portal.getBlock(), Blocks.portal);
        if (portal.getBlock() != Blocks.portal) return;
        Prova.igual("eixo do portal", portal.getValue(BlockStateProperties.HORIZONTAL_AXIS), Direction.Axis.Z);
        Prova.igual(
            "eixo trocado",
            portal.setValue(BlockStateProperties.HORIZONTAL_AXIS, Direction.Axis.X)
                .getMeta(),
            1);

        for (int along = 0; along < 2; along++) for (int up = 0; up < 2; up++) {
            String what = " (coluna " + along + ", altura " + up + ")";
            BlockPos entrance = corner.offset(0, up, along);
            DimensionTransition there = atravessar(world, entrance);
            Prova.igual("o portal leva a algum lugar" + what, there != null, true);
            if (there == null) return;
            Prova.igual("leva ao Nether", there.newLevel().provider.dimensionId, -1);
            BlockPos exit = BlockPos.containing(there.pos());
            BlockState other = there.newLevel()
                .getBlockState(exit);
            Prova.igual("sai dentro de um portal" + what, other.getBlock(), Blocks.portal);
            if (other.getBlock() != Blocks.portal) return;
            other.getValue(BlockStateProperties.HORIZONTAL_AXIS);
            DimensionTransition back = atravessar(there.newLevel(), exit);
            Prova.igual("a volta é ao mundo normal" + what, back.newLevel(), world);
            Prova.igual("a volta dá no mesmo bloco" + what, BlockPos.containing(back.pos()), entrance);
        }
        // O Teleporter ainda se lembra do portal que some aqui.
        world.setBlock(corner.getX(), corner.getY() - 1, corner.getZ(), Blocks.air);
        construir(Direction.Axis.X);
        DimensionTransition again = atravessar(world, corner);
        DimensionTransition back = atravessar(again.newLevel(), BlockPos.containing(again.pos()));
        Prova.igual("o portal refeito em outro sentido", BlockPos.containing(back.pos()), corner);
    }

    private static DimensionTransition atravessar(WorldServer level, BlockPos pos) {
        EntityItem probe = new EntityItem(
            level,
            pos.getX() + 0.5,
            pos.getY(),
            pos.getZ() + 0.5,
            new ItemStack(Items.apple));
        DimensionTransition result = ((Portal) Blocks.portal).getPortalDestination(level, probe, pos);
        Prova.igual("a sonda ficou onde estava", BlockPos.containing(probe.posX, probe.posY, probe.posZ), pos);
        return result;
    }

    /** Portal de 2 por 3 com o canto de baixo em {@link #corner}. */
    private void construir(Direction.Axis axis) {
        for (int along = -2; along <= 3; along++) for (int across = -2; across <= 3; across++)
            for (int up = -1; up <= 3; up++)
                por(corner.offset(along, up, across), Blocks.air);
        for (int along = -1; along <= 2; along++) for (int up = -1; up <= 3; up++) {
            boolean frame = along < 0 || along > 1 || up < 0 || up > 2;
            if (frame) por(corner.relative(axis, along).above(up), Blocks.obsidian);
        }
        Blocks.portal.func_150000_e(world, corner.getX(), corner.getY(), corner.getZ());
    }

    private void por(BlockPos at, net.minecraft.block.Block block) {
        ((World) world).setBlock(at.getX(), at.getY(), at.getZ(), block, 0, 2);
    }
}
