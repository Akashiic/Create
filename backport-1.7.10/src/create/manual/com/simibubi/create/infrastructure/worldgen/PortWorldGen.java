package com.simibubi.create.infrastructure.worldgen;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.data.worldgen.BootstrapContext;
import com.akashic.modern.world.level.levelgen.FeatureGenerator;

/**
 * Não existe no original. Lá as declarações de geração viram arquivos JSON, que o jogo lê ao abrir o mundo; no 1.7.10
 * elas rodam direto na carga, com o mesmo código.
 */
public final class PortWorldGen {

	private PortWorldGen() {}

	/** Chame uma vez, no init, com todos os blocos já registrados. */
	public static void install() {
		AllConfiguredFeatures.bootstrap(BootstrapContext.into(Registries.CONFIGURED_FEATURE));
		AllPlacedFeatures.bootstrap(BootstrapContext.into(Registries.PLACED_FEATURE));
		AllBiomeModifiers.bootstrap(BootstrapContext.into(Registries.BIOME_MODIFIER));
		FeatureGenerator.install();
	}
}
