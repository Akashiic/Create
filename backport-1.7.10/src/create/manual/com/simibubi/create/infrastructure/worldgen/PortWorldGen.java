package com.simibubi.create.infrastructure.worldgen;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.data.worldgen.BootstrapContext;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import com.akashic.modern.world.level.levelgen.FeatureGenerator;
import com.simibubi.create.Create;

/**
 * Não existe no original. Lá as declarações de geração viram arquivos JSON, que o jogo lê ao abrir o mundo; no 1.7.10
 * elas rodam direto na carga, com o mesmo código.
 */
@EventBusSubscriber(modid = Create.ID, bus = EventBusSubscriber.Bus.MOD)
public final class PortWorldGen {

	private PortWorldGen() {}

	/** Roda sozinho, depois que todos os blocos foram registrados. */
	@SubscribeEvent
	public static void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(PortWorldGen::install);
	}

	private static void install() {
		AllConfiguredFeatures.bootstrap(BootstrapContext.into(Registries.CONFIGURED_FEATURE));
		AllPlacedFeatures.bootstrap(BootstrapContext.into(Registries.PLACED_FEATURE));
		AllBiomeModifiers.bootstrap(BootstrapContext.into(Registries.BIOME_MODIFIER));
		FeatureGenerator.install();
	}
}
