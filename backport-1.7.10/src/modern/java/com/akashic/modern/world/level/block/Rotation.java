package com.akashic.modern.world.level.block;

import com.akashic.modern.core.Direction;
import com.akashic.modern.util.StringRepresentable;
import com.mojang.serialization.Codec;

public enum Rotation implements StringRepresentable {

    NONE,
    CLOCKWISE_90,
    CLOCKWISE_180,
    COUNTERCLOCKWISE_90;

    public static final Codec<Rotation> CODEC = StringRepresentable.fromEnum(Rotation::values);

    private static final String[] NAMES = { "none", "clockwise_90", "180", "counterclockwise_90" };

    @Override
    public String getSerializedName() {
        return NAMES[ordinal()];
    }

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
