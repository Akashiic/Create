package com.simibubi.create.content.equipment.toolbox;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.contraption.storage.item.WrapperMountedItemStorage;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.foundation.item.ItemHelper;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

public class ToolboxMountedStorage extends WrapperMountedItemStorage<ToolboxInventory> {
	public static final MapCodec<ToolboxMountedStorage> CODEC = ToolboxInventory.CODEC.xmap(
		ToolboxMountedStorage::new, storage -> storage.wrapped
	).fieldOf("value");

	protected ToolboxMountedStorage(MountedItemStorageType<?> type, ToolboxInventory wrapped) {
		super(type, wrapped);
	}

	protected ToolboxMountedStorage(ToolboxInventory wrapped) {
		this(AllMountedStorageTypes.TOOLBOX.get(), wrapped);
	}

	@Override
	public void unmount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be) {
		if (be instanceof ToolboxBlockEntity toolbox) {
			ItemHelper.copyContents(this, toolbox.inventory);
		}
	}

	@Override
	public boolean handleInteraction(EntityPlayerMP player, Contraption contraption, StructureBlockInfo info) {
		// The default impl will fail anyway, might as well cancel trying
		return false;
	}

	public static ToolboxMountedStorage fromToolbox(ToolboxBlockEntity toolbox) {
		// the inventory will send updates to the block entity, make an isolated copy to avoid that
		ToolboxInventory copy = new ToolboxInventory(null);
		ItemHelper.copyContents(toolbox.inventory, copy);

		copy.filters.clear();
		for (ItemStack stack : toolbox.inventory.filters)
			copy.filters.add(stack.copy());

		return new ToolboxMountedStorage(copy);
	}

	public static ToolboxMountedStorage fromLegacy(NBTTagCompound nbt) {
		ToolboxInventory inv = new ToolboxInventory(null);
		inv.deserializeNBT(nbt);
		return new ToolboxMountedStorage(inv);
	}
}
