package com.simibubi.create.content.logistics.tableCloth;

import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterBlock;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.item.BlockItem;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.TooltipFlag;
import net.minecraft.block.Block;
import com.akashic.modern.world.item.ItemProperties;

public class TableClothBlockItem extends BlockItem {

	public TableClothBlockItem(Block pBlock, ItemProperties pProperties) {
		super(pBlock, pProperties);
	}

	@Override
	public boolean isFoil(ItemStack pStack) {
		return pStack.has(AllDataComponents.AUTO_REQUEST_DATA);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
		super.appendHoverText(stack, tooltipContext, tooltipComponents, tooltipFlag);
		if (!isFoil(stack))
			return;

		CreateLang.translate("table_cloth.shop_configured")
			.style(EnumChatFormatting.GOLD)
			.addTo(tooltipComponents);

		RedstoneRequesterBlock.appendRequesterTooltip(stack, tooltipComponents);
	}

}
