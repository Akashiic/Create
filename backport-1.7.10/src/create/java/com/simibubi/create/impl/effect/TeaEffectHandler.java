package com.simibubi.create.impl.effect;

import java.util.List;

import com.simibubi.create.api.effect.OpenPipeEffectHandler;

import net.minecraft.potion.PotionEffect;
import com.akashic.modern.world.effect.MobEffects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.AABB;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.world.effect.MobEffectInstances;

public class TeaEffectHandler implements OpenPipeEffectHandler {
	@Override
	public void apply(World level, AABB area, FluidStack fluid) {
		if (level.getGameTime() % 5 != 0)
			return;

		List<EntityLivingBase> entities = level.getEntitiesOfClass(EntityLivingBase.class, area, EntityLivingBase::isAffectedByPotions);
		for (EntityLivingBase entity : entities) {
			entity.addEffect(MobEffectInstances.of(MobEffects.DIG_SPEED, 21, 0, false, false, false));
		}
	}
}
