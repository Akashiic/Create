package com.akashic.modern.world.phys.shapes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

/**
 * Forma feita de caixas, guardada como uma grade irregular: três listas ordenadas de coordenadas e uma célula cheia ou
 * vazia para cada intervalo. É o que permite unir e subtrair formas sem arestas internas no contorno.
 */
public final class VoxelShape {

    static final double EPSILON = 1.0E-7;

    private final double[] xs;
    private final double[] ys;
    private final double[] zs;
    private final boolean[] cells;
    private List<AABB> boxes;

    VoxelShape(double[] xs, double[] ys, double[] zs, boolean[] cells) {
        this.xs = xs;
        this.ys = ys;
        this.zs = zs;
        this.cells = cells;
    }

    private boolean cell(int x, int y, int z) {
        int nx = xs.length - 1;
        int ny = ys.length - 1;
        int nz = zs.length - 1;
        return x >= 0 && y >= 0 && z >= 0 && x < nx && y < ny && z < nz && cells[(y * nz + z) * nx + x];
    }

    static VoxelShape join(VoxelShape a, VoxelShape b, BooleanOp op) {
        double[] xs = merge(a.xs, b.xs);
        double[] ys = merge(a.ys, b.ys);
        double[] zs = merge(a.zs, b.zs);
        int nx = xs.length - 1;
        int ny = ys.length - 1;
        int nz = zs.length - 1;
        boolean[] cells = new boolean[nx * ny * nz];
        boolean any = false;
        for (int y = 0; y < ny; y++) {
            double cy = (ys[y] + ys[y + 1]) / 2;
            int ay = find(a.ys, cy);
            int by = find(b.ys, cy);
            for (int z = 0; z < nz; z++) {
                double cz = (zs[z] + zs[z + 1]) / 2;
                int az = find(a.zs, cz);
                int bz = find(b.zs, cz);
                for (int x = 0; x < nx; x++) {
                    double cx = (xs[x] + xs[x + 1]) / 2;
                    boolean full = op
                        .apply(a.cell(find(a.xs, cx), ay, az), b.cell(find(b.xs, cx), by, bz));
                    cells[(y * nz + z) * nx + x] = full;
                    any |= full;
                }
            }
        }
        return any ? new VoxelShape(xs, ys, zs, cells) : Shapes.empty();
    }

    private static double[] merge(double[] a, double[] b) {
        double[] all = new double[a.length + b.length];
        System.arraycopy(a, 0, all, 0, a.length);
        System.arraycopy(b, 0, all, a.length, b.length);
        Arrays.sort(all);
        int n = 0;
        for (double v : all) if (n == 0 || v - all[n - 1] > EPSILON) all[n++] = v;
        return Arrays.copyOf(all, n);
    }

    private static int find(double[] coords, double v) {
        int i = Arrays.binarySearch(coords, v);
        return i >= 0 ? i : -i - 2;
    }

    public boolean isEmpty() {
        return cells.length == 0;
    }

    public double min(Direction.Axis axis) {
        double min = Double.POSITIVE_INFINITY;
        for (AABB box : toAabbs()) min = Math.min(min, box.min(axis));
        return min;
    }

    public double max(Direction.Axis axis) {
        double max = Double.NEGATIVE_INFINITY;
        for (AABB box : toAabbs()) max = Math.max(max, box.max(axis));
        return max;
    }

    /** Onde a forma começa ao longo de {@code axis}, na linha que passa pelos dois eixos seguintes a ele. */
    public double min(Direction.Axis axis, double next, double afterNext) {
        double min = Double.POSITIVE_INFINITY;
        for (AABB box : toAabbs()) if (crosses(box, axis, next, afterNext)) min = Math.min(min, box.min(axis));
        return min;
    }

    /** Onde a forma termina ao longo de {@code axis}, na linha que passa pelos dois eixos seguintes a ele. */
    public double max(Direction.Axis axis, double next, double afterNext) {
        double max = Double.NEGATIVE_INFINITY;
        for (AABB box : toAabbs()) if (crosses(box, axis, next, afterNext)) max = Math.max(max, box.max(axis));
        return max;
    }

