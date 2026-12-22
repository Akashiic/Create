package com.akashic.modern.world.level;

import java.util.function.BiFunction;

import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/** Raio que percorre os blocos do mundo um a um, na ordem em que os atravessa. */
public final class RayCast {

    private RayCast() {}

    public static BlockHitResult clip(IBlockAccess level, ClipContext context) {
        Vec3 from = context.getFrom();
        Vec3 to = context.getTo();
        BlockHitResult hit = traverse(from, to, (pos, ignored) -> {
            BlockState state = level.getBlockState(pos);
            BlockHitResult block = clipWithInteraction(
                context.getBlockShape(state, level, pos),
                from,
                to,
                pos);
            VoxelShape fluidShape = context.getFluidShape(level.getFluidState(pos), level, pos);
            BlockHitResult fluid = fluidShape.clip(from, to, pos);
            if (block == null) return fluid;
            if (fluid == null) return block;
            return from.distanceToSqr(block.getLocation()) <= from.distanceToSqr(fluid.getLocation()) ? block : fluid;
        });
        if (hit != null) return hit;
        Vec3 back = from.subtract(to);
        return BlockHitResult.miss(to, Direction.getNearest(back.x, back.y, back.z), BlockPos.containing(to));
    }

    private static BlockHitResult clipWithInteraction(VoxelShape shape, Vec3 from, Vec3 to, BlockPos pos) {
        return shape.clip(from, to, pos);
    }

    /** Primeiro resultado não nulo entre os blocos que o raio atravessa, ou {@code null}. */
    public static <T> T traverse(Vec3 from, Vec3 to, BiFunction<BlockPos, Void, T> test) {
        if (from.equals(to)) return null;
        // Recuo mínimo nas pontas, para um raio que começa ou acaba exatamente na divisa não pular um bloco.
        double tx = lerp(to.x, from.x);
        double ty = lerp(to.y, from.y);
        double tz = lerp(to.z, from.z);
        double fx = lerp(from.x, to.x);
        double fy = lerp(from.y, to.y);
        double fz = lerp(from.z, to.z);
        int x = MathHelper.floor_double(fx);
        int y = MathHelper.floor_double(fy);
        int z = MathHelper.floor_double(fz);
        T found = test.apply(new BlockPos(x, y, z), null);
        if (found != null) return found;
        double dx = tx - fx;
        double dy = ty - fy;
        double dz = tz - fz;
        int sx = (int) Math.signum(dx);
        int sy = (int) Math.signum(dy);
        int sz = (int) Math.signum(dz);
        double stepX = sx == 0 ? Double.MAX_VALUE : sx / dx;
        double stepY = sy == 0 ? Double.MAX_VALUE : sy / dy;
        double stepZ = sz == 0 ? Double.MAX_VALUE : sz / dz;
        double nextX = stepX * (sx > 0 ? 1 - frac(fx) : frac(fx));
        double nextY = stepY * (sy > 0 ? 1 - frac(fy) : frac(fy));
        double nextZ = stepZ * (sz > 0 ? 1 - frac(fz) : frac(fz));
        while (nextX <= 1 || nextY <= 1 || nextZ <= 1) {
            if (nextX < nextY && nextX < nextZ) {
                x += sx;
                nextX += stepX;
            } else if (nextX >= nextY && nextY < nextZ) {
                y += sy;
                nextY += stepY;
            } else {
                z += sz;
                nextZ += stepZ;
            }
            found = test.apply(new BlockPos(x, y, z), null);
            if (found != null) return found;
        }
        return null;
    }

    private static double lerp(double value, double other) {
        return value - 1.0E-7 * (other - value);
    }

    private static double frac(double value) {
        return value - Math.floor(value);
    }
}
