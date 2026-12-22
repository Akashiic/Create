package com.simibubi.create.content.logistics.redstoneRequester;

import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.network.chat.Component;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.TooltipFlag;
import net.minecraft.block.Block;
import com.akashic.modern.world.item.ItemProperties;

public class RedstoneRequesterBlockItem extends LogisticallyLinkedBlockItem {

	public RedstoneRequesterBlockItem(Block pBlock, ItemProperties pProperties) {
		super(pBlock, pProperties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
		if (!isTuned(stack))
			return;

		if (!stack.has(AllDataComponents.AUTO_REQUEST_DATA)) {
			super.appendHoverText(stack, tooltipContext, tooltipComponents, tooltipFlag);
			return;
		}

		CreateLang.translate("logistically_linked.tooltip")
			.style(EnumChatFormatting.GOLD)
			.addTo(tooltipComponents);
		RedstoneRequesterBlock.appendRequesterTooltip(stack, tooltipComponents);
	}

}
