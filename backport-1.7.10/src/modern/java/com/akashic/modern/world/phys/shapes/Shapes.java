package com.akashic.modern.world.phys.shapes;

import com.akashic.modern.world.phys.AABB;

public final class Shapes {

    @FunctionalInterface
    public interface DoubleLineConsumer extends VoxelShape.Shapes3D {

        void consume(double x1, double y1, double z1, double x2, double y2, double z2);

        @Override
        default void accept(double x1, double y1, double z1, double x2, double y2, double z2) {
            consume(x1, y1, z1, x2, y2, z2);
        }
    }


    private static final VoxelShape EMPTY = new VoxelShape(new double[] { 0 }, new double[] { 0 }, new double[] { 0 },
        new boolean[0]);
    private static final VoxelShape BLOCK = create(0, 0, 0, 1, 1, 1);

    private Shapes() {}

    public static VoxelShape empty() {
        return EMPTY;
    }

    public static VoxelShape block() {
        return BLOCK;
    }

    public static VoxelShape box(double x1, double y1, double z1, double x2, double y2, double z2) {
        return create(x1, y1, z1, x2, y2, z2);
    }

    public static VoxelShape create(AABB box) {
        return create(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    public static VoxelShape create(double x1, double y1, double z1, double x2, double y2, double z2) {
        if (x2 - x1 < VoxelShape.EPSILON || y2 - y1 < VoxelShape.EPSILON || z2 - z1 < VoxelShape.EPSILON) return EMPTY;
        return new VoxelShape(
            new double[] { x1, x2 },
            new double[] { y1, y2 },
            new double[] { z1, z2 },
            new boolean[] { true });
    }

    public static VoxelShape or(VoxelShape a, VoxelShape b) {
        return join(a, b, BooleanOp.OR);
    }

    public static VoxelShape or(VoxelShape a, VoxelShape... rest) {
        VoxelShape result = a;
        for (VoxelShape s : rest) result = or(result, s);
        return result;
    }

    public static VoxelShape join(VoxelShape a, VoxelShape b, BooleanOp op) {
        return VoxelShape.join(a, b, op);
    }

    public static VoxelShape joinUnoptimized(VoxelShape a, VoxelShape b, BooleanOp op) {
        return VoxelShape.join(a, b, op);
    }

    public static boolean joinIsNotEmpty(VoxelShape a, VoxelShape b, BooleanOp op) {
        return !VoxelShape.join(a, b, op).isEmpty();
    }

    /** Verdadeiro se a forma enche o cubo todo. */
    public static boolean isBlock(VoxelShape shape) {
        return shape == BLOCK || !shape.isEmpty() && !joinIsNotEmpty(BLOCK, shape, BooleanOp.NOT_SAME);
    }

    /** Caixa em pixels, de 0 a 16. */
    public static VoxelShape box16(double x1, double y1, double z1, double x2, double y2, double z2) {
        return create(x1 / 16, y1 / 16, z1 / 16, x2 / 16, y2 / 16, z2 / 16);
    }
}
