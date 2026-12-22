package com.simibubi.create.foundation.networking;

import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import com.simibubi.create.foundation.utility.AdventureUtil;

import com.akashic.modern.core.BlockPos;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;


public abstract class BlockEntityConfigurationPacket<BE extends SyncedBlockEntity> implements ServerboundPacketPayload {
	protected final BlockPos pos;

	public BlockEntityConfigurationPacket(BlockPos pos) {
		this.pos = pos;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void handle(EntityPlayerMP player) {
		if (player == null || player.isSpectator() || AdventureUtil.isAdventure(player))
			return;
		World world = player.level();
		if (!world.isLoaded(this.pos))
			return;
		if (!player.canInteractWithBlock(this.pos, maxRange()))
			return;
		TileEntity blockEntity = world.getBlockEntity(this.pos);
		if (blockEntity instanceof SyncedBlockEntity) {
			applySettings(player, (BE) blockEntity);
			if (!causeUpdate())
				return;
			((SyncedBlockEntity) blockEntity).sendData();
			blockEntity.setChanged();
		}
	}

	protected int maxRange() {
		return 20;
	}

	protected boolean causeUpdate() {
		return true;
	}

	protected abstract void applySettings(EntityPlayerMP player, BE be);
}
