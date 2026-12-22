package com.simibubi.create.api.contraption.dispenser;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.LevelEvent;
import net.minecraft.tileentity.TileEntityHopper;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.level.block.entity.Hoppers;

/**
 * A parallel to {@link DefaultDispenseItemBehavior}, providing a common, default, extendable dispense implementation.
 */
public class DefaultMountedDispenseBehavior implements MountedDispenseBehavior {
	/**
	 * A reusable instance of the default behavior.
	 */
	public static final MountedDispenseBehavior INSTANCE = new DefaultMountedDispenseBehavior();

	@Override
	public ItemStack dispense(ItemStack stack, MovementContext context, BlockPos pos) {
		Vec3 normal = MountedDispenseBehavior.getDispenserNormal(context);

		Direction closestToFacing = MountedDispenseBehavior.getClosestFacingDirection(normal);
		IInventory inventory = Hoppers.getContainerAt(context.world, pos.relative(closestToFacing));
		if (inventory == null) {
			ItemStack remainder = this.execute(stack, context, pos, normal);
			this.playSound(context.world, pos);
			this.playAnimation(context.world, pos, closestToFacing);
			return remainder;
		} else {
			ItemStack toInsert = stack.copyWithCount(1);
			ItemStack remainder = Hoppers.addItem(null, inventory, toInsert, closestToFacing.getOpposite());
			if (remainder.isEmpty()) {
				stack.shrink(1);
			}
		}
		return stack;
	}

	/**
	 * Dispense the given item. Sounds and particles are already handled.
	 * @return the remaining items after dispensing one
	 */
	protected ItemStack execute(ItemStack stack, MovementContext context, BlockPos pos, Vec3 facing) {
		ItemStack toDispense = stack.split(1);
		spawnItem(context.world, toDispense, 6, facing, pos, context);
		return stack;
	}

	protected void playSound(World level, BlockPos pos) {
		level.levelEvent(LevelEvent.SOUND_DISPENSER_DISPENSE, pos, 0);
	}

	protected void playAnimation(World level, BlockPos pos, Vec3 facing) {
		this.playAnimation(level, pos, MountedDispenseBehavior.getClosestFacingDirection(facing));
	}

	protected void playAnimation(World level, BlockPos pos, Direction direction) {
		level.levelEvent(LevelEvent.PARTICLES_SHOOT_SMOKE, pos, direction.get3DDataValue());
	}

	public static void spawnItem(World level, ItemStack stack, int speed, Vec3 facing, BlockPos pos, MovementContext context) {
		double x = pos.getX() + facing.x + .5;
		double y = pos.getY() + facing.y + .5;
		double z = pos.getZ() + facing.z + .5;
		if (MountedDispenseBehavior.getClosestFacingDirection(facing).getAxis() == Direction.Axis.Y) {
			y = y - 0.125;
		} else {
			y = y - 0.15625;
		}

		EntityItem entity = new EntityItem(level, x, y, z, stack);
		double d3 = level.rand.nextDouble() * 0.1 + 0.2;
		entity.setDeltaMovement(
			level.rand.nextGaussian() * 0.0075 * speed + facing.x() * d3 + context.motion.x,
			level.rand.nextGaussian() * 0.0075 * speed + facing.y() * d3 + context.motion.y,
			level.rand.nextGaussian() * 0.0075 * speed + facing.z() * d3 + context.motion.z
		);
		level.addFreshEntity(entity);
	}
}
