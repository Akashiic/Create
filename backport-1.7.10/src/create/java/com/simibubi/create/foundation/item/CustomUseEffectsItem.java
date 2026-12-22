package com.simibubi.create.foundation.item;

import net.createmod.catnip.data.TriState;
import java.util.Random;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public interface CustomUseEffectsItem {
	/**
	 * Called to determine if use effects should be applied for this item.
	 *
	 * @param stack  The ItemStack being used.
	 * @param entity The EntityLivingBase using the item.
	 * @return {@link TriState#DEFAULT} for default behavior, or {@link TriState#TRUE}/{@link TriState#FALSE} to override default behavior
	 */
	default TriState shouldTriggerUseEffects(ItemStack stack, EntityLivingBase entity) {
		return TriState.DEFAULT;
	}

	/**
	 * Called when use effects should be applied for this item.
	 *
	 * @param stack  The ItemStack being used.
	 * @param entity The EntityLivingBase using the item.
	 * @param count  The amount of times effects should be applied. Can safely be ignored.
	 * @param random The EntityLivingBase's Random.
	 * @return if the default behavior should be cancelled or not
	 */
	boolean triggerUseEffects(ItemStack stack, EntityLivingBase entity, int count, Random random);
}
