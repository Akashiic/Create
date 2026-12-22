package com.simibubi.create.foundation.damageTypes;

import javax.annotation.Nullable;

import com.simibubi.create.AllDamageTypes;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;
import net.minecraft.util.DamageSource;
import com.akashic.modern.world.damagesource.DamageType;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import com.akashic.modern.world.damagesource.ModernDamageSource;

public class CreateDamageSources {
	public static DamageSource crush(World level) {
		return source(AllDamageTypes.CRUSH, level);
	}

	public static DamageSource cuckooSurprise(World level) {
		return source(AllDamageTypes.CUCKOO_SURPRISE, level);
	}

	public static DamageSource fanFire(World level) {
		return source(AllDamageTypes.FAN_FIRE, level);
	}

	public static DamageSource fanLava(World level) {
		return source(AllDamageTypes.FAN_LAVA, level);
	}

	public static DamageSource drill(World level) {
		return source(AllDamageTypes.DRILL, level);
	}

	public static DamageSource roller(World level) {
		return source(AllDamageTypes.ROLLER, level);
	}

	public static DamageSource saw(World level) {
		return source(AllDamageTypes.SAW, level);
	}

	public static DamageSource potatoCannon(World level, Entity causingEntity, Entity directEntity) {
		return source(AllDamageTypes.POTATO_CANNON, level, causingEntity, directEntity);
	}

	public static DamageSource runOver(World level, Entity entity) {
		return source(AllDamageTypes.RUN_OVER, level, entity);
	}

	private static DamageSource source(ResourceKey<DamageType> key, World level) {
		Registry<DamageType> registry = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
		return new ModernDamageSource(registry.getHolderOrThrow(key));
	}

	private static DamageSource source(ResourceKey<DamageType> key, World level, @Nullable Entity entity) {
		Registry<DamageType> registry = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
		return new ModernDamageSource(registry.getHolderOrThrow(key), entity);
	}

	private static DamageSource source(ResourceKey<DamageType> key, World level, @Nullable Entity causingEntity, @Nullable Entity directEntity) {
		Registry<DamageType> registry = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
		return new ModernDamageSource(registry.getHolderOrThrow(key), causingEntity, directEntity);
	}
}
