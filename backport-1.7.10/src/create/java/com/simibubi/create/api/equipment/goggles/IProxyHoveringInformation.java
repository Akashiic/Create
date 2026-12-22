package com.simibubi.create.api.equipment.goggles;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Implement this interface on the {@link TileEntity} that wants proxy the information
 */
public interface IProxyHoveringInformation {
	BlockPos getInformationSource(World level, BlockPos pos, BlockState state);
}
