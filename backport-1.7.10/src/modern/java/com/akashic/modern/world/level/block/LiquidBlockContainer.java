package com.akashic.modern.world.level.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;

/** Bloco que recebe um fluido sem deixar de existir. */
public interface LiquidBlockContainer {

    /** @param player quem põe o fluido, ou {@code null} se ele chegou sozinho */
    boolean canPlaceLiquid(EntityPlayer player, IBlockAccess level, BlockPos pos, BlockState state, Fluid fluid);

    boolean placeLiquid(World level, BlockPos pos, BlockState state, FluidState fluid);
}
