package com.simibubi.create.content.equipment.potatoCannon;

import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.Create;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileEntityHitAction;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.foundation.codec.CreateCodecs;

import net.createmod.catnip.data.WorldAttached;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.registries.BuiltInRegistries;
import net.minecraft.world.WorldServer;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.util.ExtraCodecs;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import com.akashic.modern.world.effect.MobEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import com.akashic.modern.world.entity.animal.Fox;
import com.akashic.modern.world.entity.monster.ZombieVillager;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.food.FoodProperties.PossibleEffect;
import com.akashic.modern.world.food.Foods;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.component.SuspiciousStewEffects;
import com.akashic.modern.world.item.component.SuspiciousStewEffects.Entry;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.common.util.FakePlayer;
import com.akashic.modern.neoforge.event.EventHooks;
import com.akashic.modern.neoforge.event.entity.EntityTeleportEvent;
import com.akashic.modern.world.effect.MobEffectInstances;
import com.akashic.modern.world.item.ItemStacks;

public class AllPotatoProjectileEntityHitActions {

	static {
		register("set_on_fire", SetOnFire.CODEC);
		register("potion_effect", PotionEffect.CODEC);
		register("food_effects", FoodEffects.CODEC);
		register("chorus_teleport", ChorusTeleport.CODEC);
		register("cure_zombie_villager", CureZombieVillager.CODEC);
		register("suspicious_stew", SuspiciousStew.CODEC);
	}

	public static void init() {
	}

	private static void register(String name, MapCodec<? extends PotatoProjectileEntityHitAction> codec) {
		Registry.register(CreateBuiltInRegistries.POTATO_PROJECTILE_ENTITY_HIT_ACTION, Create.asResource(name), codec);
	}

