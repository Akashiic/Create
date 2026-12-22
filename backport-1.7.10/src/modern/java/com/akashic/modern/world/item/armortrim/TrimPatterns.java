package com.akashic.modern.world.item.armortrim;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.resources.ResourceKey;

public final class TrimPatterns {

    public static final ResourceKey<TrimPattern> SENTRY = register("sentry");
    public static final ResourceKey<TrimPattern> DUNE = register("dune");
    public static final ResourceKey<TrimPattern> COAST = register("coast");
    public static final ResourceKey<TrimPattern> WILD = register("wild");
    public static final ResourceKey<TrimPattern> WARD = register("ward");
    public static final ResourceKey<TrimPattern> EYE = register("eye");
    public static final ResourceKey<TrimPattern> VEX = register("vex");
    public static final ResourceKey<TrimPattern> TIDE = register("tide");
    public static final ResourceKey<TrimPattern> SNOUT = register("snout");
    public static final ResourceKey<TrimPattern> RIB = register("rib");
    public static final ResourceKey<TrimPattern> SPIRE = register("spire");
    public static final ResourceKey<TrimPattern> WAYFINDER = register("wayfinder");
    public static final ResourceKey<TrimPattern> SHAPER = register("shaper");
    public static final ResourceKey<TrimPattern> SILENCE = register("silence");
    public static final ResourceKey<TrimPattern> RAISER = register("raiser");
    public static final ResourceKey<TrimPattern> HOST = register("host");
    public static final ResourceKey<TrimPattern> FLOW = register("flow");
    public static final ResourceKey<TrimPattern> BOLT = register("bolt");

    private TrimPatterns() {}

    private static ResourceKey<TrimPattern> register(String name) {
        ResourceLocation id = new ResourceLocation(name);
        BuiltInRegistries.get(Registries.TRIM_PATTERN)
            .add(id, new TrimPattern(id, Component.translatable("trim_pattern.minecraft." + name)));
        return ResourceKey.create(Registries.TRIM_PATTERN, id);
    }
}
