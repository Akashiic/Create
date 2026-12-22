package com.akashic.modern.world.level.block;

import com.akashic.modern.core.Direction;

public enum Rotation {

    NONE,
    CLOCKWISE_90,
    CLOCKWISE_180,
    COUNTERCLOCKWISE_90;

    public Rotation getRotated(Rotation other) {
        return values()[ordinal() + other.ordinal() & 3];
    }

    public Direction rotate(Direction direction) {
        if (direction.getAxis() == Direction.Axis.Y) return direction;
        return switch (this) {
            case NONE -> direction;
            case CLOCKWISE_90 -> direction.getClockWise();
            case CLOCKWISE_180 -> direction.getOpposite();
            case COUNTERCLOCKWISE_90 -> direction.getCounterClockWise();
        };
    }

    public int rotate(int rotation, int positions) {
        return (rotation + ordinal() * positions / 4) % positions;
    }
}
