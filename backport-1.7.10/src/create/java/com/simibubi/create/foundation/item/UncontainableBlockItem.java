package com.simibubi.create.foundation.item;

import com.akashic.modern.world.item.BlockItem;
import net.minecraft.block.Block;

public class UncontainableBlockItem extends BlockItem {
	public UncontainableBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}
}
