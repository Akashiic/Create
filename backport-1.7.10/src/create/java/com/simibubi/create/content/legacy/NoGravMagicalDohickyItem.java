package com.simibubi.create.content.legacy;

import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.core.particles.ParticleTypes;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.util.Mth;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;

public class NoGravMagicalDohickyItem extends ModernItem {

	public NoGravMagicalDohickyItem(ItemProperties p_i48487_1_) {
		super(p_i48487_1_);
	}

	@Override
	public boolean onEntityItemUpdate(ItemStack stack, EntityItem entity) {
		World world = entity.level();
		Vec3 pos = entity.position();
		NBTTagCompound persistentData = entity.getPersistentData();

		if (world.isRemote) {
			if (world.rand.nextFloat() < getIdleParticleChance(entity)) {
				Vec3 ppos = VecHelper.offsetRandomly(pos, world.rand, .5f);
				world.addParticle(ParticleTypes.END_ROD, ppos.x, pos.y, ppos.z, 0, -.1f, 0);
			}

			if (entity.isSilent() && !persistentData.getBoolean("PlayEffects")) {
				Vec3 basemotion = new Vec3(0, 1, 0);
				world.addParticle(ParticleTypes.FLASH, pos.x, pos.y, pos.z, 0, 0, 0);
				for (int i = 0; i < 20; i++) {
					Vec3 motion = VecHelper.offsetRandomly(basemotion, world.rand, 1);
					world.addParticle(ParticleTypes.WITCH, pos.x, pos.y, pos.z, motion.x, motion.y, motion.z);
					world.addParticle(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, motion.x, motion.y, motion.z);
				}
				persistentData.putBoolean("PlayEffects", true);
			}

			return false;
		}

		entity.setNoGravity(true);

		if (!persistentData.contains("JustCreated"))
			return false;
		onCreated(entity, persistentData);
		return false;
	}

	protected float getIdleParticleChance(EntityItem entity) {
		return Mth.clamp(entity.getItem()
			.getCount() - 10, 5, 100) / 64f;
	}

	protected void onCreated(EntityItem entity, NBTTagCompound persistentData) {
		entity.lifespan = 6000;
		persistentData.remove("JustCreated");

		// just a flag to tell the client to play an effect
		entity.setSilent(true);
	}

}
