package com.akashic.modern.neoforge.capabilities;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/** Acha a capacidade de um bloco. */
@FunctionalInterface
public interface IBlockCapabilityProvider<T, C> {

    /**
     * @param be {@code null} se o bloco não tem entidade
     * @return {@code null} se o bloco não oferece a capacidade neste contexto
     */
    T getCapability(World level, BlockPos pos, BlockState state, TileEntity be, C context);
}