    private static boolean crosses(AABB box, Direction.Axis axis, double next, double afterNext) {
        Direction.Axis a = switch (axis) {
            case X -> Direction.Axis.Y;
            case Y -> Direction.Axis.Z;
            case Z -> Direction.Axis.X;
        };
        Direction.Axis b = switch (axis) {
            case X -> Direction.Axis.Z;
            case Y -> Direction.Axis.X;
            case Z -> Direction.Axis.Y;
        };
        return next >= box.min(a) && next < box.max(a) && afterNext >= box.min(b) && afterNext < box.max(b);
    }

    public AABB bounds() {
        if (isEmpty()) throw new UnsupportedOperationException("Forma vazia não tem limites");
        AABB result = null;
        for (AABB box : toAabbs()) result = result == null ? box : result.minmax(box);
        return result;
    }

    public VoxelShape move(double x, double y, double z) {
        return isEmpty() ? this : new VoxelShape(shift(xs, x), shift(ys, y), shift(zs, z), cells);
    }

    private static double[] shift(double[] coords, double by) {
        double[] moved = coords.clone();
        for (int i = 0; i < moved.length; i++) moved[i] += by;
        return moved;
    }

    public VoxelShape optimize() {
        return this;
    }

    public void forAllBoxes(Shapes3D consumer) {
        for (AABB b : toAabbs()) consumer.accept(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ);
    }

    /** Caixas que cobrem a forma, juntando células vizinhas primeiro em Z, depois X, depois Y. */
    public List<AABB> toAabbs() {
        if (boxes != null) return boxes;
        int nx = xs.length - 1;
        int ny = ys.length - 1;
        int nz = zs.length - 1;
        boolean[] left = cells.clone();
        List<AABB> result = new ArrayList<>();
        for (int y = 0; y < ny; y++) for (int x = 0; x < nx; x++) for (int z = 0; z < nz; z++) {
            if (!left[(y * nz + z) * nx + x]) continue;
            int z2 = z + 1;
            while (z2 < nz && left[(y * nz + z2) * nx + x]) z2++;
            int x2 = x + 1;
            while (x2 < nx && filled(left, x2, x2 + 1, y, y + 1, z, z2)) x2++;
            int y2 = y + 1;
            while (y2 < ny && filled(left, x, x2, y2, y2 + 1, z, z2)) y2++;
            for (int cy = y; cy < y2; cy++) for (int cz = z; cz < z2; cz++) for (int cx = x; cx < x2; cx++)
                left[(cy * nz + cz) * nx + cx] = false;
            result.add(new AABB(xs[x], ys[y], zs[z], xs[x2], ys[y2], zs[z2]));
        }
        return boxes = List.copyOf(result);
    }

    private boolean filled(boolean[] grid, int x1, int x2, int y1, int y2, int z1, int z2) {
        int nx = xs.length - 1;
        int nz = zs.length - 1;
        for (int y = y1; y < y2; y++) for (int z = z1; z < z2; z++) for (int x = x1; x < x2; x++)
            if (!grid[(y * nz + z) * nx + x]) return false;
        return true;
    }

    /** Arestas externas da forma, para o contorno de seleção. */
    public void forAllEdges(Shapes3D consumer) {
        edges(Direction.Axis.X, consumer);
        edges(Direction.Axis.Y, consumer);
        edges(Direction.Axis.Z, consumer);
    }

    private void edges(Direction.Axis along, Shapes3D consumer) {
        double[] main = along == Direction.Axis.X ? xs : along == Direction.Axis.Y ? ys : zs;
        double[] u = along == Direction.Axis.X ? ys : xs;
        double[] v = along == Direction.Axis.Z ? ys : zs;
        for (int i = 0; i < u.length; i++) for (int j = 0; j < v.length; j++) {
            int start = -1;
            for (int k = 0; k < main.length; k++) {
                boolean edge = k < main.length - 1 && isEdge(along, k, i, j);
                if (edge && start < 0) start = k;
                if (edge || start < 0) continue;
                switch (along) {
                    case X -> consumer.accept(main[start], u[i], v[j], main[k], u[i], v[j]);
                    case Y -> consumer.accept(u[i], main[start], v[j], u[i], main[k], v[j]);
                    case Z -> consumer.accept(u[i], v[j], main[start], u[i], v[j], main[k]);
                }
                start = -1;
            }
        }
    }

