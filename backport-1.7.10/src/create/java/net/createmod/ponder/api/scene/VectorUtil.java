package net.createmod.ponder.api.scene;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.phys.Vec3;

public interface VectorUtil {
	Vec3 centerOf(int x, int y, int z);

	Vec3 centerOf(BlockPos pos);

	Vec3 topOf(int x, int y, int z);

	Vec3 topOf(BlockPos pos);

	Vec3 blockSurface(BlockPos pos, Direction face);

	Vec3 blockSurface(BlockPos pos, Direction face, float margin);

	Vec3 of(double x, double y, double z);
}
