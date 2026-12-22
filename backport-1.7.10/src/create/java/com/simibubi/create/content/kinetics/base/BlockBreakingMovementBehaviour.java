package com.simibubi.create.content.kinetics.base;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.OrientedContraptionEntity;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.mounted.MountedContraption;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.foundation.utility.BlockHelper;

import net.createmod.catnip.nbt.NBTHelper;
import com.akashic.modern.core.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.nbt.NbtUtils;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.util.Mth;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.FallingBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

public class BlockBreakingMovementBehaviour implements MovementBehaviour {

	@Override
	public void startMoving(MovementContext context) {
		if (context.world.isRemote)
			return;
		context.data.putInt("BreakerId", -BlockBreakingKineticBlockEntity.NEXT_BREAKER_ID.incrementAndGet());
	}

	@Override
	public void visitNewPosition(MovementContext context, BlockPos pos) {
		World world = context.world;
		BlockState stateVisited = world.getBlockState(pos);

		if (!stateVisited.isRedstoneConductor(world, pos))
			damageEntities(context, pos, world);
		if (world.isRemote)
			return;

		if (!canBreak(world, pos, stateVisited))
			return;
		context.data.put("BreakingPos", NbtUtils.writeBlockPos(pos));
		context.stall = true;
	}

	public void damageEntities(MovementContext context, BlockPos pos, World world) {
		if (context.contraption.entity instanceof OrientedContraptionEntity oce && oce.nonDamageTicks > 0)
			return;
		DamageSource damageSource = getDamageSource(world);
		if (damageSource == null && !throwsEntities(world))
			return;
		Entities: for (Entity entity : world.getEntitiesOfClass(Entity.class, new AABB(pos))) {
			if (entity instanceof EntityItem)
				continue;
			if (entity instanceof AbstractContraptionEntity)
				continue;
			if (entity.isPassengerOfSameVehicle(context.contraption.entity))
				continue;
			if (entity instanceof AbstractMinecart)
				for (Entity passenger : entity.getIndirectPassengers())
					if (passenger instanceof AbstractContraptionEntity
						&& ((AbstractContraptionEntity) passenger).getContraption() == context.contraption)
						continue Entities;

			if (damageSource != null && !world.isRemote) {
				float damage = (float) Mth.clamp(6 * Math.pow(context.relativeMotion.length(), 0.4) + 1, 2, 10);
				entity.hurt(damageSource, damage);
			}
			if (throwsEntities(world) && (world.isRemote == (entity instanceof EntityPlayer)))
				throwEntity(context, entity);
		}
	}

	protected void throwEntity(MovementContext context, Entity entity) {
		Vec3 motionBoost = context.motion.add(0, context.motion.length() / 4f, 0);
		int maxBoost = 4;
		if (motionBoost.length() > maxBoost) {
			motionBoost = motionBoost.subtract(motionBoost.normalize()
				.scale(motionBoost.length() - maxBoost));
		}
		entity.setDeltaMovement(entity.getDeltaMovement()
			.add(motionBoost));
		entity.velocityChanged = true;
	}

	protected DamageSource getDamageSource(World level) {
		return null;
	}

	protected boolean throwsEntities(World level) {
		return getDamageSource(level) != null;
	}

	@Override
	public void cancelStall(MovementContext context) {
		NBTTagCompound data = context.data;
		if (context.world.isRemote)
			return;
		if (!data.contains("BreakingPos"))
			return;

		World world = context.world;
		int id = data.getInt("BreakerId");
		BlockPos breakingPos = NBTHelper.readBlockPos(data, "BreakingPos");

		data.remove("Progress");
		data.remove("TicksUntilNextProgress");
		data.remove("BreakingPos");

		MovementBehaviour.super.cancelStall(context);
		world.destroyBlockProgress(id, breakingPos, -1);
	}

	@Override
	public void stopMoving(MovementContext context) {
		cancelStall(context);
	}

	@Override
	public void tick(MovementContext context) {
		tickBreaker(context);

		NBTTagCompound data = context.data;
		if (!data.contains("WaitingTicks"))
			return;

		int waitingTicks = data.getInt("WaitingTicks");
		if (waitingTicks-- > 0) {
			data.putInt("WaitingTicks", waitingTicks);
			context.stall = true;
			return;
		}

		BlockPos pos = NBTHelper.readBlockPos(data, "LastPos");
		data.remove("WaitingTicks");
		data.remove("LastPos");
		context.stall = false;
		visitNewPosition(context, pos);
	}

