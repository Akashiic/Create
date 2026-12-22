package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import net.minecraft.world.IBlockAccess;

/** Bloco com um poste e quatro braços, como a grade e o painel de vidro. */
public abstract class CrossCollisionBlock extends ModernBlock implements com.akashic.modern.world.level.block.kind.CrossCollisionBlock, SimpleWaterloggedBlock {

    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final Direction[] SIDES = { Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST };

    protected final VoxelShape[] collisionShapeByIndex;
    protected final VoxelShape[] shapeByIndex;

    protected CrossCollisionBlock(float nodeWidth, float extensionWidth, float nodeHeight, float extensionHeight,
        float collisionHeight, Properties properties) {
        super(properties);
        collisionShapeByIndex = makeShapes(nodeWidth, extensionWidth, collisionHeight, 0, collisionHeight);
        shapeByIndex = makeShapes(nodeWidth, extensionWidth, nodeHeight, 0, extensionHeight);
    }

    protected VoxelShape[] makeShapes(float nodeWidth, float extensionWidth, float nodeHeight, float extensionBottom,
        float extensionHeight) {
        VoxelShape node = Shapes.box16(8 - nodeWidth, 0, 8 - nodeWidth, 8 + nodeWidth, nodeHeight, 8 + nodeWidth);
        float min = 8 - extensionWidth;
        float max = 8 + extensionWidth;
        VoxelShape[] arms = { Shapes.box16(min, extensionBottom, 0, max, extensionHeight, max),
            Shapes.box16(min, extensionBottom, min, 16, extensionHeight, max),
            Shapes.box16(min, extensionBottom, min, max, extensionHeight, 16),
            Shapes.box16(0, extensionBottom, min, max, extensionHeight, max) };
        VoxelShape[] shapes = new VoxelShape[16];
        for (int i = 0; i < 16; i++) {
            VoxelShape shape = node;
            for (int side = 0; side < 4; side++) if ((i & 1 << side) != 0) shape = Shapes.or(shape, arms[side]);
            shapes[i] = shape;
        }
        return shapes;
    }

    protected int getAABBIndex(BlockState state) {
        int index = 0;
        for (int side = 0; side < 4; side++)
            if (state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(SIDES[side]))) index |= 1 << side;
        return index;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, IBlockAccess level, BlockPos pos) {
        return !state.isWaterlogged();
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return shapeByIndex[getAABBIndex(state)];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return collisionShapeByIndex[getAABBIndex(state)];
    }

    @Override
    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState result = state;
        for (Direction side : SIDES) result = result.setValue(
            PipeBlock.PROPERTY_BY_DIRECTION.get(rotation.rotate(side)),
            state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side)));
        return result;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> state.setValue(NORTH, state.getValue(SOUTH))
                .setValue(SOUTH, state.getValue(NORTH));
            case FRONT_BACK -> state.setValue(EAST, state.getValue(WEST))
                .setValue(WEST, state.getValue(EAST));
            default -> super.mirror(state, mirror);
        };
    }
}
