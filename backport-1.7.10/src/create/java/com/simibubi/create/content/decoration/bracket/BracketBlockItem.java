package com.simibubi.create.content.decoration.bracket;

import java.util.Optional;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.BlockItem;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.block.BlockLogic;

public class BracketBlockItem extends BlockItem {

	public BracketBlockItem(Block p_i48527_1_, ItemProperties p_i48527_2_) {
		super(p_i48527_1_, p_i48527_2_);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		World world = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = world.getBlockState(pos);
		BracketBlock bracketBlock = getBracketBlock();
		EntityPlayer player = context.getPlayer();

		BracketedBlockEntityBehaviour behaviour = BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE);

		if (behaviour == null)
			return InteractionResult.FAIL;
		if (!behaviour.canHaveBracket())
			return InteractionResult.FAIL;
		if (world.isRemote)
			return InteractionResult.SUCCESS;

		Optional<BlockState> suitableBracket = bracketBlock.getSuitableBracket(state, context.getClickedFace());
		if (!suitableBracket.isPresent() && player != null)
			suitableBracket =
				bracketBlock.getSuitableBracket(state, Direction.orderedByNearest(player)[0].getOpposite());
		if (!suitableBracket.isPresent())
			return InteractionResult.SUCCESS;

		BlockState bracket = behaviour.getBracket();
		BlockState newBracket = suitableBracket.get();
		
		if (bracket == newBracket)
			return InteractionResult.SUCCESS;
		
		world.playSound(null, pos, newBracket
			.getSoundType()
			.getPlaceSound(), SoundSource.BLOCKS, 0.75f, 1);
		behaviour.applyBracket(newBracket);
		
		if (player == null || !player.isCreative()) {
			context.getItemInHand()
				.shrink(1);
			if (bracket != null) {
				ItemStack returnedStack = ItemStacks.of(bracket.getBlock());
				if (player == null)
					BlockLogic.popResource(world, pos, returnedStack);
				else
					player.getInventory().placeItemBackInInventory(returnedStack);
			}
		}
		return InteractionResult.SUCCESS;
	}

	private BracketBlock getBracketBlock() {
		return (BracketBlock) getBlock();
	}

}
