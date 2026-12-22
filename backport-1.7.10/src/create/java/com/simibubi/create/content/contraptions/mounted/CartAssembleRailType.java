package com.simibubi.create.content.contraptions.mounted;

import java.util.function.Supplier;

import com.simibubi.create.AllBlocks;
import com.tterrag.registrate.util.entry.BlockEntry;

import net.createmod.catnip.lang.Lang;
import com.akashic.modern.util.StringRepresentable;
import net.minecraft.item.Item;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;

public enum CartAssembleRailType implements StringRepresentable {

	REGULAR(Blocks.RAIL),
	POWERED_RAIL(Blocks.POWERED_RAIL),
	DETECTOR_RAIL(Blocks.DETECTOR_RAIL),
	ACTIVATOR_RAIL(Blocks.ACTIVATOR_RAIL),
	CONTROLLER_RAIL(AllBlocks.CONTROLLER_RAIL)

	;

	private final Supplier<Block> railBlockSupplier;
	private final Supplier<Item> railItemSupplier;

	CartAssembleRailType(Block block) {
		this.railBlockSupplier = () -> block;
		this.railItemSupplier = block::asItem;
	}

	CartAssembleRailType(BlockEntry<?> block) {
		this.railBlockSupplier = block::get;
		this.railItemSupplier = () -> block.get().asItem();
	}

	public Block getBlock() {
		return railBlockSupplier.get();
	}

	public Item getItem() {
		return railItemSupplier.get();
	}

	public boolean matches(BlockState rail) {
		return rail.getBlock() == railBlockSupplier.get();
	}

	@Override
	public String getSerializedName() {
		return Lang.asId(name());
	}

}
