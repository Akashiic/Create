package com.simibubi.create.impl.effect;

import java.util.List;

import com.simibubi.create.api.effect.OpenPipeEffectHandler;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.AABB;

import net.neoforged.neoforge.fluids.FluidStack;

public class TeaEffectHandler implements OpenPipeEffectHandler {
	@Override
	public void apply(World level, AABB area, FluidStack fluid) {
		if (level.getGameTime() % 5 != 0)
			return;

		List<EntityLivingBase> entities = level.getEntitiesOfClass(EntityLivingBase.class, area, EntityLivingBase::isAffectedByPotions);
		for (EntityLivingBase entity : entities) {
			entity.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 21, 0, false, false, false));
		}
	}
}
