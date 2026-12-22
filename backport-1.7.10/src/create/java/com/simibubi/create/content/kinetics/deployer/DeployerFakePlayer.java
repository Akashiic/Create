package com.simibubi.create.content.kinetics.deployer;

import java.util.Objects;
import java.util.OptionalInt;
import java.util.UUID;

import javax.annotation.Nullable;

import org.apache.commons.lang3.tuple.Pair;

import com.mojang.authlib.GameProfile;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.config.CKinetics;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.chat.Component;
import net.minecraft.world.WorldServer;
import com.akashic.modern.world.MenuProvider;
import net.minecraft.util.DamageSource;
import com.akashic.modern.world.effect.MobEffectInstance;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.world.entity.EquipmentSlot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityLiving;
import com.akashic.modern.world.entity.Pose;
import net.minecraft.entity.monster.EntityCreeper;
import com.akashic.modern.world.food.FoodProperties;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforged.bus.api.EventPriority;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.common.UsernameCache;
import com.akashic.modern.neoforge.common.util.FakePlayer;
import com.akashic.modern.neoforge.event.entity.EntityEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingChangeTargetEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingDropsEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingExperienceDropEvent;

@EventBusSubscriber
public class DeployerFakePlayer extends FakePlayer {

	public static final UUID fallbackID = UUID.fromString("9e2faded-cafe-4ec2-c314-dad129ae971d");
	Pair<BlockPos, Float> blockBreakingProgress;
	ItemStack spawnedItemEffects;
	public boolean placedTracks;
	public boolean onMinecartContraption;
	private UUID owner;

	public DeployerFakePlayer(WorldServer world, @Nullable UUID owner) {
		super(world, new DeployerGameProfile(fallbackID, "Deployer", owner));
		this.owner = owner;
	}

	@Override
	public OptionalInt openMenu(MenuProvider menuProvider) {
		return OptionalInt.empty();
	}

	@Override
	public Component getDisplayName() {
		return CreateLang.translateDirect("block.deployer.damage_source_name");
	}

	@Override
	@SideOnly(Side.CLIENT)
	public EntityDimensions getDefaultDimensions(Pose pose) {
		return super.getDefaultDimensions(pose).withEyeHeight(0);
	}

	@Override
	public Vec3 position() {
		return new Vec3(getX(), getY(), getZ());
	}

	@Override
	public float getCurrentItemAttackStrengthDelay() {
		return 1 / 64f;
	}

	@Override
	public boolean canEat(boolean ignoreHunger) {
		return false;
	}

	@Override
	public ItemStack eat(World level, ItemStack food, FoodProperties foodProperties) {
		food.shrink(1);
		return food;
	}

	@Override
	public boolean canBeAffected(MobEffectInstance pEffectInstance) {
		return false;
	}

	@Override
	public UUID getUUID() {
		return owner == null ? super.getUUID() : owner;
	}

	@SubscribeEvent
	public static void deployerHasEyesOnHisFeet(EntityEvent.Size event) {
		if (event.getEntity() instanceof DeployerFakePlayer)
			event.setNewSize(event.getNewSize().withEyeHeight(0));
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void deployerCollectsDropsFromKilledEntities(LivingDropsEvent event) {
		DamageSource source = event.getSource();
		Entity trueSource = source.getEntity();
		if (trueSource != null && trueSource instanceof DeployerFakePlayer fakePlayer) {
			event.getDrops()
				.forEach(stack -> fakePlayer.getInventory()
					.placeItemBackInInventory(stack.getItem()));
			event.setCanceled(true);
		}
	}

	@Override
	protected boolean doesEmitEquipEvent(EquipmentSlot p_217035_) {
		return false;
	}

	@Override
	public void remove(RemovalReason p_150097_) {
		if (blockBreakingProgress != null && !level().isRemote)
			level().destroyBlockProgress(getId(), blockBreakingProgress.getKey(), -1);
		super.remove(p_150097_);
	}

	@SubscribeEvent
	public static void deployerKillsDoNotSpawnXP(LivingExperienceDropEvent event) {
		if (event.getAttackingPlayer() instanceof DeployerFakePlayer)
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void entitiesDontRetaliate(LivingChangeTargetEvent event) {
		if (!(event.getOriginalAboutToBeSetTarget() instanceof DeployerFakePlayer))
			return;
		EntityLivingBase entityLiving = event.getEntity();
		if (!(entityLiving instanceof EntityLiving mob))
			return;

		CKinetics.DeployerAggroSetting setting = AllConfigs.server().kinetics.ignoreDeployerAttacks.get();

		switch (setting) {
			case ALL -> event.setCanceled(true);
			case CREEPERS -> {
				if (mob instanceof EntityCreeper)
					event.setCanceled(true);
			}
		}
	}

	// Credit to Mekanism for this approach. Helps fake players get past claims and
	// protection by other mods
	private static class DeployerGameProfile extends GameProfile {

		private UUID owner;

		public DeployerGameProfile(UUID id, String name, UUID owner) {
			super(id, name);
			this.owner = owner;
		}

		@Override
		public UUID getId() {
			return owner == null ? super.getId() : owner;
		}

		@Override
		public String getName() {
			if (owner == null)
				return super.getName();
			String lastKnownUsername = UsernameCache.getLastKnownUsername(owner);
			return lastKnownUsername == null ? super.getName() : lastKnownUsername;
		}

		@Override
		public boolean equals(final Object o) {
			if (this == o)
				return true;
			if (!(o instanceof GameProfile otherProfile))
				return false;
			return Objects.equals(getId(), otherProfile.getId()) && Objects.equals(getName(), otherProfile.getName());
		}

		@Override
		public int hashCode() {
			UUID id = getId();
			String name = getName();
			int result = id == null ? 0 : id.hashCode();
			result = 31 * result + (name == null ? 0 : name.hashCode());
			return result;
		}
	}
}
