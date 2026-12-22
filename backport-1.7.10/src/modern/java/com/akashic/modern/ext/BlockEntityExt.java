package com.akashic.modern.ext;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntityMobSpawner;
import com.akashic.modern.neoforge.client.model.data.ModelData;

/** Métodos do jogo moderno acrescentados a {@link TileEntity}. */
public interface BlockEntityExt {

    private TileEntity be() {
        return (TileEntity) this;
    }

    /** Tipo no registro moderno, ou {@code null} para entidades que não são do port. */
    default BlockEntityType<?> getType() {
        return null;
    }

    default World getLevel() {
        return be().getWorldObj();
    }

    default boolean hasLevel() {
        return be().getWorldObj() != null;
    }

    default BlockPos getBlockPos() {
        return BlockPos.of(be());
    }

    default BlockState getBlockState() {
        return getLevel().getBlockState(getBlockPos());
    }

    default boolean isRemoved() {
        return be().isInvalid();
    }

    default void setChanged() {
        be().markDirty();
    }

    default void setLevel(World level) {
        be().setWorldObj(level);
    }

    /** Os blocos que não são do port leem o estado do mundo, então não há o que guardar. */
    default void setBlockState(BlockState state) {}

    default NBTTagCompound saveWithFullMetadata() {
        NBTTagCompound tag = new NBTTagCompound();
        be().writeToNBT(tag);
        return tag;
    }

    default NBTTagCompound saveWithId() {
        return saveWithFullMetadata();
    }

    default NBTTagCompound saveWithoutMetadata() {
        NBTTagCompound tag = saveWithFullMetadata();
        for (String key : new String[] { "id", "x", "y", "z" }) tag.removeTag(key);
        return tag;
    }

    default void loadWithComponents(NBTTagCompound tag) {
        // A leitura do 1.7.10 também traz a posição, e aqui ela não deve mudar.
        NBTTagCompound copy = (NBTTagCompound) tag.copy();
        copy.setInteger("x", be().xCoord);
        copy.setInteger("y", be().yCoord);
        copy.setInteger("z", be().zCoord);
        be().readFromNBT(copy);
    }

    default void setRemoved() {
        be().invalidate();
    }

    /** Avisa quem guardou uma capacidade desta entidade de que ela mudou. */
    default void invalidateCapabilities() {
        if (hasLevel()) getLevel().invalidateCapabilities(getBlockPos());
    }

    /** Dados livres que mods penduram na entidade. */
    default NBTTagCompound getPersistentData() {
        return new NBTTagCompound();
    }

    /** O que o cliente precisa para desenhar a entidade. As do 1.7.10 não separam isso do resto. */
    default NBTTagCompound getUpdateTag() {
        return saveWithoutMetadata();
    }

    default void handleUpdateTag(NBTTagCompound tag) {
        loadWithComponents(tag);
    }

    /** Dados que o modelo do bloco usa além do estado. */
    default ModelData getModelData() {
        return ModelData.EMPTY;
    }

    /** Pede que o bloco seja redesenhado com os dados novos. */
    default void requestModelDataUpdate() {
        if (hasLevel() && getLevel().isRemote)
            getLevel().markBlockForUpdate(be().xCoord, be().yCoord, be().zCoord);
    }

    /** Dados guardados pela entidade. As que não são do port não guardam nenhum. */
    default DataComponentMap components() {
        return DataComponentMap.EMPTY;
    }

    default DataComponentMap collectComponents() {
        return components();
    }

    default void applyComponentsFromItemStack(ItemStack stack) {}

    /** Se só operadores podem mudar o NBT, como nos blocos que executam comandos. */
    default boolean onlyOpCanSetNbt() {
        return be() instanceof TileEntityCommandBlock || be() instanceof TileEntitySign
            || be() instanceof TileEntityMobSpawner;
    }
}
