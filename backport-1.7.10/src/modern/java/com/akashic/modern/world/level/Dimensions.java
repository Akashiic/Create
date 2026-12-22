package com.akashic.modern.world.level;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;

/** Dimensões do 1.7.10, que têm número, pelas chaves do jogo moderno. As dos mods viram {@code minecraft:dim_<número>}. */
public final class Dimensions {

    public static final ResourceKey<World> OVERWORLD = create("overworld");
    public static final ResourceKey<World> NETHER = create("the_nether");
    public static final ResourceKey<World> END = create("the_end");

    private static final Map<Integer, ResourceKey<World>> OTHERS = new ConcurrentHashMap<>();

    private Dimensions() {}

    private static ResourceKey<World> create(String name) {
        return ResourceKey.create(Registries.DIMENSION, new ResourceLocation(name));
    }

    public static ResourceKey<World> key(int id) {
        return switch (id) {
            case 0 -> OVERWORLD;
            case -1 -> NETHER;
            case 1 -> END;
            default -> OTHERS.computeIfAbsent(id, i -> create("dim_" + i));
        };
    }

    /** Número da dimensão, ou {@code null} se a chave não veio daqui. */
    public static Integer id(ResourceKey<World> key) {
        if (key == OVERWORLD) return 0;
        if (key == NETHER) return -1;
        if (key == END) return 1;
        String path = key.location()
            .getResourcePath();
        try {
            return path.startsWith("dim_") ? Integer.valueOf(path.substring(4)) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
