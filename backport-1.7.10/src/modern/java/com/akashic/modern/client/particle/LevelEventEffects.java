package com.akashic.modern.client.particle;

import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.world.level.block.BlockLogic;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.world.level.block.LevelEvent;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.level.block.state.BlockState;

/** Efeitos de {@link LevelEvent} que o 1.7.10 não tem ou faz de outro jeito. */
public final class LevelEventEffects {

    private LevelEventEffects() {}

    /** @return falso se o evento é do 1.7.10 */
    public static boolean play(World level, int event, BlockPos pos, int data) {
        Random random = level.rand;
        switch (event) {
            case LevelEvent.LAVA_FIZZ -> {
                double x = pos.getX();
                double y = pos.getY();
                double z = pos.getZ();
                level.playSound(
                    x + 0.5,
                    y + 0.5,
                    z + 0.5,
                    "random.fizz",
                    0.5F,
                    2.6F + (random.nextFloat() - random.nextFloat()) * 0.8F,
                    false);
                for (int i = 0; i < 8; i++) level.addParticle(
                    ParticleTypes.LARGE_SMOKE,
                    x + random.nextDouble(),
                    y + 1.2,
                    z + random.nextDouble(),
                    0,
                    0,
                    0);
            }
            case LevelEvent.SHOOT_SMOKE_DIRECTION -> shoot(level, Direction.from3DDataValue(data), pos, ParticleTypes.SMOKE);
            case LevelEvent.DESTROY_BLOCK_STATE -> destroy(level, pos, BlockLogic.stateById(data));
            case LevelEvent.PARTICLES_AND_SOUND_WAX_ON -> {
                level.playSound(
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    SoundEvents.HONEYCOMB_WAX_ON.id(),
                    1,
                    1,
                    false);
                onFaces(level, pos, ParticleTypes.WAX_ON);
            }
            case LevelEvent.PARTICLES_WAX_OFF -> onFaces(level, pos, ParticleTypes.WAX_OFF);
            case LevelEvent.PARTICLES_SCRAPE -> onFaces(level, pos, ParticleTypes.SCRAPE);
            default -> {
                return false;
            }
        }
        return true;
    }

    private static void destroy(World level, BlockPos pos, BlockState state) {
        if (state.isAir()) return;
        SoundType sound = state.getSoundType(level, pos, null);
        level.playSound(
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            sound.getBreakSound(),
            (sound.getVolume() + 1) / 2,
            sound.getPitch() * 0.8F,
            false);
        var particles = Minecraft.getMinecraft().effectRenderer;
        if (state.getBlock() instanceof ModernBlock) BlockDestroyEffects.destroy(state, level, pos, particles);
        else particles.addBlockDestroyEffects(pos.getX(), pos.getY(), pos.getZ(), state.getBlock(), state.getMeta());
    }

    private static void shoot(World level, Direction to, BlockPos pos, ParticleOptions particle) {
        Random random = level.rand;
        int dx = to.getStepX();
        int dy = to.getStepY();
        int dz = to.getStepZ();
        for (int i = 0; i < 10; i++) {
            double speed = random.nextDouble() * 0.2 + 0.01;
            level.addParticle(
                particle,
                pos.getX() + 0.5 + dx * 0.61 + (random.nextDouble() - 0.5) * dz * 0.5,
                pos.getY() + 0.5 + dy * 0.61 + (random.nextDouble() - 0.5) * dy * 0.5,
                pos.getZ() + 0.5 + dz * 0.61 + (random.nextDouble() - 0.5) * dx * 0.5,
                dx * speed + random.nextGaussian() * 0.01,
                dy * speed + random.nextGaussian() * 0.01,
                dz * speed + random.nextGaussian() * 0.01);
        }
    }

    /** De 3 a 5 partículas em cada face, como no cobre raspado do jogo moderno. */
    private static void onFaces(World level, BlockPos pos, ParticleOptions particle) {
        Random random = level.rand;
        for (Direction face : Direction.values()) {
            int count = 3 + random.nextInt(3);
            for (int i = 0; i < count; i++) level.addParticle(
                particle,
                pos.getX() + 0.5 + spread(random, face.getStepX()),
                pos.getY() + 0.5 + spread(random, face.getStepY()),
                pos.getZ() + 0.5 + spread(random, face.getStepZ()),
                face.getStepX() == 0 ? random.nextDouble() - 0.5 : 0,
                face.getStepY() == 0 ? random.nextDouble() - 0.5 : 0,
                face.getStepZ() == 0 ? random.nextDouble() - 0.5 : 0);
        }
    }

    private static double spread(Random random, int step) {
        return step == 0 ? random.nextDouble() - 0.5 : step * 0.55;
    }
}
