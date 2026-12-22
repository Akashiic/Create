package com.tterrag.registrate.util.entry;

import java.util.Optional;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.tterrag.registrate.AbstractRegistrate;

public class BlockEntityEntry<T extends TileEntity> extends RegistryEntry<BlockEntityType<?>, BlockEntityType<T>> {

    public BlockEntityEntry(AbstractRegistrate<?> owner, ResourceKey<BlockEntityType<?>> key) {
        super(owner, key);
    }

    public T create(BlockPos pos, BlockState state) {
        return get().create(pos, state);
    }

    public boolean is(TileEntity be) {
        return be != null && be.getType() == get();
    }

    public Optional<T> get(IBlockAccess level, BlockPos pos) {
        return Optional.ofNullable(getNullable(level, pos));
    }

    public T getNullable(IBlockAccess level, BlockPos pos) {
        return get().getBlockEntity(level, pos);
    }
}
