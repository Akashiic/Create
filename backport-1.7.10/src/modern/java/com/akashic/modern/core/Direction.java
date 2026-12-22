package com.akashic.modern.core;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Stream;

import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.util.ForgeDirection;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.akashic.modern.util.Mth;
import com.akashic.modern.util.StringRepresentable;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;

/** Direções na mesma ordem (e com os mesmos índices) do jogo moderno, que é também a ordem dos lados no 1.7.10. */
public enum Direction implements StringRepresentable {

    DOWN("down", Axis.Y, AxisDirection.NEGATIVE, -1, new Vec3i(0, -1, 0)),
    UP("up", Axis.Y, AxisDirection.POSITIVE, -1, new Vec3i(0, 1, 0)),
    NORTH("north", Axis.Z, AxisDirection.NEGATIVE, 2, new Vec3i(0, 0, -1)),
    SOUTH("south", Axis.Z, AxisDirection.POSITIVE, 0, new Vec3i(0, 0, 1)),
    WEST("west", Axis.X, AxisDirection.NEGATIVE, 1, new Vec3i(-1, 0, 0)),
    EAST("east", Axis.X, AxisDirection.POSITIVE, 3, new Vec3i(1, 0, 0));

    public static final Codec<Direction> CODEC = StringRepresentable.fromEnum(Direction::values);
    public static final StreamCodec<ByteBuf, Direction> STREAM_CODEC = ByteBufCodecs
        .idMapper(Direction::from3DDataValue, Direction::get3DDataValue);

    private static final Direction[] VALUES = values();
    private static final Direction[] BY_2D = { SOUTH, WEST, NORTH, EAST };

    private final String name;
    private final Axis axis;
    private final AxisDirection axisDirection;
    private final int data2d;
    private final Vec3i normal;

    Direction(String name, Axis axis, AxisDirection axisDirection, int data2d, Vec3i normal) {
        this.name = name;
        this.axis = axis;
        this.axisDirection = axisDirection;
        this.data2d = data2d;
        this.normal = normal;
    }

    public int get3DDataValue() {
        return ordinal();
    }

    public int get2DDataValue() {
        return data2d;
    }

    public static Direction from3DDataValue(int index) {
        return VALUES[Mth.abs(index % VALUES.length)];
    }

    public static Direction from2DDataValue(int index) {
        return BY_2D[Mth.abs(index % BY_2D.length)];
    }

    public static Direction byName(String name) {
        for (Direction d : VALUES) if (d.name.equals(name)) return d;
        return null;
    }

    public static Direction of(ForgeDirection direction) {
        return direction == ForgeDirection.UNKNOWN ? null : VALUES[direction.ordinal()];
    }

    public ForgeDirection toForge() {
        return ForgeDirection.VALID_DIRECTIONS[ordinal()];
    }

    public EnumFacing toFacing() {
        return EnumFacing.getFront(ordinal());
    }

    public Direction getOpposite() {
        return VALUES[ordinal() ^ 1];
    }

    public Axis getAxis() {
        return axis;
    }

    public AxisDirection getAxisDirection() {
        return axisDirection;
    }

    public int getStepX() {
        return normal.getX();
    }

    public int getStepY() {
        return normal.getY();
    }

    public int getStepZ() {
        return normal.getZ();
    }

    public Vec3i getNormal() {
        return normal;
    }

    public Vector3f step() {
        return new Vector3f(getStepX(), getStepY(), getStepZ());
    }

    /** Rotação que leva UP até esta direção. */
    public Quaternionf getRotation() {
        return switch (this) {
            case DOWN -> new Quaternionf().rotationX(Mth.PI);
            case UP -> new Quaternionf();
            case NORTH -> new Quaternionf().rotationXYZ(Mth.HALF_PI, 0, Mth.PI);
            case SOUTH -> new Quaternionf().rotationX(Mth.HALF_PI);
            case WEST -> new Quaternionf().rotationXYZ(Mth.HALF_PI, 0, Mth.HALF_PI);
            case EAST -> new Quaternionf().rotationXYZ(Mth.HALF_PI, 0, -Mth.HALF_PI);
        };
    }

    public Direction getClockWise() {
        return switch (this) {
            case NORTH -> EAST;
            case EAST -> SOUTH;
            case SOUTH -> WEST;
            case WEST -> NORTH;
            default -> throw new IllegalStateException("Sem rotação em Y para " + this);
        };
    }

    public Direction getCounterClockWise() {
        return getClockWise().getOpposite();
    }

    public Direction getClockWise(Axis around) {
        return switch (around) {
            case X -> axis == Axis.X ? this : switch (this) {
                case UP -> NORTH;
                case NORTH -> DOWN;
                case DOWN -> SOUTH;
                default -> UP;
            };
            case Y -> axis == Axis.Y ? this : getClockWise();
            case Z -> axis == Axis.Z ? this : switch (this) {
                case UP -> EAST;
                case EAST -> DOWN;
                case DOWN -> WEST;
                default -> UP;
            };
        };
    }

    public Direction getCounterClockWise(Axis around) {
        return axis == around ? this : getClockWise(around).getOpposite();
    }

    public float toYRot() {
        return (data2d & 3) * 90;
    }

