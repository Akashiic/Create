package com.akashic.modern.world.item.armortrim;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.resources.ResourceKey;

public final class TrimMaterials {

    public static final ResourceKey<TrimMaterial> QUARTZ = register("quartz");
    public static final ResourceKey<TrimMaterial> IRON = register("iron");
    public static final ResourceKey<TrimMaterial> NETHERITE = register("netherite");
    public static final ResourceKey<TrimMaterial> REDSTONE = register("redstone");
    public static final ResourceKey<TrimMaterial> COPPER = register("copper");
    public static final ResourceKey<TrimMaterial> GOLD = register("gold");
    public static final ResourceKey<TrimMaterial> EMERALD = register("emerald");
    public static final ResourceKey<TrimMaterial> DIAMOND = register("diamond");
    public static final ResourceKey<TrimMaterial> LAPIS = register("lapis");
    public static final ResourceKey<TrimMaterial> AMETHYST = register("amethyst");

    private TrimMaterials() {}

    private static ResourceKey<TrimMaterial> register(String name) {
        ResourceLocation id = new ResourceLocation(name);
        BuiltInRegistries.get(Registries.TRIM_MATERIAL)
            .add(id, new TrimMaterial(id, Component.translatable("trim_material.minecraft." + name)));
        return ResourceKey.create(Registries.TRIM_MATERIAL, id);
    }
}
