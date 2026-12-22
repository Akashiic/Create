package com.simibubi.create.content.logistics.packagePort;

import net.createmod.catnip.platform.CatnipServices;
import com.akashic.modern.core.BlockPos;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.item.ItemProperties;

public class PackagePortItem extends BlockItem {

	public PackagePortItem(Block pBlock, ItemProperties pProperties) {
		super(pBlock, pProperties);
	}

	@Override
	protected boolean updateCustomBlockEntityTag(BlockPos pos, World world, EntityPlayer player, ItemStack p_195943_4_,
		BlockState p_195943_5_) {
		if (!world.isRemote && player instanceof EntityPlayerMP sp)
			CatnipServices.NETWORK.sendToClient(sp, new PackagePortPlacementPacket.ClientBoundRequest(pos));
		return super.updateCustomBlockEntityTag(pos, world, player, p_195943_4_, p_195943_5_);
	}

}
