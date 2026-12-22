package com.simibubi.create.content.equipment.armor;

import java.util.UUID;

import com.simibubi.create.foundation.advancement.AllAdvancements;

import net.minecraft.world.WorldServer;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.world.entity.EquipmentSlot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityLiving;
import com.akashic.modern.world.entity.NeutralMob;
import com.akashic.modern.world.entity.Pose;
import com.akashic.modern.world.entity.ai.goal.WrappedGoal;
import com.akashic.modern.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.event.entity.EntityEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingEvent;
import com.akashic.modern.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber
public class CardboardArmorHandler {

	@SubscribeEvent
	public static void playerHitboxChangesWhenHidingAsBox(EntityEvent.Size event) {
		Entity entity = event.getEntity();
		if (!entity.isAddedToLevel())
			return;
		if (!testForStealth(entity))
			return;

		float scale;
		if(entity instanceof EntityLivingBase le) {
			scale = le.getScale();
		} else {
			scale = 1.0F;
		}

		event.setNewSize(EntityDimensions.fixed(0.6F * scale, 0.8F * scale).withEyeHeight(0.6F * scale));
		if (!entity.level()
			.isRemote && entity instanceof EntityPlayer p)
			AllAdvancements.CARDBOARD_ARMOR.awardTo(p);
	}

	@SubscribeEvent
	public static void playerChangesEquipment(LivingEquipmentChangeEvent event) {
		if (event.getEntity() instanceof EntityPlayer player && player.getPose() == Pose.CROUCHING && (
			isCardboardArmor(player.getItemBySlot(EquipmentSlot.HEAD))
				|| isCardboardArmor(player.getItemBySlot(EquipmentSlot.CHEST))
				|| isCardboardArmor(player.getItemBySlot(EquipmentSlot.LEGS))
				|| isCardboardArmor(player.getItemBySlot(EquipmentSlot.FEET))
		)) {
			//assuming player is putting on last piece or took off first piece of cardboard armor
			if (!player.level().isRemote) {
				Pose pose = player.getPose();
				player.setPose(pose == Pose.CROUCHING ? Pose.STANDING : Pose.CROUCHING);
				player.setPose(pose);
			}
		}
	}

	@SubscribeEvent
	public static void playersStealthWhenWearingCardboard(LivingEvent.LivingVisibilityEvent event) {
		EntityLivingBase entity = event.getEntity();
		if (!testForStealth(entity))
			return;
		event.modifyVisibility(0);
	}

	@SubscribeEvent
	public static void mobsMayLoseTargetWhenItIsWearingCardboard(EntityTickEvent.Pre event) {
		if (!(event.getEntity() instanceof EntityLivingBase entity))
			return;

		if (entity.ticksExisted % 16 != 0)
			return;
		if (!(entity instanceof EntityLiving mob))
			return;

		if (testForStealth(mob.getTarget())) {
			mob.setTarget(null);
			if (mob.targetSelector != null)
				for (WrappedGoal goal : mob.targetSelector.getAvailableGoals()) {
					if (goal.isRunning() && goal.getGoal() instanceof TargetGoal tg)
						tg.stop();
				}
		}

		if (entity instanceof NeutralMob nMob && entity.level() instanceof WorldServer sl) {
			UUID uuid = nMob.getPersistentAngerTarget();
			if (uuid != null && testForStealth(sl.getEntity(uuid)))
				nMob.stopBeingAngry();
		}

		if (testForStealth(mob.getLastHurtByMob())) {
			mob.setLastHurtByMob(null);
			mob.setLastHurtByPlayer(null);
		}
	}

	public static boolean testForStealth(Entity entityIn) {
		if (!(entityIn instanceof EntityLivingBase entity))
			return false;
		if (entity.getPose() != Pose.CROUCHING)
			return false;
		if (entity instanceof EntityPlayer player && player.getAbilities().isFlying)
			return false;
		if (!isCardboardArmor(entity.getItemBySlot(EquipmentSlot.HEAD)))
			return false;
		if (!isCardboardArmor(entity.getItemBySlot(EquipmentSlot.CHEST)))
			return false;
		if (!isCardboardArmor(entity.getItemBySlot(EquipmentSlot.LEGS)))
			return false;
		if (!isCardboardArmor(entity.getItemBySlot(EquipmentSlot.FEET)))
			return false;
		return true;
	}

	public static boolean isCardboardArmor(ItemStack stack) {
		return stack.getItem() instanceof CardboardArmorItem;
	}

}
