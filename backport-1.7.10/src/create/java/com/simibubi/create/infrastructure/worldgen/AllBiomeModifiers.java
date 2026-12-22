package com.simibubi.create.infrastructure.worldgen;

import com.simibubi.create.Create;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.HolderGetter;
import com.akashic.modern.core.HolderSet;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.data.worldgen.BootstrapContext;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.tags.BiomeTags;
import net.minecraft.world.biome.BiomeGenBase;
import com.akashic.modern.world.level.levelgen.GenerationStep.Decoration;
import com.akashic.modern.world.level.levelgen.placement.PlacedFeature;
import com.akashic.modern.neoforge.common.world.BiomeModifier;
import com.akashic.modern.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier;
import com.akashic.modern.neoforge.registries.NeoForgeRegistries;

public class AllBiomeModifiers {
	public static final ResourceKey<BiomeModifier>
				ZINC_ORE = key("zinc_ore"),
				STRIATED_ORES_OVERWORLD = key("striated_ores_overworld"),
				STRIATED_ORES_NETHER = key("striated_ores_nether");

	private static ResourceKey<BiomeModifier> key(String name) {
		return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, Create.asResource(name));
	}

	public static void bootstrap(BootstrapContext<BiomeModifier> ctx) {
		HolderGetter<BiomeGenBase> biomeLookup = ctx.lookup(Registries.BIOME);
		HolderSet<BiomeGenBase> isOverworld = biomeLookup.getOrThrow(BiomeTags.IS_OVERWORLD);
		HolderSet<BiomeGenBase> isNether = biomeLookup.getOrThrow(BiomeTags.IS_NETHER);

		HolderGetter<PlacedFeature> featureLookup = ctx.lookup(Registries.PLACED_FEATURE);
		Holder<PlacedFeature> zincOre = featureLookup.getOrThrow(AllPlacedFeatures.ZINC_ORE);
		Holder<PlacedFeature> striatedOresOverworld = featureLookup.getOrThrow(AllPlacedFeatures.STRIATED_ORES_OVERWORLD);
		Holder<PlacedFeature> striatedOresNether = featureLookup.getOrThrow(AllPlacedFeatures.STRIATED_ORES_NETHER);

		ctx.register(ZINC_ORE, addOre(isOverworld, zincOre));
		ctx.register(STRIATED_ORES_OVERWORLD, addOre(isOverworld, striatedOresOverworld));
		ctx.register(STRIATED_ORES_NETHER, addOre(isNether, striatedOresNether));
	}

	private static AddFeaturesBiomeModifier addOre(HolderSet<BiomeGenBase> biomes, Holder<PlacedFeature> feature) {
		return new AddFeaturesBiomeModifier(biomes, HolderSet.direct(feature), Decoration.UNDERGROUND_ORES);
	}
}
