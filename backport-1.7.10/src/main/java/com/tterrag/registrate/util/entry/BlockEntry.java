package com.tterrag.registrate.util.entry;

import net.minecraft.block.Block;

import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.level.block.state.BlockState;
import com.tterrag.registrate.AbstractRegistrate;

public class BlockEntry<T extends Block> extends ItemProviderEntry<Block, T> {

    public BlockEntry(AbstractRegistrate<?> owner, ResourceKey<Block> key) {
        super(owner, key);
    }

    public BlockState getDefaultState() {
        return get().defaultBlockState();
    }

    public boolean has(BlockState state) {
        return is(state.getBlock());
    }
}
