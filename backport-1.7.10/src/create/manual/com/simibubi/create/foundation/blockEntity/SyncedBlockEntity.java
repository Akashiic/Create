// Escrito à mão: no 1.7.10 a camada já manda e recebe o pacote da entidade; aqui sobra só dizer o que vai nele.
package com.simibubi.create.foundation.blockEntity;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderGetter;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public abstract class SyncedBlockEntity extends ModernBlockEntity {

    public SyncedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeClient(new NBTTagCompound());
    }

    @Override
    public void handleUpdateTag(NBTTagCompound tag) {
        readClient(tag);
    }

    @Override
    protected boolean sendsUpdates() {
        return true;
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
        if (level != null && !level.isRemote) level.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    public void notifyUpdate() {
        setChanged();
        sendData();
    }

    public HolderGetter<Block> blockHolderGetter() {
        return BuiltInRegistries.BLOCK.asLookup();
    }
}
