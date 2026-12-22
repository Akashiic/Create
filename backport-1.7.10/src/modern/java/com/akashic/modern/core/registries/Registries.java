package com.akashic.modern.core.registries;

import net.minecraft.block.Block;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.commands.synchronization.ArgumentTypeInfo;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.particles.ParticleType;
import com.akashic.modern.neoforge.common.world.BiomeModifier;
import com.akashic.modern.network.syncher.EntityDataSerializer;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.world.damagesource.DamageType;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.inventory.MenuType;
import com.akashic.modern.world.item.ArmorMaterial;
import com.akashic.modern.world.item.CreativeModeTab;
import com.akashic.modern.world.item.alchemy.Potion;
import com.akashic.modern.world.item.armortrim.TrimMaterial;
import com.akashic.modern.world.item.armortrim.TrimPattern;
import com.akashic.modern.world.item.crafting.RecipeSerializer;
import com.akashic.modern.world.item.crafting.RecipeType;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.levelgen.feature.ConfiguredFeature;
import com.akashic.modern.world.level.levelgen.feature.Feature;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import com.akashic.modern.world.level.saveddata.maps.MapDecorationType;
import com.akashic.modern.world.level.levelgen.placement.PlacedFeature;
import com.akashic.modern.world.level.levelgen.placement.PlacementModifierType;

/** Chaves dos registros do jogo. */
public final class Registries {

    public static final ResourceKey<Registry<Block>> BLOCK = key("block");
    public static final ResourceKey<Registry<Item>> ITEM = key("item");
    public static final ResourceKey<Registry<Fluid>> FLUID = key("fluid");
    public static final ResourceKey<Registry<BlockEntityType<?>>> BLOCK_ENTITY_TYPE = key("block_entity_type");

    public static final ResourceKey<Registry<DataComponentType<?>>> DATA_COMPONENT_TYPE = key("data_component_type");

    public static final ResourceKey<Registry<World>> DIMENSION = key("dimension");
    public static final ResourceKey<Registry<SoundEvent>> SOUND_EVENT = key("sound_event");

    public static final ResourceKey<Registry<ArmorMaterial>> ARMOR_MATERIAL = key("armor_material");
    public static final ResourceKey<Registry<TrimMaterial>> TRIM_MATERIAL = key("trim_material");
    public static final ResourceKey<Registry<TrimPattern>> TRIM_PATTERN = key("trim_pattern");
    public static final ResourceKey<Registry<CreativeModeTab>> CREATIVE_MODE_TAB = key("creative_mode_tab");
    public static final ResourceKey<Registry<Enchantment>> ENCHANTMENT = key("enchantment");
    public static final ResourceKey<Registry<RecipeType<?>>> RECIPE_TYPE = key("recipe_type");
    public static final ResourceKey<Registry<RecipeSerializer<?>>> RECIPE_SERIALIZER = key("recipe_serializer");

    public static final ResourceKey<Registry<EntityType<?>>> ENTITY_TYPE = key("entity_type");
    public static final ResourceKey<Registry<EntityDataSerializer<?>>> ENTITY_DATA_SERIALIZER = key("entity_data_serializer");
    public static final ResourceKey<Registry<DamageType>> DAMAGE_TYPE = key("damage_type");
    public static final ResourceKey<Registry<ParticleType<?>>> PARTICLE_TYPE = key("particle_type");
    public static final ResourceKey<Registry<net.minecraft.potion.Potion>> MOB_EFFECT = key("mob_effect");
    public static final ResourceKey<Registry<IAttribute>> ATTRIBUTE = key("attribute");
    public static final ResourceKey<Registry<BiomeGenBase>> BIOME = key("worldgen/biome");
    public static final ResourceKey<Registry<Feature<?>>> FEATURE = key("worldgen/feature");
    public static final ResourceKey<Registry<ConfiguredFeature<?, ?>>> CONFIGURED_FEATURE = key(
        "worldgen/configured_feature");
    public static final ResourceKey<Registry<PlacedFeature>> PLACED_FEATURE = key("worldgen/placed_feature");
    public static final ResourceKey<Registry<PlacementModifierType<?>>> PLACEMENT_MODIFIER_TYPE = key(
        "worldgen/placement_modifier_type");
    /** No jogo moderno esta chave é da NeoForge; {@code NeoForgeRegistries.Keys.BIOME_MODIFIERS} aponta para cá. */
    public static final ResourceKey<Registry<BiomeModifier>> BIOME_MODIFIER = key("neoforge/biome_modifier");
    public static final ResourceKey<Registry<MenuType<?>>> MENU = key("menu");

    public static final ResourceKey<Registry<Potion>> POTION = key("potion");

    public static final ResourceKey<Registry<ArgumentTypeInfo<?, ?>>> COMMAND_ARGUMENT_TYPE = key(
        "command_argument_type");

    public static final ResourceKey<Registry<Object>> TRIGGER_TYPE = key("trigger_type");
    public static final ResourceKey<Registry<StructureProcessorType<?>>> STRUCTURE_PROCESSOR = key(
        "worldgen/structure_processor");
    public static final ResourceKey<Registry<MapDecorationType>> MAP_DECORATION_TYPE = key("map_decoration_type");

    private Registries() {}

    private static <T> ResourceKey<Registry<T>> key(String name) {
        return ResourceKey.createRegistryKey(new ResourceLocation(name));
    }
}
