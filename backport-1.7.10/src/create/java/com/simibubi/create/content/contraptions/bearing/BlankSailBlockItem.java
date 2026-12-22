package com.simibubi.create.content.contraptions.bearing;

import java.util.Map;

import com.simibubi.create.AllBlocks;
import com.tterrag.registrate.util.entry.BlockEntry;

import com.akashic.modern.world.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.block.Block;
import com.akashic.modern.world.item.ItemProperties;

public class BlankSailBlockItem extends BlockItem {
	public BlankSailBlockItem(Block block, ItemProperties properties) {
		super(block, properties);
	}

	@Override
	public void registerBlocks(Map<Block, Item> blockToItemMap, Item item) {
		super.registerBlocks(blockToItemMap, item);
		for (BlockEntry<SailBlock> entry : AllBlocks.DYED_SAILS) {
			blockToItemMap.put(entry.get(), item);
		}
	}

	@Override
	public void removeFromBlockToItemMap(Map<Block, Item> blockToItemMap, Item item) {
		super.removeFromBlockToItemMap(blockToItemMap, item);
		for (BlockEntry<SailBlock> entry : AllBlocks.DYED_SAILS) {
			blockToItemMap.remove(entry.get());
		}
	}
}
