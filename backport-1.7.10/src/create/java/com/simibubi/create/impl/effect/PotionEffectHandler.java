package com.simibubi.create.impl.effect;

import java.util.List;

import com.simibubi.create.api.effect.OpenPipeEffectHandler;
import com.simibubi.create.content.fluids.potion.PotionFluidHandler;

import com.akashic.modern.core.component.DataComponents;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.alchemy.PotionContents;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.AABB;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.world.effect.MobEffectInstances;
import com.akashic.modern.world.item.ItemStacks;

public class PotionEffectHandler implements OpenPipeEffectHandler {
	@Override
	public void apply(World level, AABB area, FluidStack fluid) {
		PotionContents contents = getContents(fluid);
		if (contents == PotionContents.EMPTY)
			return;

		List<EntityLivingBase> entities = level.getEntitiesOfClass(EntityLivingBase.class, area, EntityLivingBase::isAffectedByPotions);
		for (EntityLivingBase entity : entities) {
			contents.forEachEffect(effectInstance -> {
				Potion effect = effectInstance.getEffect().value();
				if (effect.isInstantenous()) {
					effect.applyInstantenousEffect(null, null, entity, effectInstance.getAmplifier(), 0.5D);
				} else {
					entity.addEffect(MobEffectInstances.of(effectInstance));
				}
			});
		}
	}

	private static PotionContents getContents(FluidStack fluid) {
		FluidStack copy = fluid.copy();
		copy.setAmount(250);
		ItemStack bottle = PotionFluidHandler.fillBottle(ItemStacks.of(Items.GLASS_BOTTLE), copy);
		return bottle.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
	}
}