	public void tickBreaker(MovementContext context) {
		NBTTagCompound data = context.data;
		if (context.world.isRemote)
			return;
		if (!data.contains("BreakingPos")) {
			context.stall = false;
			return;
		}
		if (context.relativeMotion.equals(Vec3.ZERO)) {
			context.stall = false;
			return;
		}

		int ticksUntilNextProgress = data.getInt("TicksUntilNextProgress");
		if (ticksUntilNextProgress-- > 0) {
			data.putInt("TicksUntilNextProgress", ticksUntilNextProgress);
			return;
		}

		World world = context.world;
		BlockPos breakingPos = NBTHelper.readBlockPos(data, "BreakingPos");
		int destroyProgress = data.getInt("Progress");
		int id = data.getInt("BreakerId");
		BlockState stateToBreak = world.getBlockState(breakingPos);
		float blockHardness = stateToBreak.getDestroySpeed(world, breakingPos);

		if (!canBreak(world, breakingPos, stateToBreak)) {
			if (destroyProgress != 0) {
				destroyProgress = 0;
				data.remove("Progress");
				data.remove("TicksUntilNextProgress");
				data.remove("BreakingPos");
				world.destroyBlockProgress(id, breakingPos, -1);
			}
			context.stall = false;
			return;
		}

		float breakSpeed = getBlockBreakingSpeed(context);
		destroyProgress += Mth.clamp((int) (breakSpeed / blockHardness), 1, 10 - destroyProgress);
		world.playSound(null, breakingPos, stateToBreak.getSoundType(world, breakingPos, null)
			.getHitSound(), SoundSource.NEUTRAL, .25f, 1);

		if (destroyProgress >= 10) {
			world.destroyBlockProgress(id, breakingPos, -1);

			// break falling blocks from top to bottom
			BlockPos ogPos = breakingPos;
			BlockState stateAbove = world.getBlockState(breakingPos.above());
			while (stateAbove.getBlock() instanceof FallingBlock) {
				breakingPos = breakingPos.above();
				stateAbove = world.getBlockState(breakingPos.above());
			}
			stateToBreak = world.getBlockState(breakingPos);

			context.stall = false;
			if (shouldDestroyStartBlock(stateToBreak))
				destroyBlock(context, breakingPos);
			onBlockBroken(context, ogPos, stateToBreak);
			ticksUntilNextProgress = -1;
			data.remove("Progress");
			data.remove("TicksUntilNextProgress");
			data.remove("BreakingPos");
			return;
		}

		ticksUntilNextProgress = (int) (blockHardness / breakSpeed);
		world.destroyBlockProgress(id, breakingPos, (int) destroyProgress);
		data.putInt("TicksUntilNextProgress", ticksUntilNextProgress);
		data.putInt("Progress", destroyProgress);
	}

	protected void destroyBlock(MovementContext context, BlockPos breakingPos) {
		BlockHelper.destroyBlock(context.world, breakingPos, 1f, stack -> this.collectOrDropItem(context, stack));
	}

	protected float getBlockBreakingSpeed(MovementContext context) {
		float lowerLimit = 1 / 128f;
		if (context.contraption instanceof MountedContraption)
			lowerLimit = 1f;
		if (context.contraption instanceof CarriageContraption)
			lowerLimit = 2f;
		return Mth.clamp(Math.abs(context.getAnimationSpeed()) / 500f, lowerLimit, 16f);
	}

	protected boolean shouldDestroyStartBlock(BlockState stateToBreak) {
		return true;
	}

	public boolean canBreak(World world, BlockPos breakingPos, BlockState state) {
		float blockHardness = state.getDestroySpeed(world, breakingPos);
		return BlockBreakingKineticBlockEntity.isBreakable(state, blockHardness);
	}

	protected void onBlockBroken(MovementContext context, BlockPos pos, BlockState brokenState) {
		// Check for falling blocks
		if (!(brokenState.getBlock() instanceof FallingBlock))
			return;

		NBTTagCompound data = context.data;
		data.putInt("WaitingTicks", 10);
		data.put("LastPos", NbtUtils.writeBlockPos(pos));
		context.stall = true;
	}

}
