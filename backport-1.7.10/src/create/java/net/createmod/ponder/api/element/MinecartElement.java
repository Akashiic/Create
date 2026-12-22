package net.createmod.ponder.api.element;

import com.akashic.modern.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.Vec3;

public interface MinecartElement extends AnimatedSceneElement {
	void setPositionOffset(Vec3 position, boolean immediate);

	void setRotation(float angle, boolean immediate);

	Vec3 getPositionOffset();

	Vec3 getRotation();

	interface MinecartConstructor {
		AbstractMinecart create(World w, double x, double y, double z);
	}
}
