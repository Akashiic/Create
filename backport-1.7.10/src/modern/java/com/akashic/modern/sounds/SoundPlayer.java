package com.akashic.modern.sounds;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/** Quem toca os sons na máquina do jogador. O cliente registra a implementação; no servidor nada soa. */
public interface SoundPlayer {

    /** O mundo em que o jogador desta máquina está, ou {@code null}. */
    World level();

    /** Se é o jogador desta máquina. */
    boolean isLocalPlayer(EntityPlayer player);

    /** @param distanceDelay se o som demora a chegar quando vem de longe */
    void play(World level, double x, double y, double z, SoundEvent sound, SoundSource source, float volume,
        float pitch, boolean distanceDelay);

    /** Toca acompanhando a entidade. */
    void play(Entity entity, SoundEvent sound, SoundSource source, float volume, float pitch);

    static SoundPlayer get() {
        return Holder.instance;
    }

    static void install(SoundPlayer player) {
        Holder.instance = player;
    }

    final class Holder {

        private static volatile SoundPlayer instance = new SoundPlayer() {

            @Override
            public World level() {
                return null;
            }

            @Override
            public boolean isLocalPlayer(EntityPlayer player) {
                return false;
            }

            @Override
            public void play(World level, double x, double y, double z, SoundEvent sound, SoundSource source,
                float volume, float pitch, boolean distanceDelay) {}

            @Override
            public void play(Entity entity, SoundEvent sound, SoundSource source, float volume, float pitch) {}
        };

        private Holder() {}
    }
}
