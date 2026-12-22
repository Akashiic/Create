package com.simibubi.create.infrastructure.worldgen;

import static com.akashic.modern.data.worldgen.placement.PlacementUtils.register;

import java.util.List;

import com.simibubi.create.Create;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.HolderGetter;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.data.worldgen.BootstrapContext;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.level.levelgen.VerticalAnchor;
import com.akashic.modern.world.level.levelgen.feature.ConfiguredFeature;
import com.akashic.modern.world.level.levelgen.placement.CountPlacement;
import com.akashic.modern.world.level.levelgen.placement.HeightRangePlacement;
import com.akashic.modern.world.level.levelgen.placement.InSquarePlacement;
import com.akashic.modern.world.level.levelgen.placement.PlacedFeature;
import com.akashic.modern.world.level.levelgen.placement.PlacementModifier;
import com.akashic.modern.world.level.levelgen.placement.RarityFilter;

public class AllPlacedFeatures {
	public static final ResourceKey<PlacedFeature>
				ZINC_ORE = key("zinc_ore"),
				STRIATED_ORES_OVERWORLD = key("striated_ores_overworld"),
				STRIATED_ORES_NETHER = key("striated_ores_nether");

	private static ResourceKey<PlacedFeature> key(String name) {
		return ResourceKey.create(Registries.PLACED_FEATURE, Create.asResource(name));
	}

	public static void bootstrap(BootstrapContext<PlacedFeature> ctx) {
		HolderGetter<ConfiguredFeature<?, ?>> featureLookup = ctx.lookup(Registries.CONFIGURED_FEATURE);
		Holder<ConfiguredFeature<?, ?>> zincOre = featureLookup.getOrThrow(AllConfiguredFeatures.ZINC_ORE);
		Holder<ConfiguredFeature<?, ?>> striatedOresOverworld = featureLookup.getOrThrow(AllConfiguredFeatures.STRIATED_ORES_OVERWORLD);
		Holder<ConfiguredFeature<?, ?>> striatedOresNether = featureLookup.getOrThrow(AllConfiguredFeatures.STRIATED_ORES_NETHER);

		register(ctx, ZINC_ORE, zincOre, placement(CountPlacement.of(8), -63, 70));
		register(ctx, STRIATED_ORES_OVERWORLD, striatedOresOverworld, placement(RarityFilter.onAverageOnceEvery(18), -30, 70));
		register(ctx, STRIATED_ORES_NETHER, striatedOresNether, placement(RarityFilter.onAverageOnceEvery(18), 40, 90));
	}

	private static List<PlacementModifier> placement(PlacementModifier frequency, int minHeight, int maxHeight) {
		return List.of(
				frequency,
				InSquarePlacement.spread(),
				HeightRangePlacement.uniform(VerticalAnchor.absolute(minHeight), VerticalAnchor.absolute(maxHeight)),
				ConfigPlacementFilter.INSTANCE
		);
	}
}