    private boolean isEdge(Direction.Axis along, int k, int i, int j) {
        boolean a = at(along, k, i - 1, j - 1);
        boolean b = at(along, k, i, j - 1);
        boolean c = at(along, k, i - 1, j);
        boolean d = at(along, k, i, j);
        int count = (a ? 1 : 0) + (b ? 1 : 0) + (c ? 1 : 0) + (d ? 1 : 0);
        return count == 1 || count == 3 || count == 2 && a == d;
    }

    private boolean at(Direction.Axis along, int k, int i, int j) {
        return switch (along) {
            case X -> cell(k, i, j);
            case Y -> cell(i, k, j);
            case Z -> cell(i, j, k);
        };
    }

    public BlockHitResult clip(Vec3 from, Vec3 to, BlockPos pos) {
        if (isEmpty()) return null;
        Vec3 origin = Vec3.atLowerCornerOf(pos);
        Vec3 a = from.subtract(origin);
        Vec3 b = to.subtract(origin);
        AABB.Hit best = null;
        for (AABB box : toAabbs()) {
            if (box.contains(a.lerp(b, 0.001))) {
                Vec3 d = b.subtract(a);
                return new BlockHitResult(
                    from.lerp(to, 0.001),
                    Direction.getNearest(d.x, d.y, d.z).getOpposite(),
                    pos,
                    true);
            }
            AABB.Hit hit = box.trace(a, b);
            if (hit != null && (best == null || hit.t() < best.t())) best = hit;
        }
        return best == null ? null : new BlockHitResult(from.lerp(to, best.t()), best.side(), pos, false);
    }

    /** Verdadeiro se a face dada do cubo está toda coberta. */
    public boolean isFaceFull(Direction side) {
        double plane = side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1 - EPSILON * 10 : EPSILON * 10;
        Direction.Axis axis = side.getAxis();
        VoxelShape slice = Shapes.create(
            axis == Direction.Axis.X ? plane - EPSILON * 5 : 0,
            axis == Direction.Axis.Y ? plane - EPSILON * 5 : 0,
            axis == Direction.Axis.Z ? plane - EPSILON * 5 : 0,
            axis == Direction.Axis.X ? plane + EPSILON * 5 : 1,
            axis == Direction.Axis.Y ? plane + EPSILON * 5 : 1,
            axis == Direction.Axis.Z ? plane + EPSILON * 5 : 1);
        return !Shapes.joinIsNotEmpty(slice, this, BooleanOp.ONLY_FIRST);
    }

    /**
     * Seção da forma no lado {@code side} do cubo, esticada pelo bloco inteiro; vazia se a forma não chega até lá.
     */
    public VoxelShape getFaceShape(Direction side) {
        if (isEmpty() || Shapes.isBlock(this)) return this;
        Direction.Axis axis = side.getAxis();
        double[] main = axis == Direction.Axis.X ? xs : axis == Direction.Axis.Y ? ys : zs;
        boolean positive = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        double reach = positive ? max(axis) : min(axis);
        if (Math.abs(reach - (positive ? 1 : 0)) > EPSILON) return Shapes.empty();
        int layer = find(main, positive ? 1 - EPSILON * 10 : EPSILON * 10);
        double[] whole = { 0, 1 };
        double[] sx = axis == Direction.Axis.X ? whole : xs;
        double[] sy = axis == Direction.Axis.Y ? whole : ys;
        double[] sz = axis == Direction.Axis.Z ? whole : zs;
        int nx = sx.length - 1;
        int ny = sy.length - 1;
        int nz = sz.length - 1;
        boolean[] slice = new boolean[nx * ny * nz];
        for (int y = 0; y < ny; y++) for (int z = 0; z < nz; z++) for (int x = 0; x < nx; x++)
            slice[(y * nz + z) * nx + x] = switch (axis) {
                case X -> cell(layer, y, z);
                case Y -> cell(x, layer, z);
                case Z -> cell(x, y, layer);
            };
        return new VoxelShape(sx, sy, sz, slice);
    }

    @FunctionalInterface
    public interface Shapes3D {

        void accept(double x1, double y1, double z1, double x2, double y2, double z2);
    }
}
