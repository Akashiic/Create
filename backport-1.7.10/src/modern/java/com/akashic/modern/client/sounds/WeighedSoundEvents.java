package com.akashic.modern.client.sounds;

import java.util.Random;

import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundPoolEntry;

import com.akashic.modern.client.resources.sounds.Sound;

/** Os arquivos entre os quais um som é sorteado. */
public final class WeighedSoundEvents {

    private final SoundEventAccessorComposite pool;

    public WeighedSoundEvents(SoundEventAccessorComposite pool) {
        this.pool = pool;
    }

    public int getWeight() {
        return pool.func_148721_a();
    }

    /** O 1.7.10 sorteia com o gerador dele, e por isso {@code random} não é usado. */
    public Sound getSound(Random random) {
        SoundPoolEntry entry = pool.func_148720_g();
        return entry == SoundHandler.missing_sound ? Sound.EMPTY : new Sound(entry);
    }
}
