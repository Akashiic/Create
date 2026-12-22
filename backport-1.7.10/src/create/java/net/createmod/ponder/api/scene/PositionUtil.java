package net.createmod.ponder.api.scene;

import com.akashic.modern.core.BlockPos;

public interface PositionUtil {
	BlockPos at(int x, int y, int z);

	BlockPos zero();
}
