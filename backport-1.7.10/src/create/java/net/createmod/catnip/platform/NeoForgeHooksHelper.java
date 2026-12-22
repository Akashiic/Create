package net.createmod.catnip.platform;

import net.createmod.catnip.placement.IPlacementHelper;
import net.createmod.catnip.platform.services.ModHooksHelper;
import com.akashic.modern.core.BlockPos;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.common.util.BlockSnapshot;
import com.akashic.modern.neoforge.common.util.FakePlayer;
import com.akashic.modern.neoforge.event.level.BlockEvent;
import com.akashic.modern.ext.LevelExt;

public class NeoForgeHooksHelper implements ModHooksHelper {

	@Override
	public boolean playerPlaceSingleBlock(EntityPlayer player, World level, BlockPos pos, BlockState newState) {
		BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
		level.setBlockAndUpdate(pos, newState);

		BlockEvent.EntityPlaceEvent event = new BlockEvent.EntityPlaceEvent(snapshot, IPlacementHelper.ID, player);
		if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
			snapshot.restore(LevelExt.UPDATE_CLIENTS); // TODO - Checkover
			return true;
		}

		return false;
	}

	@Override
	public ItemStack getCloneItemFromBlockstate(BlockState state, HitResult target, World level, BlockPos pos, EntityPlayer player) {
		return state.getCloneItemStack(target, level, pos, player);
	}

	@Override
	public boolean isPlayerFake(EntityPlayerMP player) {
		return player instanceof FakePlayer;
	}
}
