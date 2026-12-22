package com.akashic.modern.world.level.block.state;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.EmptyBlockGetter;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/** O que se deduz da forma de um estado sem olhar o mundo. */
final class ShapeCache {

    final boolean solidRender;
    final boolean collisionFull;
    final int lightBlock;
    final VoxelShape[] faces;

    ShapeCache(BlockState state) {
        ModernBlock block = (ModernBlock) state.getBlock();
        EmptyBlockGetter level = EmptyBlockGetter.INSTANCE;
        collisionFull = Shapes.isBlock(state.getCollisionShape(level, BlockPos.ZERO));
        if (state.canOcclude()) {
            VoxelShape occlusion = block.getOcclusionShape(state, level, BlockPos.ZERO);
            solidRender = Shapes.isBlock(occlusion);
            faces = new VoxelShape[6];
            for (Direction d : Direction.values()) faces[d.ordinal()] = occlusion.getFaceShape(d);
        } else {
            solidRender = false;
            faces = null;
        }
        lightBlock = solidRender ? 15 : block.propagatesSkylightDown(state, level, BlockPos.ZERO) ? 0 : 1;
    }
}
