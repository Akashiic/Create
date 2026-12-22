package com.simibubi.create.content.redstone.displayLink;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.phys.AABB;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.world.item.ItemProperties;

public class DisplayLinkBlockItem extends ClickToLinkBlockItem {

	public DisplayLinkBlockItem(Block pBlock, ItemProperties pProperties) {
		super(pBlock, pProperties);
	}

	@SideOnly(Side.CLIENT)
	public AABB getSelectionBounds(BlockPos pos) {
		World world = Minecraft.getMinecraft().theWorld;
		DisplayTarget target = DisplayTarget.get(world, pos);
		if (target != null)
			return target.getMultiblockBounds(world, pos);
		return super.getSelectionBounds(pos);
	}

	@Override
	public int getMaxDistanceFromSelection() {
		return AllConfigs.server().logistics.displayLinkRange.get();
	}

	@Override
	public String getMessageTranslationKey() {
		return "display_link";
	}

}
