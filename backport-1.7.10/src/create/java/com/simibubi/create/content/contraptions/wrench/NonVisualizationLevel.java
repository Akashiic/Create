package com.simibubi.create.content.contraptions.wrench;

import dev.engine_room.flywheel.api.visualization.VisualizationLevel;
import net.createmod.catnip.levelWrappers.WrappedLevel;
import net.minecraft.world.World;

public class NonVisualizationLevel extends WrappedLevel implements VisualizationLevel {
	public NonVisualizationLevel(World level) {
		super(level);
	}

	@Override
	public boolean supportsVisualization() {
		return false;
	}
}
