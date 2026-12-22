package com.akashic.modern.world.level.block;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;

/** Terra arada. É interface para valer também na do 1.7.10, que a recebe do {@code ModernKinds}. */
public interface FarmBlock {

    int MAX_MOISTURE = 7;
    IntegerProperty MOISTURE = BlockStateProperties.MOISTURE;

    static void turnToDirt(Entity entity, BlockState state, World level, BlockPos pos) {
        level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
    }
}
