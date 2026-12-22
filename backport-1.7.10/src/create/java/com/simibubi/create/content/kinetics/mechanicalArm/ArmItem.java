package com.simibubi.create.content.kinetics.mechanicalArm;

import net.createmod.catnip.platform.CatnipServices;

import com.akashic.modern.core.BlockPos;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.BlockItem;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.item.ItemProperties;

public class ArmItem extends BlockItem {

	public ArmItem(Block p_i48527_1_, ItemProperties p_i48527_2_) {
		super(p_i48527_1_, p_i48527_2_);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		World world = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		if (ArmInteractionPoint.isInteractable(world, pos, world.getBlockState(pos)))
			return InteractionResult.SUCCESS;
		return super.useOn(ctx);
	}

	@Override
	protected boolean updateCustomBlockEntityTag(BlockPos pos, World world, EntityPlayer player, ItemStack p_195943_4_,
		BlockState p_195943_5_) {
		if (!world.isRemote && player instanceof EntityPlayerMP sp)
			CatnipServices.NETWORK.sendToClient(sp, new ArmPlacementPacket.ClientBoundRequest(pos));
		return super.updateCustomBlockEntityTag(pos, world, player, p_195943_4_, p_195943_5_);
	}

	@Override
	public boolean canAttackBlock(BlockState state, World world, BlockPos pos, EntityPlayer p_195938_4_) {
		return !ArmInteractionPoint.isInteractable(world, pos, state);
	}

}
