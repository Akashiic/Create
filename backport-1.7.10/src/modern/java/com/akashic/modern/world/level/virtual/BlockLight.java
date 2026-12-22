package com.akashic.modern.world.level.virtual;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;

/** Luz dos blocos de um mundo virtual, espalhada de uma vez a partir de todos os que brilham. */
public final class BlockLight {

    private final VirtualLevel level;
    private final Map<BlockPos, Integer> values = new HashMap<>();

    public BlockLight(VirtualLevel level) {
        this.level = level;
    }

    public int get(BlockPos pos) {
        return values.getOrDefault(pos, 0);
    }

    public void clear() {
        values.clear();
    }

    /** Refaz tudo. {@code blocks} tem de trazer todos os blocos do mundo. */
    public void update(Map<BlockPos, BlockState> blocks) {
        clear();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        blocks.forEach((pos, state) -> {
            int light = Math.min(15, state.getLightEmission(level, pos));
            if (light > 0) {
                values.put(pos, light);
                queue.add(pos);
            }
        });
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            int light = values.get(pos);
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                BlockState state = blocks.get(next);
                int left = light - Math.max(1, state == null ? 0 : state.getLightBlock(level, next));
                if (left <= get(next)) continue;
                values.put(next, left);
                queue.add(next);
            }
        }
    }
}
