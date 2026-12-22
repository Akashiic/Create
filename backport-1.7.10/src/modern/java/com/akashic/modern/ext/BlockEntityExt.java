package com.akashic.modern.ext;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;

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
}
