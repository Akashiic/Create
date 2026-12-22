package com.simibubi.create.foundation.utility;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.neoforge.event.EventHooks;
import com.akashic.modern.world.item.ItemStacks;

public abstract class AbstractBlockBreakQueue {
	protected Consumer<BlockPos> makeCallbackFor(World world, float effectChance, ItemStack toDamage,
		@Nullable EntityPlayer playerEntity, BiConsumer<BlockPos, ItemStack> drop) {
		return pos -> {
			ItemStack usedTool = toDamage.copy();
			BlockHelper.destroyBlockAs(world, pos, playerEntity, toDamage, effectChance,
				stack -> drop.accept(pos, stack));
			if (toDamage.isEmpty() && !usedTool.isEmpty())
				EventHooks.onPlayerDestroyItem(playerEntity, usedTool, InteractionHand.MAIN_HAND);
		};
	}

	public void destroyBlocks(World world, @Nullable EntityLivingBase entity, BiConsumer<BlockPos, ItemStack> drop) {
		EntityPlayer playerEntity = entity instanceof EntityPlayer ? ((EntityPlayer) entity) : null;
		ItemStack toDamage =
			playerEntity != null && !playerEntity.isCreative() ? playerEntity.getMainHandItem() : ItemStacks.EMPTY;
		destroyBlocks(world, toDamage, playerEntity, drop);
	}

	public abstract void destroyBlocks(World world, ItemStack toDamage, @Nullable EntityPlayer playerEntity,
		BiConsumer<BlockPos, ItemStack> drop);
}
