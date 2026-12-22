package com.akashic.modern.world.level.block;

import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.properties.AttachFace;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/** Alavanca. */
public interface LeverBlock {

    DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    BooleanProperty POWERED = BlockStateProperties.POWERED;
    EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;

    /** A caixa de seleção de uma alavanca moderna, que é maior que a do 1.7.10. */
    static VoxelShape shape(AttachFace face, Direction facing) {
        boolean alongX = facing.getAxis() == Direction.Axis.X;
        if (face != AttachFace.WALL) {
            int bottom = face == AttachFace.FLOOR ? 0 : 10;
            return alongX ? Shapes.box16(4, bottom, 5, 12, bottom + 6, 11) : Shapes.box16(5, bottom, 4, 11, bottom + 6, 12);
        }
        return switch (facing) {
            case NORTH -> Shapes.box16(5, 4, 10, 11, 12, 16);
            case SOUTH -> Shapes.box16(5, 4, 0, 11, 12, 6);
            case WEST -> Shapes.box16(10, 4, 5, 16, 12, 11);
            default -> Shapes.box16(0, 4, 5, 6, 12, 11);
        };
    }
}
