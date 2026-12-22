package com.akashic.modern.client.resources.sounds;

import net.minecraft.client.audio.ITickableSound;

/** Som que muda enquanto toca. */
public interface TickableSoundInstance extends SoundInstance, ITickableSound {

    boolean isStopped();

    void tick();

    @Override
    default boolean isDonePlaying() {
        return isStopped();
    }

    @Override
    default void update() {
        tick();
    }
}
