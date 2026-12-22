package com.simibubi.create.api.contraption.storage.item.chest;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.contraption.storage.item.simple.SimpleMountedStorage;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.foundation.item.ItemHelper;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.world.WorldServer;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.ChestBlock;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.ChestType;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.neoforge.items.IItemHandlerModifiable;
import com.akashic.modern.neoforge.items.wrapper.CombinedInvWrapper;
import com.akashic.modern.neoforge.items.wrapper.InvWrapper;

/**
 * Mounted storage that handles opening a combined GUI for double chests.
 */
public class ChestMountedStorage extends SimpleMountedStorage {
	public static final MapCodec<ChestMountedStorage> CODEC = SimpleMountedStorage.codec(ChestMountedStorage::new);

	protected ChestMountedStorage(MountedItemStorageType<?> type, IItemHandler handler) {
		super(type, handler);
	}

	public ChestMountedStorage(IItemHandler handler) {
		this(AllMountedStorageTypes.CHEST.get(), handler);
	}

	@Override
	public void unmount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be) {
		// the capability will include both sides of chests, but mounted storage is 1:1
		if (be instanceof IInventory container && this.getSlots() == container.getContainerSize()) {
			ItemHelper.copyContents(this, new InvWrapper(container));
		}
	}

	@Override
	protected IItemHandlerModifiable getHandlerForMenu(StructureBlockInfo info, Contraption contraption) {
		BlockState state = info.state();
		ChestType type = state.getValue(ChestBlock.TYPE);
		if (type == ChestType.SINGLE)
			return this;

		Direction facing = state.getValue(ChestBlock.FACING);
		Direction connectedDirection = ChestBlock.getConnectedDirection(state);
		BlockPos otherHalfPos = info.pos().relative(connectedDirection);

		MountedItemStorage otherHalf = this.getOtherHalf(contraption, otherHalfPos, state.getBlock(), facing, type);
		if (otherHalf == null)
			return this;

		if (type == ChestType.RIGHT) {
			return new CombinedInvWrapper(this, otherHalf);
		} else {
			return new CombinedInvWrapper(otherHalf, this);
		}
	}

	@Nullable
	protected MountedItemStorage getOtherHalf(Contraption contraption, BlockPos localPos, Block block,
											  Direction thisFacing, ChestType thisType) {
		StructureBlockInfo info = contraption.getBlocks().get(localPos);
		if (info == null)
			return null;
		BlockState state = info.state();
		if (!state.is(block))
			return null;

		Direction facing = state.getValue(ChestBlock.FACING);
		ChestType type = state.getValue(ChestBlock.TYPE);

		return facing == thisFacing && type == thisType.getOpposite()
			? contraption.getStorage().getMountedItems().storages.get(localPos)
			: null;
	}

	@Override
	protected void playOpeningSound(WorldServer level, Vec3 pos) {
		level.playSound(
			null, BlockPos.containing(pos),
			SoundEvents.CHEST_OPEN, SoundSource.BLOCKS,
			0.75f, 1f
		);
	}

	@Override
	protected void playClosingSound(WorldServer level, Vec3 pos) {
		level.playSound(
			null, BlockPos.containing(pos),
			SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS,
			0.75f, 1f
		);
	}
}
