package com.akashic.modern.world.effect;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;

/**
 * Vista dos efeitos do 1.7.10, que só têm número. Os vanilla ganham o nome moderno e os de outros mods um nome tirado da
 * chave de tradução.
 */
public final class MobEffectRegistry implements Registry<Potion> {

    /**
     * Nomes modernos na ordem dos números do 1.7.10. A tabela é por número, e não pelos campos de {@link Potion}, porque
     * este registro pode ser criado no meio da inicialização dela, com os campos ainda nulos.
     */
    private static final String[] VANILLA = { null, "speed", "slowness", "haste", "mining_fatigue", "strength",
        "instant_health", "instant_damage", "jump_boost", "nausea", "regeneration", "resistance", "fire_resistance",
        "water_breathing", "invisibility", "blindness", "night_vision", "hunger", "weakness", "poison", "wither",
        "health_boost", "absorption", "saturation" };

    private static final Map<ResourceLocation, Integer> VANILLA_IDS = new HashMap<>();

    static {
        for (int id = 1; id < VANILLA.length; id++) VANILLA_IDS.put(new ResourceLocation(VANILLA[id]), id);
    }

    private final BiMap<ResourceLocation, Potion> named = HashBiMap.create();

    @Override
    public ResourceKey<Registry<Potion>> key() {
        return Registries.MOB_EFFECT;
    }

    /** Dá um nome a um efeito que já ocupa um número em {@link Potion#potionTypes}. */
    @Override
    public void add(ResourceLocation name, Potion value) {
        if (VANILLA_IDS.containsKey(name) || named.putIfAbsent(name, value) != null) throw new IllegalStateException("Nome repetido: " + name);
    }

    @Override
    public ResourceLocation getKey(Potion value) {
        if (value == null) return null;
        if (value.id > 0 && value.id < VANILLA.length) return new ResourceLocation(VANILLA[value.id]);
        ResourceLocation name = named.inverse()
            .get(value);
        return name != null ? name : new ResourceLocation(
            "potion",
            String.valueOf(value.getName())
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9_./-]", "_"));
    }

    @Override
    public Potion get(ResourceLocation name) {
        Integer vanilla = VANILLA_IDS.get(name);
        if (vanilla != null) return Potion.potionTypes[vanilla];
        Potion known = named.get(name);
        if (known != null) return known;
        for (Potion p : this) if (getKey(p).equals(name)) return p;
        return null;
    }

    @Override
    public boolean containsKey(ResourceLocation name) {
        return get(name) != null;
    }

    @Override
    public int getId(Potion value) {
        return value == null ? -1 : value.id;
    }

    @Override
    public Potion byId(int id) {
        return id >= 0 && id < Potion.potionTypes.length ? Potion.potionTypes[id] : null;
    }

    @Override
    public Set<ResourceLocation> keySet() {
        Set<ResourceLocation> names = new LinkedHashSet<>();
        for (Potion p : this) names.add(getKey(p));
        return names;
    }

    @Override
    public Iterator<Potion> iterator() {
        return Arrays.stream(Potion.potionTypes)
            .filter(Objects::nonNull)
            .iterator();
    }
}
