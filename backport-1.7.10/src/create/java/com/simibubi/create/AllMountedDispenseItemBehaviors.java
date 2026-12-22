package com.simibubi.create;

import javax.annotation.Nullable;

import com.simibubi.create.api.contraption.dispenser.DefaultMountedDispenseBehavior;
import com.simibubi.create.api.contraption.dispenser.MountedDispenseBehavior;
import com.simibubi.create.api.contraption.dispenser.MountedProjectileDispenseBehavior;
import com.simibubi.create.api.contraption.dispenser.OptionalMountedDispenseBehavior;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.world.WorldServer;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.tags.FluidTags;
import java.util.Random;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.MobSpawnType;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityFireworkRocket;
import com.akashic.modern.world.entity.projectile.Projectile;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.Items;
import net.minecraft.item.ItemMonsterPlacer;
import com.akashic.modern.world.item.alchemy.PotionContents;
import com.akashic.modern.world.item.alchemy.Potions;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.BeehiveBlock;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.BucketPickup;
import com.akashic.modern.world.level.block.LevelEvent;
import com.akashic.modern.world.level.block.entity.BeehiveBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.item.ItemStacks;

public class AllMountedDispenseItemBehaviors {
	private static final MountedDispenseBehavior SPAWN_EGG = new DefaultMountedDispenseBehavior() {
		@Override
		protected ItemStack execute(ItemStack stack, MovementContext context, BlockPos pos, Vec3 facing) {
			if (!(stack.getItem() instanceof ItemMonsterPlacer egg))
				return super.execute(stack, context, pos, facing);

			if (context.world instanceof WorldServer serverLevel) {
				EntityType<?> type = EntityType.ofEgg(stack);
				BlockPos offset = BlockPos.containing(facing.x + .7, facing.y + .7, facing.z + .7);
				Entity entity = type.spawn(serverLevel, stack, null, pos.offset(offset), MobSpawnType.DISPENSER, facing.y < .5, false);
				if (entity != null) {
					entity.setDeltaMovement(context.motion.scale(2));
				}
			}

			stack.shrink(1);
			return stack;
		}
	};
	private static final MountedDispenseBehavior TNT = new DefaultMountedDispenseBehavior() {
		@Override
		protected ItemStack execute(ItemStack stack, MovementContext context, BlockPos pos, Vec3 facing) {
			double x = pos.getX() + facing.x * .7 + .5;
			double y = pos.getY() + facing.y * .7 + .5;
			double z = pos.getZ() + facing.z * .7 + .5;
			EntityTNTPrimed tnt = new EntityTNTPrimed(context.world, x, y, z, null);
			tnt.push(context.motion.x, context.motion.y, context.motion.z);
			context.world.addFreshEntity(tnt);
			context.world.playSound(null, tnt.getX(), tnt.getY(), tnt.getZ(), SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1, 1);
			stack.shrink(1);
			return stack;
		}
	};
	private static final MountedDispenseBehavior FIREWORK = new DefaultMountedDispenseBehavior() {
		@Override
		protected ItemStack execute(ItemStack stack, MovementContext context, BlockPos pos, Vec3 facing) {
			double x = pos.getX() + facing.x * .7 + .5;
			double y = pos.getY() + facing.y * .7 + .5;
			double z = pos.getZ() + facing.z * .7 + .5;
			EntityFireworkRocket firework = com.akashic.modern.ext.FireworkExt.shotAtAngle(context.world, stack, x, y, z);
			firework.shoot(facing.x, facing.y, facing.z, 0.5F, 1.0F);
			context.world.addFreshEntity(firework);
			stack.shrink(1);
			return stack;
		}

		@Override
		protected void playSound(World level, BlockPos pos) {
			level.levelEvent(LevelEvent.SOUND_FIREWORK_SHOOT, pos, 0);
		}
	};
	private static final MountedDispenseBehavior FIRE_CHARGE = new DefaultMountedDispenseBehavior() {
		@Override
		protected ItemStack execute(ItemStack stack, MovementContext context, BlockPos pos, Vec3 facing) {
			Random random = context.world.rand;
			double x = pos.getX() + facing.x * .7 + .5;
			double y = pos.getY() + facing.y * .7 + .5;
			double z = pos.getZ() + facing.z * .7 + .5;
			EntitySmallFireball fireball = com.akashic.modern.world.entity.projectile.Projectile.smallFireball(context.world, x, y, z,
				new Vec3(random.nextGaussian() * 0.05 + facing.x + context.motion.x,
				random.nextGaussian() * 0.05 + facing.y + context.motion.y,
				random.nextGaussian() * 0.05 + facing.z + context.motion.z).normalize()
			);
			context.world.addFreshEntity(fireball);
			stack.shrink(1);
			return stack;
		}

		@Override
		protected void playSound(World level, BlockPos pos) {
			level.levelEvent(LevelEvent.SOUND_BLAZE_FIREBALL, pos, 0);
		}
	};
	private static final MountedDispenseBehavior BUCKET = new DefaultMountedDispenseBehavior() {
		@Override
		protected ItemStack execute(ItemStack stack, MovementContext context, BlockPos pos, Vec3 facing) {
			BlockPos interactionPos = pos.relative(MountedDispenseBehavior.getClosestFacingDirection(facing));
			BlockState state = context.world.getBlockState(interactionPos);
			if (!(state.getBlock() instanceof BucketPickup bucketPickup)) {
				return super.execute(stack, context, pos, facing);
			}

			ItemStack bucket = bucketPickup.pickupBlock(null, context.world, interactionPos, state);
			MountedDispenseBehavior.placeItemInInventory(bucket, context, pos);
			stack.shrink(1);
			return stack;
		}
	};
	private static final MountedDispenseBehavior POTIONS = new MountedProjectileDispenseBehavior() {
		@Override
		protected Projectile getProjectile(World level, double x, double y, double z, ItemStack stack, Direction facing) {
			EntityPotion potion = new EntityPotion(level, x, y, z, stack);
			potion.setItem(stack); // copies item
			return potion;
		}

		@Override
		protected float getUncertainty() {
			return super.getUncertainty() * 0.5f;
		}

		@Override
		protected float getPower() {
			return super.getPower() * 1.25f;
		}
	};
	private static final MountedDispenseBehavior BOTTLE = new OptionalMountedDispenseBehavior() {
		@Override
		@Nullable
		protected ItemStack doExecute(ItemStack stack, MovementContext context, BlockPos pos, Vec3 facing) {
			BlockPos interactionPos = pos.relative(MountedDispenseBehavior.getClosestFacingDirection(facing));
			BlockState state = context.world.getBlockState(interactionPos);
			Block block = state.getBlock();

			if (block instanceof BeehiveBlock hive && state.is(BlockTags.BEEHIVES) && state.getValue(BeehiveBlock.HONEY_LEVEL) >= 5) {
				hive.releaseBeesAndResetHoneyLevel(context.world, state, interactionPos, null, BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED);
				MountedDispenseBehavior.placeItemInInventory(ItemStacks.of(Items.HONEY_BOTTLE), context, pos);
				stack.shrink(1);
				return stack;
			} else if (context.world.getFluidState(interactionPos).is(FluidTags.WATER)) {
				ItemStack waterBottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
				MountedDispenseBehavior.placeItemInInventory(waterBottle, context, pos);
				stack.shrink(1);
				return stack;
			} else {
				return null;
			}
		}
	};

	public static void registerDefaults() {
		MountedDispenseBehavior.REGISTRY.registerProvider(item -> item instanceof ItemMonsterPlacer ? SPAWN_EGG : null);

		MountedDispenseBehavior.REGISTRY.register(Items.TNT, TNT);
		MountedDispenseBehavior.REGISTRY.register(Items.FIREWORK_ROCKET, FIREWORK);
		MountedDispenseBehavior.REGISTRY.register(Items.FIRE_CHARGE, FIRE_CHARGE);
		MountedDispenseBehavior.REGISTRY.register(Items.BUCKET, BUCKET);
		MountedDispenseBehavior.REGISTRY.register(Items.GLASS_BOTTLE, BOTTLE);

		// potions can't be automatically converted since they use a weird wrapper thing
		MountedDispenseBehavior.REGISTRY.register(Items.SPLASH_POTION, POTIONS);
		MountedDispenseBehavior.REGISTRY.register(Items.LINGERING_POTION, POTIONS);
	}
}
