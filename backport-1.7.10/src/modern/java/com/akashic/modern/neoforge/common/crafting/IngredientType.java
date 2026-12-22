package com.akashic.modern.neoforge.common.crafting;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.resources.ResourceKey;
import com.mojang.serialization.MapCodec;

/** Formato de um {@link ICustomIngredient} nos arquivos e na rede. */
public record IngredientType<T extends ICustomIngredient>(MapCodec<T> codec,
    StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {

    public static final ResourceKey<Registry<IngredientType<?>>> REGISTRY = ResourceKey
        .createRegistryKey(new ResourceLocation("neoforge", "ingredient_type"));

    public static final IngredientType<CompoundIngredient> COMPOUND = new IngredientType<>(CompoundIngredient.CODEC);
    public static final IngredientType<DataComponentIngredient> DATA_COMPONENTS = new IngredientType<>(
        DataComponentIngredient.CODEC);
    public static final IngredientType<DifferenceIngredient> DIFFERENCE = new IngredientType<>(DifferenceIngredient.CODEC);
    public static final IngredientType<IntersectionIngredient> INTERSECTION = new IngredientType<>(
        IntersectionIngredient.CODEC);
    public static final IngredientType<BlockTagIngredient> BLOCK_TAG = new IngredientType<>(BlockTagIngredient.CODEC);

    static {
        add("compound", COMPOUND);
        add("components", DATA_COMPONENTS);
        add("difference", DIFFERENCE);
        add("intersection", INTERSECTION);
        add("block_tag", BLOCK_TAG);
    }

    public IngredientType(MapCodec<T> codec) {
        this(codec, ByteBufCodecs.fromCodec(codec.codec()));
    }

    private static void add(String name, IngredientType<?> type) {
        registry().add(new ResourceLocation("neoforge", name), type);
    }

    public static Registry<IngredientType<?>> registry() {
        return BuiltInRegistries.get(REGISTRY);
    }
}
