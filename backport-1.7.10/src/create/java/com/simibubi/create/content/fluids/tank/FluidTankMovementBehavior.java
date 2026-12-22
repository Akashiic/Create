package com.simibubi.create.content.fluids.tank;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.tileentity.TileEntity;

// The fluid level needs to be ticked to animate smoothly
public class FluidTankMovementBehavior implements MovementBehaviour {
	@Override
	public boolean mustTickWhileDisabled() {
		return true;
	}

	@Override
	public void tick(MovementContext context) {
		if (context.world.isRemote) {
			TileEntity be = context.contraption.getBlockEntityClientSide(context.localPos);
			if (be instanceof FluidTankBlockEntity tank) {
				tank.getFluidLevel().tickChaser();
			}
		}
	}
}
