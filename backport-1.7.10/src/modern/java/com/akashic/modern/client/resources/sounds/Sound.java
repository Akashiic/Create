package com.akashic.modern.client.resources.sounds;

import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundPoolEntry;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.sounds.SoundDistances;

/** Um arquivo de som sorteado para tocar. */
public final class Sound {

    public static final Sound EMPTY = new Sound(SoundHandler.missing_sound);

    private final SoundPoolEntry entry;

    public Sound(SoundPoolEntry entry) {
        this.entry = entry;
    }

    /** O mesmo arquivo como o 1.7.10 o conhece. */
    public SoundPoolEntry entry() {
        return entry;
    }

    /** Endereço do arquivo, já com a pasta e a extensão. */
    public ResourceLocation getPath() {
        return entry.getSoundPoolEntryLocation();
    }

    /** Endereço como aparece no {@code sounds.json}. */
    public ResourceLocation getLocation() {
        String path = getPath().getResourcePath();
        if (path.startsWith("sounds/") && path.endsWith(".ogg")) path = path.substring(7, path.length() - 4);
        return new ResourceLocation(getPath().getResourceDomain(), path);
    }

    public boolean shouldStream() {
        return entry.func_148648_d();
    }

    /** A quantos blocos o som some, no volume 1. */
    public int getAttenuationDistance() {
        return SoundDistances.get(getPath());
    }

    @Override
    public String toString() {
        return "Sound[" + getLocation() + "]";
    }
}
