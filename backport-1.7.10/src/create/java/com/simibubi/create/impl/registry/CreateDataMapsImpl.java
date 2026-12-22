package com.simibubi.create.impl.registry;

import com.simibubi.create.api.registry.CreateDataMaps;

import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

@EventBusSubscriber
public class CreateDataMapsImpl {
	@SubscribeEvent
	public static void registerDataMaps(RegisterDataMapTypesEvent event) {
		event.register(CreateDataMaps.REGULAR_BLAZE_BURNER_FUELS);
		event.register(CreateDataMaps.SUPERHEATED_BLAZE_BURNER_FUELS);
	}
}
