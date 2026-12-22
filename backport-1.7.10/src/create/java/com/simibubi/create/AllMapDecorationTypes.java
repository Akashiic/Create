package com.simibubi.create;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.world.level.saveddata.maps.MapDecorationType;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforge.registries.DeferredRegister;


public class AllMapDecorationTypes {
	private static final DeferredRegister<MapDecorationType> DECORATION_TYPES = DeferredRegister.create(Registries.MAP_DECORATION_TYPE, Create.ID);

	public static final Holder<MapDecorationType> STATION_MAP_DECORATION = DECORATION_TYPES.register("station", () -> new MapDecorationType(Create.asResource("station"), true, -1, false, true));
	public static void register(IEventBus modEventBus) {
		DECORATION_TYPES.register(modEventBus);
	}
}
