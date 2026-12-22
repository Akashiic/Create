package com.akashic.modern.client.sounds;

import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.resources.sounds.Sound;
import com.akashic.modern.client.resources.sounds.SoundInstance;

/** O {@link SoundHandler} do jogo com a cara do gerenciador de som moderno. */
public final class SoundManager {

    public static final Sound EMPTY_SOUND = Sound.EMPTY;

    private static SoundManager instance;

    private final SoundHandler handler;

    private SoundManager(SoundHandler handler) {
        this.handler = handler;
    }

    public static SoundManager of(SoundHandler handler) {
        if (instance == null || instance.handler != handler) instance = new SoundManager(handler);
        return instance;
    }

    public void play(SoundInstance sound) {
        handler.playSound(sound);
    }

    public void playDelayed(SoundInstance sound, int ticks) {
        handler.playDelayedSound(sound, ticks);
    }

    public void stop(SoundInstance sound) {
        handler.stopSound(sound);
    }

    public void stop() {
        handler.stopSounds();
    }

    public boolean isActive(SoundInstance sound) {
        return handler.isSoundPlaying(sound);
    }

    /** {@code null} se o som não existe. */
    public WeighedSoundEvents getSoundEvent(ResourceLocation name) {
        SoundEventAccessorComposite pool = handler.getSound(name);
        return pool == null ? null : new WeighedSoundEvents(pool);
    }
}
