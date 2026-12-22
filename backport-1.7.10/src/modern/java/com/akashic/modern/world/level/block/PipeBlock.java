package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.IBlockAccess;

/** Bloco com um miolo e um braço para cada lado conectado. */
public abstract class PipeBlock extends ModernBlock {

    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION = new EnumMap<>(
        Map.of(
            Direction.NORTH,
            NORTH,
            Direction.EAST,
            EAST,
            Direction.SOUTH,
            SOUTH,
            Direction.WEST,
            WEST,
            Direction.UP,
            UP,
            Direction.DOWN,
            DOWN));

    /** Uma forma para cada combinação de lados; o bit de cada lado é o índice da direção. */
    protected final VoxelShape[] shapeByIndex = new VoxelShape[64];

    /** @param apothem metade da largura do miolo, em blocos */
    protected PipeBlock(float apothem, Properties properties) {
        super(properties);
        float min = 0.5F - apothem;
        float max = 0.5F + apothem;
        VoxelShape core = Shapes.create(min, min, min, max, max, max);
        for (int i = 0; i < shapeByIndex.length; i++) {
            VoxelShape shape = core;
            for (Direction side : Direction.values()) if ((i & 1 << side.ordinal()) != 0) shape = Shapes.or(
                shape,
                Shapes.create(
                    side == Direction.WEST ? 0 : min,
                    side == Direction.DOWN ? 0 : min,
                    side == Direction.NORTH ? 0 : min,
                    side == Direction.EAST ? 1 : max,
                    side == Direction.UP ? 1 : max,
                    side == Direction.SOUTH ? 1 : max));
            shapeByIndex[i] = shape;
        }
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, IBlockAccess level, BlockPos pos) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return shapeByIndex[getAABBIndex(state)];
    }

    protected int getAABBIndex(BlockState state) {
        int index = 0;
        for (Direction side : Direction.values())
            if (state.getValue(PROPERTY_BY_DIRECTION.get(side))) index |= 1 << side.ordinal();
        return index;
    }
}
