package com.akashic.modern.world.level.block;

import java.util.Optional;
import java.util.Random;

import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/** Bloco que envelhece com o tempo, mais devagar perto de outros mais novos do que ele. */
public interface ChangeOverTimeBlock<T extends Enum<T>> {

    int SCAN_DISTANCE = 4;
    /** Uma vez por dia de jogo, em média, com a velocidade normal de sorteio. */
    float CHANCE_PER_TICK = 0.05688889F;

    Optional<BlockState> getNext(BlockState state);

    float getChanceModifier();

    T getAge();

    default void changeOverTime(BlockState state, WorldServer level, BlockPos pos, Random random) {
        if (random.nextFloat() < CHANCE_PER_TICK) getNextState(state, level, pos, random)
            .ifPresent(next -> level.setBlockAndUpdate(pos, next));
    }

    default Optional<BlockState> getNextState(BlockState state, WorldServer level, BlockPos pos, Random random) {
        int age = getAge().ordinal();
        int same = 0, older = 0;
        for (int dx = -SCAN_DISTANCE; dx <= SCAN_DISTANCE; dx++) {
            for (int dy = -SCAN_DISTANCE; dy <= SCAN_DISTANCE; dy++) {
                for (int dz = -SCAN_DISTANCE; dz <= SCAN_DISTANCE; dz++) {
                    int distance = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
                    if (distance == 0 || distance > SCAN_DISTANCE) continue;
                    if (!(level.getBlock(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz) instanceof ChangeOverTimeBlock<?> other)
                        || other.getAge()
                            .getDeclaringClass() != getAge().getDeclaringClass())
                        continue;
                    int otherAge = other.getAge()
                        .ordinal();
                    if (otherAge < age) return Optional.empty();
                    if (otherAge > age) older++;
                    else same++;
                }
            }
        }
        float share = (older + 1F) / (older + same + 1F);
        return random.nextFloat() < share * share * getChanceModifier() ? getNext(state) : Optional.empty();
    }
}
