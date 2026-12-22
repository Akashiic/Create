package com.akashic.modern.world.level.block.entity;

import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.BellBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/** O balanço do sino. Não grava nada: um sino que tocava quando o mundo fechou volta parado. */
public class BellBlockEntity extends ModernBlockEntity implements BellBlock.Ringable {

    private static final int RING = 1;
    private static final int SWING = 50;

    /** Há quantos tiques balança. */
    public int ticks;
    public boolean shaking;
    public Direction clickDirection = Direction.NORTH;

    public BellBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityType.BELL, pos, state);
    }

    @Override
    public void onHit(Direction direction) {
        swing(direction);
        level.blockEvent(getBlockPos(), getBlockState().getBlock(), RING, direction.get3DDataValue());
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != RING) return super.triggerEvent(id, param);
        swing(Direction.from3DDataValue(param));
        return true;
    }

    private void swing(Direction direction) {
        clickDirection = direction;
        ticks = 0;
        shaking = true;
    }

    public static void tick(World level, BlockPos pos, BlockState state, BellBlockEntity be) {
        if (be.shaking && ++be.ticks >= SWING) {
            be.shaking = false;
            be.ticks = 0;
        }
    }
}
