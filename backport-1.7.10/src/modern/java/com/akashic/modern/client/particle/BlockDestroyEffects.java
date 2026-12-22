package com.akashic.modern.client.particle;

import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.extensions.common.IClientBlockExtensions;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;

/** Partículas de bater e quebrar dos blocos do port, que no jogo moderno seguem a forma do bloco. */
public final class BlockDestroyEffects {

    private static final double SPACING = 0.25;

    private BlockDestroyEffects() {}

    /** @return verdadeiro se o bloco já soltou as partículas dele */
    public static boolean hit(BlockState state, World level, MovingObjectPosition target, EffectRenderer manager) {
        return IClientBlockExtensions.of(state)
            .addHitEffects(state, level, BlockHitResult.of(target), manager);
    }

    /** Solta a partícula de bater do bloco que está em {@code pos}, que pode não ser o que o jogador mira. */
    public static void crack(EffectRenderer manager, BlockPos pos, Direction side) {
        manager.addBlockHitEffects(pos.getX(), pos.getY(), pos.getZ(), side.ordinal());
    }

    public static void destroy(BlockState state, World level, BlockPos pos, EffectRenderer manager) {
        if (IClientBlockExtensions.of(state)
            .addDestroyEffects(state, level, pos, manager)) return;
        TextureAtlasSprite texture = BlockRenderDispatcher.INSTANCE.getTexture(state, level, pos);
        state.getShape(level, pos)
            .forAllBoxes((x1, y1, z1, x2, y2, z2) -> {
                double width = Math.min(1, x2 - x1);
                double height = Math.min(1, y2 - y1);
                double depth = Math.min(1, z2 - z1);
                int countX = Math.max(2, Mth.ceil(width / SPACING));
                int countY = Math.max(2, Mth.ceil(height / SPACING));
                int countZ = Math.max(2, Mth.ceil(depth / SPACING));
                for (int i = 0; i < countX; i++) for (int j = 0; j < countY; j++) for (int k = 0; k < countZ; k++) {
                    double x = (i + 0.5) / countX;
                    double y = (j + 0.5) / countY;
                    double z = (k + 0.5) / countZ;
                    EntityDiggingFX particle = new EntityDiggingFX(
                        level,
                        pos.getX() + x * width + x1,
                        pos.getY() + y * height + y1,
                        pos.getZ() + z * depth + z1,
                        x - 0.5,
                        y - 0.5,
                        z - 0.5,
                        state.getBlock(),
                        state.getMeta());
                    particle.applyColourMultiplier(pos.getX(), pos.getY(), pos.getZ());
                    particle.setParticleIcon(texture);
                    manager.addEffect(particle);
                }
            });
    }
}
