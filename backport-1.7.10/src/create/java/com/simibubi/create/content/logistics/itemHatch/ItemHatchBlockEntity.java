package com.simibubi.create.content.logistics.itemHatch;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.Clearable;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.item.ItemStacks;

public class ItemHatchBlockEntity extends SmartBlockEntity implements Clearable {
	public FilteringBehaviour filtering;

	public ItemHatchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours.add(filtering = new FilteringBehaviour(this, new HatchFilterSlot()));
	}

	@Override
	public void clearContent() {
		filtering.setFilter(ItemStacks.EMPTY);
	}
}
