package com.akashic.modern.neoforge.registries;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.neoforge.common.crafting.IngredientType;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.attachment.AttachmentType;
import com.akashic.modern.neoforge.common.crafting.IngredientType;
import com.akashic.modern.neoforge.common.world.BiomeModifier;
import com.akashic.modern.neoforge.fluids.crafting.FluidIngredientType;
import com.akashic.modern.neoforge.fluids.crafting.FluidIngredientTypes;
import com.akashic.modern.network.syncher.EntityDataSerializer;
import com.akashic.modern.resources.ResourceKey;

/** Registros que o NeoForge acrescenta aos do jogo. */
public final class NeoForgeRegistries {

    public static final Registry<AttachmentType<?>> ATTACHMENT_TYPES = create(Keys.ATTACHMENT_TYPES);
    public static final Registry<FluidIngredientType<?>> FLUID_INGREDIENT_TYPES = create(Keys.FLUID_INGREDIENT_TYPES);

    public static final Registry<IngredientType<?>> INGREDIENT_TYPES = IngredientType.registry();

    static {
        FluidIngredientTypes.registerAll(FLUID_INGREDIENT_TYPES);
    }

    private NeoForgeRegistries() {}

    private static <T> Registry<T> create(ResourceKey<Registry<T>> key) {
        return BuiltInRegistries.register(new RegistryBuilder<>(key).create());
    }

    public static final class Keys {

        public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = key("attachment_types");
        public static final ResourceKey<Registry<FluidIngredientType<?>>> FLUID_INGREDIENT_TYPES = key(
            "fluid_ingredient_type");
        public static final ResourceKey<Registry<IngredientType<?>>> INGREDIENT_TYPES = IngredientType.REGISTRY;
        public static final ResourceKey<Registry<BiomeModifier>> BIOME_MODIFIERS = Registries.BIOME_MODIFIER;

        /** Os dados sincronizados de entidade do port usam um registro só, o do jogo. */
        public static final ResourceKey<Registry<EntityDataSerializer<?>>> ENTITY_DATA_SERIALIZERS = Registries.ENTITY_DATA_SERIALIZER;

        private Keys() {}

        private static <T> ResourceKey<Registry<T>> key(String name) {
            return ResourceKey.createRegistryKey(new ResourceLocation("neoforge", name));
        }
    }
}
