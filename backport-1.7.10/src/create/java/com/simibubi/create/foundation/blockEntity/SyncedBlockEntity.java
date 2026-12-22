package com.simibubi.create.foundation.blockEntity;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderGetter;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.Connection;
import com.akashic.modern.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.WorldServer;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;
public abstract class SyncedBlockEntity extends ModernBlockEntity {
	public SyncedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public NBTTagCompound getUpdateTag() {
		return writeClient(new NBTTagCompound());
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public void handleUpdateTag(NBTTagCompound tag) {
		readClient(tag);
	}

	@Override
	public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
		NBTTagCompound tag = pkt.getTag();
		readClient(tag == null ? new NBTTagCompound() : tag);
	}

	// Special handling for client update packets
	public void readClient(NBTTagCompound tag) {
		loadAdditional(tag);
	}

	// Special handling for client update packets
	public NBTTagCompound writeClient(NBTTagCompound tag) {
		saveAdditional(tag);
		return tag;
	}

	public void sendData() {
		if (level instanceof WorldServer serverLevel)
			serverLevel.getChunkSource().blockChanged(getBlockPos());
	}

	public void notifyUpdate() {
		setChanged();
		sendData();
	}

	public HolderGetter<Block> blockHolderGetter() {
		return level != null ? level.holderLookup(Registries.BLOCK) : BuiltInRegistries.BLOCK.asLookup();
	}
}
