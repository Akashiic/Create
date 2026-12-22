package com.simibubi.create.foundation.item;

import com.akashic.modern.world.item.BlockItem;
import net.minecraft.block.Block;
import com.akashic.modern.world.item.ItemProperties;

public class UncontainableBlockItem extends BlockItem {
	public UncontainableBlockItem(Block block, ItemProperties properties) {
		super(block, properties);
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}
}
