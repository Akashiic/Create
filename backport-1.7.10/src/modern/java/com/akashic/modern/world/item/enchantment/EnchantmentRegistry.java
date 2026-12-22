package com.akashic.modern.world.item.enchantment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;

/**
 * Vista dos encantamentos do 1.7.10, que só têm número. Os do jogo recebem o nome moderno; os de outros mods, o nome
 * interno deles no domínio {@code legacy}; os do port, o nome com que foram criados.
 */
public final class EnchantmentRegistry implements Registry<Enchantment> {

    public static final EnchantmentRegistry INSTANCE = new EnchantmentRegistry();

    private static final Map<Integer, String> VANILLA = new HashMap<>();
    private static final Map<Integer, ResourceLocation> NAMED = new HashMap<>();
    private static final Map<Integer, Enchantment> WRAPPED = new HashMap<>();

    static {
        String[] names = { "0 protection", "1 fire_protection", "2 feather_falling", "3 blast_protection",
            "4 projectile_protection", "5 respiration", "6 aqua_affinity", "7 thorns", "16 sharpness", "17 smite",
            "18 bane_of_arthropods", "19 knockback", "20 fire_aspect", "21 looting", "32 efficiency", "33 silk_touch",
            "34 unbreaking", "35 fortune", "48 power", "49 punch", "50 flame", "51 infinity", "61 luck_of_the_sea",
            "62 lure" };
        for (String n : names) {
            String[] parts = n.split(" ");
            VANILLA.put(Integer.parseInt(parts[0]), parts[1]);
        }
    }

    private EnchantmentRegistry() {}

    static synchronized Enchantment wrap(net.minecraft.enchantment.Enchantment legacy) {
        if (legacy == null) return null;
        Enchantment found = WRAPPED.get(legacy.effectId);
        // Alguns mods trocam o encantamento de um número por outro.
        if (found == null || found.legacy() != legacy) WRAPPED.put(legacy.effectId, found = new Enchantment(legacy));
        return found;
    }

    private static List<Enchantment> all() {
        List<Enchantment> found = new ArrayList<>();
        for (net.minecraft.enchantment.Enchantment e : net.minecraft.enchantment.Enchantment.enchantmentsList)
            if (e != null) found.add(wrap(e));
        return found;
    }

    @Override
    public ResourceKey<? extends Registry<Enchantment>> key() {
        return Registries.ENCHANTMENT;
    }

    @Override
    public ResourceLocation getKey(Enchantment value) {
        if (value == null) return null;
        int id = value.legacy().effectId;
        synchronized (EnchantmentRegistry.class) {
            ResourceLocation named = NAMED.get(id);
            if (named != null) return named;
        }
        String vanilla = VANILLA.get(id);
        if (vanilla != null) return new ResourceLocation(vanilla);
        String name = value.legacy()
            .getName();
        name = name.substring(name.indexOf('.') + 1)
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9_./-]", "_");
        // O Et Futurum traz estes dois do jogo moderno.
        if (name.equals("mending") || name.equals("frost_walker")) return new ResourceLocation(name);
        return new ResourceLocation("legacy", name);
    }

    @Override
    public Enchantment get(ResourceLocation name) {
        for (Enchantment e : all()) if (getKey(e).equals(name)) return e;
        return null;
    }

    @Override
    public boolean containsKey(ResourceLocation name) {
        return get(name) != null;
    }

    @Override
    public int getId(Enchantment value) {
        return value.legacy().effectId;
    }

    @Override
    public Enchantment byId(int id) {
        net.minecraft.enchantment.Enchantment[] list = net.minecraft.enchantment.Enchantment.enchantmentsList;
        return id < 0 || id >= list.length ? null : wrap(list[id]);
    }

    @Override
    public Set<ResourceLocation> keySet() {
        Set<ResourceLocation> names = new LinkedHashSet<>();
        for (Enchantment e : all()) names.add(getKey(e));
        return names;
    }

    @Override
    public Iterator<Enchantment> iterator() {
        return all().iterator();
    }

    /** Dá nome a um encantamento do 1.7.10 já criado. */
    @Override
    public void add(ResourceLocation name, Enchantment value) {
        synchronized (EnchantmentRegistry.class) {
            NAMED.put(value.legacy().effectId, name);
        }
    }
}
