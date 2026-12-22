package com.akashic.modern.client.resources.sounds;

import java.util.Random;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Holder;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;

/** Som parado num lugar, com volume e tom fixos. */
public class SimpleSoundInstance extends AbstractSoundInstance {

    /** Volume com que o jogo toca o clique dos botões. */
    private static final float UI_VOLUME = 0.25F;

    public SimpleSoundInstance(SoundEvent event, SoundSource source, float volume, float pitch, Random random,
        BlockPos pos) {
        this(event, source, volume, pitch, random, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public SimpleSoundInstance(SoundEvent event, SoundSource source, float volume, float pitch, Random random,
        double x, double y, double z) {
        this(
            event.getLocation(),
            source,
            volume,
            pitch,
            random,
            false,
            0,
            Attenuation.LINEAR,
            x,
            y,
            z,
            false);
    }

    public SimpleSoundInstance(ResourceLocation location, SoundSource source, float volume, float pitch,
        Random random, boolean looping, int delay, Attenuation attenuation, double x, double y, double z,
        boolean relative) {
        super(location, source, random);
        this.volume = volume;
        this.pitch = pitch;
        this.looping = looping;
        this.delay = delay;
        this.attenuation = attenuation;
        this.x = x;
        this.y = y;
        this.z = z;
        this.relative = relative;
    }

    /** Som de tela: soa igual onde quer que o jogador esteja. */
    public static SimpleSoundInstance forUI(SoundEvent event, float pitch) {
        return forUI(event, pitch, UI_VOLUME);
    }

    public static SimpleSoundInstance forUI(Holder<SoundEvent> event, float pitch) {
        return forUI(event.value(), pitch);
    }

    public static SimpleSoundInstance forUI(SoundEvent event, float pitch, float volume) {
        return new SimpleSoundInstance(
            event.getLocation(),
            SoundSource.MASTER,
            volume,
            pitch,
            SoundInstance.createUnseededRandom(),
            false,
            0,
            Attenuation.NONE,
            0,
            0,
            0,
            true);
    }
}
