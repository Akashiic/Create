package com.akashic.modern.world.level.block;

import com.akashic.modern.core.Direction;
import com.akashic.modern.util.StringRepresentable;
import com.mojang.serialization.Codec;

public enum Mirror implements StringRepresentable {

    NONE,
    LEFT_RIGHT,
    FRONT_BACK;

    private static final String[] NAMES = { "none", "left_right", "front_back" };
    public static final Codec<Mirror> CODEC = StringRepresentable.fromEnum(Mirror::values);


    @Override
    public String getSerializedName() {
        return NAMES[ordinal()];
    }

    public Rotation getRotation(Direction direction) {
        Direction.Axis axis = direction.getAxis();
        boolean flips = this == LEFT_RIGHT && axis == Direction.Axis.Z || this == FRONT_BACK && axis == Direction.Axis.X;
        return flips ? Rotation.CLOCKWISE_180 : Rotation.NONE;
    }

    public Direction mirror(Direction direction) {
        if (this == FRONT_BACK && direction.getAxis() == Direction.Axis.X) return direction.getOpposite();
        return this == LEFT_RIGHT && direction.getAxis() == Direction.Axis.Z ? direction.getOpposite() : direction;
    }

    public int mirror(int rotation, int positions) {
        int half = positions / 2;
        int signed = rotation > half ? rotation - positions : rotation;
        return switch (this) {
            case LEFT_RIGHT -> (half - signed + positions) % positions;
            case FRONT_BACK -> (positions - signed) % positions;
            case NONE -> rotation;
        };
    }
}
