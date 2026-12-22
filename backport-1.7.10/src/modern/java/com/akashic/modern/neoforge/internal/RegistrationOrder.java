package com.akashic.modern.neoforge.internal;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;

/** Ordem em que os registros recebem os objetos dos mods. É a do jogo moderno, porque uns dependem dos outros. */
final class RegistrationOrder {

    private static final String[] FIRST = {
        // O NeoForge adianta estes três, de que os itens dependem ao serem criados.
        "attribute", "data_component_type", "armor_material",
        // E segue com a ordem do jogo.
        "game_event", "sound_event", "fluid", "mob_effect", "block", "entity_type", "item", "potion", "particle_type",
        "block_entity_type", "custom_stat", "chunk_status", "rule_test", "rule_block_entity_modifier", "pos_rule_test",
        "menu", "recipe_type", "recipe_serializer", "position_source_type", "command_argument_type", "stat_type",
        "villager_type", "villager_profession", "point_of_interest_type", "memory_module_type", "sensor_type",
        "schedule", "activity", "loot_pool_entry_type", "loot_function_type", "loot_condition_type",
        "loot_number_provider_type", "loot_nbt_provider_type", "loot_score_provider_type", "float_provider_type",
        "int_provider_type", "height_provider_type", "block_predicate_type", "worldgen/carver", "worldgen/feature",
        "worldgen/structure_placement", "worldgen/structure_piece", "worldgen/structure_type",
        "worldgen/placement_modifier_type", "worldgen/block_state_provider_type", "worldgen/foliage_placer_type",
        "worldgen/trunk_placer_type", "worldgen/root_placer_type", "worldgen/tree_decorator_type",
        "worldgen/feature_size_type", "worldgen/biome_source", "worldgen/chunk_generator",
        "worldgen/material_condition", "worldgen/material_rule", "worldgen/density_function_type", "block_type",
        "worldgen/structure_processor", "worldgen/structure_pool_element", "worldgen/pool_alias_binding",
        "cat_variant", "frog_variant", "instrument", "decorated_pot_pattern", "creative_mode_tab", "trigger_type",
        "number_format_type", "entity_sub_predicate_type", "item_sub_predicate_type", "map_decoration_type" };

    private RegistrationOrder() {}

    /** Primeiro os do jogo, depois os dos mods em ordem alfabética. */
    static List<ResourceLocation> names() {
        Set<ResourceLocation> all = BuiltInRegistries.REGISTRY.keySet();
        Set<ResourceLocation> ordered = new LinkedHashSet<>();
        for (String name : FIRST) ordered.add(new ResourceLocation(name));
        ordered.retainAll(all);
        ordered.addAll(all);
        return new ArrayList<>(ordered);
    }
}
