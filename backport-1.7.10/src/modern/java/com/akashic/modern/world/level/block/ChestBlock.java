package com.akashic.modern.world.level.block;

import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.ChestType;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;

/**
 * Baú. É interface para valer também nos do 1.7.10, que a recebem do {@code BlockKinds}. No 1.7.10 dois baús vizinhos
 * formam um duplo sem gravar nada no estado, em que {@link #TYPE} é sempre {@link ChestType#SINGLE}. Quem precisa da
 * outra metade pergunta a {@link #typeAt}.
 */
public interface ChestBlock {

    DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    EnumProperty<ChestType> TYPE = EnumProperty.create("type", ChestType.class);

    /** Lado em que está a outra metade de um baú duplo. */
    static Direction getConnectedDirection(BlockState state) {
        Direction facing = state.getValue(FACING);
        return state.getValue(TYPE) == ChestType.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
    }

    /** O papel do baú em {@code pos} num baú duplo, visto pelos vizinhos. */
    static ChestType typeAt(IBlockAccess level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.hasProperty(FACING)) return ChestType.SINGLE;
        Direction facing = state.getValue(FACING);
        if (level.getBlockState(pos.relative(facing.getClockWise()))
            .is(state.getBlock())) return ChestType.LEFT;
        return level.getBlockState(pos.relative(facing.getCounterClockWise()))
            .is(state.getBlock()) ? ChestType.RIGHT : ChestType.SINGLE;
    }
}