	public record SetOnFire(int ticks) implements PotatoProjectileEntityHitAction {
		public static final MapCodec<SetOnFire> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			ExtraCodecs.POSITIVE_INT.fieldOf("ticks").forGetter(SetOnFire::ticks)
		).apply(instance, SetOnFire::new));

		public static SetOnFire seconds(int seconds) {
			return new SetOnFire(seconds * 20);
		}

		@Override
		public boolean execute(ItemStack projectile, EntityHitResult ray, Type type) {
			ray.getEntity()
				.setRemainingFireTicks(ticks);
			return false;
		}

		@Override
		public MapCodec<? extends PotatoProjectileEntityHitAction> codec() {
			return CODEC;
		}
	}

	public record PotionEffect(Holder<Potion> effect, int level, int ticks,
							   boolean recoverable) implements PotatoProjectileEntityHitAction {
		public static final MapCodec<PotionEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("effect").forGetter(PotionEffect::effect),
			ExtraCodecs.POSITIVE_INT.fieldOf("level").forGetter(PotionEffect::level),
			ExtraCodecs.POSITIVE_INT.fieldOf("ticks").forGetter(PotionEffect::ticks),
			Codec.BOOL.fieldOf("recoverable").forGetter(PotionEffect::recoverable)
		).apply(instance, PotionEffect::new));

		@Override
		public boolean execute(ItemStack projectile, EntityHitResult ray, Type type) {
			Entity entity = ray.getEntity();
			if (entity.level().isRemote)
				return true;
			if (entity instanceof EntityLivingBase livingEntity)
				applyEffect(livingEntity, MobEffectInstances.of(effect, ticks, level - 1));
			return !recoverable;
		}

		@Override
		public MapCodec<? extends PotatoProjectileEntityHitAction> codec() {
			return CODEC;
		}
	}

	public record FoodEffects(FoodProperties foodProperty,
							  boolean recoverable) implements PotatoProjectileEntityHitAction {
		public static final MapCodec<FoodEffects> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			FoodProperties.DIRECT_CODEC.fieldOf("food_property").forGetter(FoodEffects::foodProperty),
			Codec.BOOL.fieldOf("recoverable").forGetter(FoodEffects::recoverable)
		).apply(instance, FoodEffects::new));

		@Override
		public boolean execute(ItemStack projectile, EntityHitResult ray, Type type) {
			Entity entity = ray.getEntity();
			if (entity.level().isRemote)
				return true;

			if (entity instanceof EntityLivingBase livingEntity) {
				for (PossibleEffect effect : foodProperty.effects()) {
					if (livingEntity.getRandom().nextFloat() < effect.probability())
						applyEffect(livingEntity, effect.effect());
				}
			}
			return !recoverable;
		}

		@Override
		public MapCodec<? extends PotatoProjectileEntityHitAction> codec() {
			return CODEC;
		}
	}

	public record ChorusTeleport(double teleportDiameter) implements PotatoProjectileEntityHitAction {
		public static final MapCodec<ChorusTeleport> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			CreateCodecs.POSITIVE_DOUBLE.fieldOf("teleport_diameter").forGetter(ChorusTeleport::teleportDiameter)
		).apply(instance, ChorusTeleport::new));

		@Override
		public boolean execute(ItemStack projectile, EntityHitResult ray, Type type) {
			Entity entity = ray.getEntity();
			World level = entity.getCommandSenderWorld();
			if (level.isRemote)
				return true;
			if (!(entity instanceof EntityLivingBase livingEntity))
				return false;

			double entityX = livingEntity.getX();
			double entityY = livingEntity.getY();
			double entityZ = livingEntity.getZ();

			for (int teleportTry = 0; teleportTry < 16; ++teleportTry) {
				double teleportX = entityX + (livingEntity.getRandom()
					.nextDouble() - 0.5D) * teleportDiameter;
				double teleportY = Mth.clamp(entityY + (livingEntity.getRandom()
					.nextInt((int) teleportDiameter) - (int) (teleportDiameter / 2)), 0.0D, level.getHeight() - 1);
				double teleportZ = entityZ + (livingEntity.getRandom()
					.nextDouble() - 0.5D) * teleportDiameter;

				EntityTeleportEvent.ChorusFruit event =
					EventHooks.onChorusFruitTeleport(livingEntity, teleportX, teleportY, teleportZ);
				if (event.isCanceled())
					return false;
				if (livingEntity.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), true)) {
					if (livingEntity.isPassenger())
						livingEntity.stopRiding();

					SoundEvent soundevent =
						livingEntity instanceof Fox ? SoundEvents.FOX_TELEPORT : SoundEvents.CHORUS_FRUIT_TELEPORT;
					level.playSound(null, entityX, entityY, entityZ, soundevent, SoundSource.PLAYERS, 1.0F, 1.0F);
					livingEntity.playSound(soundevent, 1.0F, 1.0F);
					livingEntity.setDeltaMovement(Vec3.ZERO);
					return true;
				}
			}

			return false;
		}

		@Override
		public MapCodec<? extends PotatoProjectileEntityHitAction> codec() {
			return CODEC;
		}
	}

	public enum CureZombieVillager implements PotatoProjectileEntityHitAction {
		INSTANCE;

		private static final FoodEffects EFFECT = new FoodEffects(Foods.GOLDEN_APPLE, false);
		private static final GameProfile ZOMBIE_CONVERTER_NAME =
			new GameProfile(UUID.fromString("be12d3dc-27d3-4992-8c97-66be53fd49c5"), "Converter");
		private static final WorldAttached<FakePlayer> ZOMBIE_CONVERTERS =
			new WorldAttached<>(w -> new FakePlayer((WorldServer) w, ZOMBIE_CONVERTER_NAME));

		public static final MapCodec<CureZombieVillager> CODEC = MapCodec.unit(INSTANCE);

		@Override
		public boolean execute(ItemStack projectile, EntityHitResult ray, Type type) {
			Entity entity = ray.getEntity();
			World world = entity.level();

			if (!(entity instanceof ZombieVillager zombieVillager) || !zombieVillager.hasEffect(MobEffects.WEAKNESS))
				return EFFECT.execute(projectile, ray, type);
			if (world.isRemote)
				return false;

			FakePlayer dummy = ZOMBIE_CONVERTERS.get(world);
			dummy.setItemInHand(InteractionHand.MAIN_HAND, ItemStacks.of(Items.GOLDEN_APPLE, 1));
			zombieVillager.mobInteract(dummy, InteractionHand.MAIN_HAND);
			return true;
		}

		@Override
		public MapCodec<? extends PotatoProjectileEntityHitAction> codec() {
			return CODEC;
		}
	}

	public enum SuspiciousStew implements PotatoProjectileEntityHitAction {
		INSTANCE;

		public static final MapCodec<SuspiciousStew> CODEC = MapCodec.unit(INSTANCE);

		@Override
		public boolean execute(ItemStack projectile, EntityHitResult ray, Type type) {
			if (ray.getEntity() instanceof EntityLivingBase livingEntity) {
				SuspiciousStewEffects stew = projectile.getOrDefault(DataComponents.SUSPICIOUS_STEW_EFFECTS, SuspiciousStewEffects.EMPTY);
				for (Entry effect : stew.effects())
					livingEntity.addEffect(effect.createEffectInstance());
			}

			return false;
		}

		@Override
		public MapCodec<? extends PotatoProjectileEntityHitAction> codec() {
			return CODEC;
		}
	}

	private static void applyEffect(EntityLivingBase entity, net.minecraft.potion.PotionEffect effect) {
		if (effect.getEffect().value().isInstantenous()) {
			effect.getEffect().value()
				.applyInstantenousEffect(null, null, entity, effect.getDuration(), 1.0);
		} else {
			entity.addEffect(effect);
		}
	}
}
