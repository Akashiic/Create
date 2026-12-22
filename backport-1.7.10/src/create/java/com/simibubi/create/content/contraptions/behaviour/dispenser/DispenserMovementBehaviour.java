package com.simibubi.create.content.contraptions.behaviour.dispenser;

import com.simibubi.create.api.contraption.dispenser.DefaultMountedDispenseBehavior;
import com.simibubi.create.api.contraption.dispenser.MountedDispenseBehavior;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import com.akashic.modern.core.BlockPos;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.alchemy.PotionItems;

public class DispenserMovementBehaviour extends DropperMovementBehaviour {
	@Override
	protected MountedDispenseBehavior getDispenseBehavior(MovementContext context, BlockPos pos, ItemStack stack) {
		MountedDispenseBehavior behavior = MountedDispenseBehavior.REGISTRY.get(PotionItems.kind(stack));
		return behavior != null ? behavior : DefaultMountedDispenseBehavior.INSTANCE;
	}
}
