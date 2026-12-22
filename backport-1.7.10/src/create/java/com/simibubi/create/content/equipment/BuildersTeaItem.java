package com.simibubi.create.content.equipment;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.UseAnim;
import net.minecraft.world.World;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;

public class BuildersTeaItem extends ModernItem {
	public BuildersTeaItem(ItemProperties properties) {
		super(properties);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, World level, EntityLivingBase livingEntity) {
		ItemStack eatResult = super.finishUsingItem(stack, level, livingEntity);
		if (livingEntity instanceof EntityPlayer player && !player.getAbilities().isCreativeMode) {
			if (eatResult.isEmpty()) {
				return Items.GLASS_BOTTLE.getDefaultInstance();
			} else {
				player.getInventory().add(Items.GLASS_BOTTLE.getDefaultInstance());
			}
		}
		return eatResult;
	}

	@Override
	public int getUseDuration(ItemStack stack, EntityLivingBase entity) {
		return 42;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.DRINK;
	}
}
