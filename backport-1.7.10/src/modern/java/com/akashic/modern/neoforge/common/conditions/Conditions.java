package com.akashic.modern.neoforge.common.conditions;

import java.util.function.Function;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.registries.RegistryBuilder;
import com.akashic.modern.resources.ResourceKey;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

/** Registro dos tipos de condição, com os do NeoForge. */
final class Conditions {

    static final ResourceKey<Registry<MapCodec<? extends ICondition>>> REGISTRY = ResourceKey
        .createRegistryKey(new ResourceLocation("neoforge", "condition_codecs"));

    private Conditions() {}

    static Codec<ICondition> codec() {
        Registry<MapCodec<? extends ICondition>> types = BuiltInRegistries
            .register(new RegistryBuilder<>(REGISTRY).create());
        add(types, "mod_loaded", ModLoadedCondition.CODEC);
        add(types, "item_exists", ItemExistsCondition.CODEC);
        add(types, "tag_empty", TagEmptyCondition.CODEC);
        add(types, "true", TrueCondition.CODEC);
        add(types, "false", FalseCondition.CODEC);
        // Estes leem outras condições, então só podem ser montados depois que o codec geral existe.
        Codec<ICondition> any = types.byNameCodec()
            .dispatch(ICondition::codec, Function.identity());
        add(types, "not", NotCondition.CODEC);
        add(types, "and", AndCondition.CODEC);
        add(types, "or", OrCondition.CODEC);
        return any;
    }

    private static void add(Registry<MapCodec<? extends ICondition>> types, String name,
        MapCodec<? extends ICondition> codec) {
        types.add(new ResourceLocation("neoforge", name), codec);
    }
}
