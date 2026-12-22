package com.simibubi.create.content.equipment.armor;

import net.createmod.catnip.nbt.NBTHelper;
import com.akashic.modern.core.Holder;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.tags.FluidTags;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EquipmentSlot;
import net.minecraft.entity.EntityLivingBase;
import com.akashic.modern.world.entity.Pose;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.ArmorItem;
import com.akashic.modern.world.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.event.tick.EntityTickEvent;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ItemStacks;

@EventBusSubscriber
public class DivingBootsItem extends BaseArmorItem {
	public static final EquipmentSlot SLOT = EquipmentSlot.FEET;
	public static final ArmorItem.Type TYPE = ArmorItem.Type.BOOTS;

	public DivingBootsItem(Holder<com.akashic.modern.world.item.ArmorMaterial> material, ItemProperties properties, ResourceLocation textureLoc) {
		super(material, TYPE, properties, textureLoc);
	}

	public static boolean isWornBy(Entity entity) {
		return !getWornItem(entity).isEmpty();
	}

	public static ItemStack getWornItem(Entity entity) {
		if (!(entity instanceof EntityLivingBase livingEntity)) {
			return ItemStacks.EMPTY;
		}
		ItemStack stack = livingEntity.getItemBySlot(SLOT);
		if (!(stack.getItem() instanceof DivingBootsItem)) {
			return ItemStacks.EMPTY;
		}
		return stack;
	}

	@SubscribeEvent
	public static void accelerateDescentUnderwater(EntityTickEvent.Pre event) {
		if (!(event.getEntity() instanceof EntityLivingBase entity))
			return;

		if (!affects(entity))
			return;

		Vec3 motion = entity.getDeltaMovement();
		boolean isJumping = entity.port$isJumping();
		entity.setOnGround(entity.onGround() || entity.isCollidedVertically);

		if (isJumping && entity.onGround()) {
			motion = motion.add(0, .5f, 0);
			entity.setOnGround(false);
		} else {
			motion = motion.add(0, -0.05f, 0);
		}

		float multiplier = 1.3f;
		if (motion.multiply(1, 0, 1)
			.length() < 0.145f && (entity.moveForward > 0 || entity.moveStrafing != 0) && !entity.isShiftKeyDown())
			motion = motion.multiply(multiplier, 1, multiplier);
		entity.setDeltaMovement(motion);
	}

	protected static boolean affects(EntityLivingBase entity) {
		if (!isWornBy(entity)) {
			entity.getPersistentData()
				.remove("HeavyBoots");
			return false;
		}

		NBTHelper.putMarker(entity.getPersistentData(), "HeavyBoots");
		if (!entity.isInWater())
			return false;
		if (entity.getPose() == Pose.SWIMMING)
			return false;
		if (entity instanceof EntityPlayer playerEntity) {
			if (playerEntity.getAbilities().isFlying)
				return false;
		}
		return true;
	}

	public static Vec3 getMovementMultiplier(EntityLivingBase entity) {
		double yMotion = entity.getDeltaMovement().y;
		double vMultiplier = yMotion < 0 ? Math.max(0, 2.5 - Math.abs(yMotion) * 2) : 1;

		if (!entity.onGround()) {
			if (entity.port$isJumping() && entity.getPersistentData()
				.contains("LavaGrounded")) {
				boolean eyeInFluid = entity.isEyeInFluid(FluidTags.LAVA);
				vMultiplier = yMotion == 0 ? 0 : (eyeInFluid ? 1 : 0.5) / yMotion;
			} else if (yMotion > 0)
				vMultiplier = 1.3;

			entity.getPersistentData()
				.remove("LavaGrounded");
			return new Vec3(1.75, vMultiplier, 1.75);
		}

		entity.getPersistentData()
			.putBoolean("LavaGrounded", true);
		double hMultiplier = entity.isSprinting() ? 1.85 : 1.75;
		return new Vec3(hMultiplier, vMultiplier, hMultiplier);
	}

}
