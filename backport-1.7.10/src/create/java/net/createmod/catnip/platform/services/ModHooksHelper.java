package net.createmod.catnip.platform.services;

import com.akashic.modern.core.BlockPos;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.HitResult;

public interface ModHooksHelper {

	/**
	 * Attempts to place a single Block as a EntityPlayer, and should fire according events
	 *
	 * @return True if the event got canceled or the Block was not be placed, False otherwise
	 */
	boolean playerPlaceSingleBlock(EntityPlayer player, World level, BlockPos pos, BlockState newState);

	default ItemStack getCloneItemFromBlockstate(BlockState state, HitResult target, World level, BlockPos pos, EntityPlayer player) {
		return state.getBlock().getCloneItemStack(level, pos, state);
	}

	boolean isPlayerFake(EntityPlayerMP player);

}
