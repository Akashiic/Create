package com.simibubi.create.api.contraption.storage.item.simple;

import java.util.Optional;

import com.mojang.serialization.MapCodec;

import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

import com.akashic.modern.neoforge.capabilities.Capabilities.ItemHandler;
import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.neoforge.items.IItemHandlerModifiable;

public abstract class SimpleMountedStorageType<T extends SimpleMountedStorage> extends MountedItemStorageType<SimpleMountedStorage> {
	protected SimpleMountedStorageType(MapCodec<T> codec) {
		super(codec);
	}

	@Override
	@Nullable
	public SimpleMountedStorage mount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be) {
		return Optional.ofNullable(be)
			.map(b -> getHandler(level, b))
			.map(this::createStorage)
			.orElse(null);
	}

	protected IItemHandler getHandler(World level, TileEntity be) {
		IItemHandler handler = level.getCapability(ItemHandler.BLOCK, be.getBlockPos(), null);
		// make sure the handler is modifiable so new contents can be moved over on disassembly
		return handler instanceof IItemHandlerModifiable modifiable ? modifiable : null;
	}

	protected SimpleMountedStorage createStorage(IItemHandler handler) {
		return new SimpleMountedStorage(this, handler);
	}

	public static final class Impl extends SimpleMountedStorageType<SimpleMountedStorage> {
		public Impl() {
			super(SimpleMountedStorage.CODEC);
		}
	}
}
