package com.akashic.modern.client.sounds;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;

/** Alcance de cada arquivo de som. O {@code sounds.json} do 1.7.10 não tem esse campo. */
public final class SoundDistances {

    public static final int DEFAULT = 16;

    private static final Map<ResourceLocation, Integer> DISTANCES = new ConcurrentHashMap<>();

    private SoundDistances() {}

    /** @param name nome do som como aparece no {@code sounds.json} */
    public static void set(ResourceLocation name, int distance) {
        DISTANCES.put(
            new ResourceLocation(name.getResourceDomain(), "sounds/" + name.getResourcePath() + ".ogg"),
            distance);
    }

    /** @param file endereço do arquivo {@code .ogg} */
    public static int get(ResourceLocation file) {
        return DISTANCES.getOrDefault(file, DEFAULT);
    }
}
