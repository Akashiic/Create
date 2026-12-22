package com.simibubi.create.content.kinetics.fan.processing;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.ParticleOptions;
import net.minecraft.util.ResourceLocation;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.Vec3;

public interface FanProcessingType {
	boolean isValidAt(World level, BlockPos pos);

	int getPriority();

	boolean canProcess(ItemStack stack, World level);

	@Nullable
	List<ItemStack> process(ItemStack stack, World level);

	void spawnProcessingParticles(World level, Vec3 pos);

	void morphAirFlow(AirFlowParticleAccess particleAccess, Random random);

	void affectEntity(Entity entity, World level);

	@Nullable
	static FanProcessingType parse(String str) {
		return CreateBuiltInRegistries.FAN_PROCESSING_TYPE.get(new ResourceLocation(str));
	}

	@Nullable
	static FanProcessingType getAt(World level, BlockPos pos) {
		for (FanProcessingType type : FanProcessingTypeRegistry.SORTED_TYPES_VIEW) {
			if (type.isValidAt(level, pos)) {
				return type;
			}
		}
		return null;
	}

	interface AirFlowParticleAccess {
		void setColor(int color);

		void setAlpha(float alpha);

		void spawnExtraParticle(ParticleOptions options, float speedMultiplier);
	}
}
