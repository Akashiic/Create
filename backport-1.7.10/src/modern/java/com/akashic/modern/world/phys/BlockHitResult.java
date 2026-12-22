package com.akashic.modern.world.phys;

import net.minecraft.util.MovingObjectPosition;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;

public class BlockHitResult extends HitResult {

    private final Direction direction;
    private final BlockPos blockPos;
    private final boolean miss;
    private final boolean inside;

    public BlockHitResult(Vec3 location, Direction direction, BlockPos blockPos, boolean inside) {
        this(false, location, direction, blockPos, inside);
    }

    private BlockHitResult(boolean miss, Vec3 location, Direction direction, BlockPos blockPos, boolean inside) {
        super(location);
        this.miss = miss;
        this.direction = direction;
        this.blockPos = blockPos;
        this.inside = inside;
    }

    public static BlockHitResult miss(Vec3 location, Direction direction, BlockPos pos) {
        return new BlockHitResult(true, location, direction, pos, false);
    }

    public static BlockHitResult of(MovingObjectPosition hit) {
        return new BlockHitResult(
            Vec3.of(hit.hitVec),
            Direction.from3DDataValue(hit.sideHit),
            BlockPos.of(hit),
            false);
    }

    public MovingObjectPosition toLegacy() {
        return new MovingObjectPosition(
            blockPos.getX(),
            blockPos.getY(),
            blockPos.getZ(),
            direction.get3DDataValue(),
            location.toLegacy());
    }

    public BlockHitResult withDirection(Direction direction) {
        return new BlockHitResult(miss, location, direction, blockPos, inside);
    }

    public BlockHitResult withPosition(BlockPos pos) {
        return new BlockHitResult(miss, location, direction, pos, inside);
    }

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public Direction getDirection() {
        return direction;
    }

    public boolean isInside() {
        return inside;
    }

    @Override
    public Type getType() {
        return miss ? Type.MISS : Type.BLOCK;
    }
}