    public static Direction fromYRot(double angle) {
        return from2DDataValue(Mth.floor(angle / 90.0 + 0.5) & 3);
    }

    public static Direction fromAxisAndDirection(Axis axis, AxisDirection direction) {
        return get(direction, axis);
    }

    public static Direction get(AxisDirection direction, Axis axis) {
        boolean positive = direction == AxisDirection.POSITIVE;
        return switch (axis) {
            case X -> positive ? EAST : WEST;
            case Y -> positive ? UP : DOWN;
            case Z -> positive ? SOUTH : NORTH;
        };
    }

    public static Direction getNearest(double x, double y, double z) {
        return getNearest((float) x, (float) y, (float) z);
    }

    public static Direction getNearest(float x, float y, float z) {
        Direction nearest = NORTH;
        float best = Float.MIN_VALUE;
        for (Direction d : VALUES) {
            float dot = x * d.getStepX() + y * d.getStepY() + z * d.getStepZ();
            if (dot > best) {
                best = dot;
                nearest = d;
            }
        }
        return nearest;
    }

    public static Direction getNearest(com.akashic.modern.world.phys.Vec3 vec) {
        return getNearest(vec.x, vec.y, vec.z);
    }

    public static Direction fromDelta(int x, int y, int z) {
        for (Direction d : VALUES)
            if (d.getStepX() == x && d.getStepY() == y && d.getStepZ() == z) return d;
        return null;
    }

    /** As seis direções, da mais alinhada com o olhar da entidade à menos alinhada. */
    public static Direction[] orderedByNearest(Entity entity) {
        float pitch = entity.rotationPitch * Mth.DEG_TO_RAD;
        float yaw = -entity.rotationYaw * Mth.DEG_TO_RAD;
        float sinPitch = Mth.sin(pitch);
        float cosPitch = Mth.cos(pitch);
        float sinYaw = Mth.sin(yaw);
        float cosYaw = Mth.cos(yaw);
        Direction x = sinYaw > 0 ? EAST : WEST;
        Direction y = sinPitch < 0 ? UP : DOWN;
        Direction z = cosYaw > 0 ? SOUTH : NORTH;
        float absX = Math.abs(sinYaw);
        float absY = Math.abs(sinPitch);
        float absZ = Math.abs(cosYaw);
        float horizX = absX * cosPitch;
        float horizZ = absZ * cosPitch;
        if (absX > absZ) {
            if (absY > horizX) return order(y, x, z);
            return horizZ > absY ? order(x, z, y) : order(x, y, z);
        }
        if (absY > horizZ) return order(y, z, x);
        return horizX > absY ? order(z, x, y) : order(z, y, x);
    }

    private static Direction[] order(Direction a, Direction b, Direction c) {
        return new Direction[] { a, b, c, c.getOpposite(), b.getOpposite(), a.getOpposite() };
    }

    public static Stream<Direction> stream() {
        return Stream.of(VALUES);
    }

    public static Direction getRandom(Random random) {
        return VALUES[random.nextInt(VALUES.length)];
    }

    public String getName() {
        return name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }

    public enum Axis implements StringRepresentable, Predicate<Direction> {

        X("x"),
        Y("y"),
        Z("z");

        public static final Axis[] VALUES = values();
        public static final StringRepresentable.EnumCodec<Axis> CODEC = StringRepresentable.fromEnum(Axis::values);

        private final String name;

        Axis(String name) {
            this.name = name;
        }

        public static Axis byName(String name) {
            for (Axis a : VALUES) if (a.name.equals(name)) return a;
            return null;
        }

        public String getName() {
            return name;
        }

        public boolean isVertical() {
            return this == Y;
        }

        public boolean isHorizontal() {
            return this != Y;
        }

        public int choose(int x, int y, int z) {
            return this == X ? x : this == Y ? y : z;
        }

        public double choose(double x, double y, double z) {
            return this == X ? x : this == Y ? y : z;
        }

        public Plane getPlane() {
            return this == Y ? Plane.VERTICAL : Plane.HORIZONTAL;
        }

        public static Axis getRandom(Random random) {
            return VALUES[random.nextInt(VALUES.length)];
        }

        @Override
        public boolean test(Direction direction) {
            return direction != null && direction.getAxis() == this;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public enum AxisDirection {

        POSITIVE(1),
        NEGATIVE(-1);

        private final int step;

        AxisDirection(int step) {
            this.step = step;
        }

        public int getStep() {
            return step;
        }

        public AxisDirection opposite() {
            return this == POSITIVE ? NEGATIVE : POSITIVE;
        }
    }

    public enum Plane implements Iterable<Direction>, Predicate<Direction> {

        HORIZONTAL(NORTH, EAST, SOUTH, WEST),
        VERTICAL(UP, DOWN);

        private final List<Direction> faces;

        Plane(Direction... faces) {
            this.faces = Arrays.asList(faces);
        }

        @Override
        public Iterator<Direction> iterator() {
            return faces.iterator();
        }

        public Stream<Direction> stream() {
            return faces.stream();
        }

        public Direction getRandomDirection(Random random) {
            return faces.get(random.nextInt(faces.size()));
        }

        @Override
        public boolean test(Direction direction) {
            return direction != null && direction.getAxis().getPlane() == this;
        }
    }
}
