package com.simibubi.create.content.trains.station;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;

public interface StationMapData {

	boolean toggleStation(World level, BlockPos pos, StationBlockEntity stationBlockEntity);

	void addStationMarker(StationMarker marker);

}
