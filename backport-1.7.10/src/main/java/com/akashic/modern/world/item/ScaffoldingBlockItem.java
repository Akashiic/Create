package com.akashic.modern.world.item;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.ScaffoldingBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Item de andaime. Clicado em outro andaime, emenda na ponta da fileira: para cima, ou para o lado de quem clica no topo
 * ou está agachado. Pode ser posto onde não se sustenta, e cai em seguida.
 */
public class ScaffoldingBlockItem extends BlockItem {

    /** Até onde a fileira é seguida para o lado. */
    private static final int REACH = 7;

    public ScaffoldingBlockItem(Block block, ItemProperties properties) {
        super(block, properties);
    }

    @Override
    public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        World level = context.getLevel();
        if (!level.getBlockState(pos)
            .is(getBlock()))
            return ScaffoldingBlock.getDistance(level, pos) == ScaffoldingBlock.STABILITY_MAX_DISTANCE ? null : context;
        Direction toward = direction(context);
        int sideways = 0;
        while (sideways < REACH) {
            pos = pos.relative(toward);
            if (level.isOutsideBuildHeight(pos)) return null;
            BlockState there = level.getBlockState(pos);
            if (!there.is(getBlock())) return there.canBeReplaced(context) ? BlockPlaceContext.at(context, pos, toward) : null;
            if (toward.getAxis()
                .isHorizontal()) sideways++;
        }
        return null;
    }

    private static Direction direction(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (context.isSecondaryUseActive()) return context.isInside() ? face.getOpposite() : face;
        return face == Direction.UP ? context.getHorizontalDirection() : Direction.UP;
    }

    @Override
    protected boolean mustSurvive() {
        return false;
    }
}
