package com.simibubi.create.content.legacy;

import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.util.Mth;
import net.minecraft.entity.item.EntityItem;
import com.akashic.modern.world.item.ItemProperties;

public class ShadowSteelItem extends NoGravMagicalDohickyItem {

	public ShadowSteelItem(ItemProperties properties) {
		super(properties);
	}

	@Override
	protected void onCreated(EntityItem entity, NBTTagCompound persistentData) {
		super.onCreated(entity, persistentData);
		float yMotion = (entity.fallDistance + 3) / 50f;
		entity.setDeltaMovement(0, yMotion, 0);
	}
	
	@Override
	protected float getIdleParticleChance(EntityItem entity) {
		return (float) (Mth.clamp(entity.getItem()
			.getCount() - 10, Mth.clamp(entity.getDeltaMovement().y * 20, 5, 20), 100) / 64f);
	}

}
