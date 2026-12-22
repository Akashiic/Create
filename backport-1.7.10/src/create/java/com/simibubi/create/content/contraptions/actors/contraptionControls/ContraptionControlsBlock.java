package com.simibubi.create.content.contraptions.actors.contraptionControls;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllShapes;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsBlock;
import com.simibubi.create.foundation.block.IBE;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.HorizontalDirectionalBlock;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.VoxelShape;


public class ContraptionControlsBlock extends ControlsBlock implements IBE<ContraptionControlsBlockEntity> {


	public ContraptionControlsBlock(Properties pProperties) {
		super(pProperties);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, World level, BlockPos pos, EntityPlayer player, BlockHitResult hitResult) {
		return onBlockEntityUse(level, pos, cte -> {
			cte.pressButton();
			if (!level.isRemote) {
				cte.disabled = !cte.disabled;
				cte.notifyUpdate();
				ContraptionControlsBlockEntity.sendStatus(player, cte.filtering.getFilter(), !cte.disabled);
				AllSoundEvents.CONTROLLER_CLICK.play(cte.getLevel(), null, cte.getBlockPos(), 1,
					cte.disabled ? 0.8f : 1.5f);
			}
			return InteractionResult.SUCCESS;
		});
	}

	@Override
	public void neighborChanged(BlockState pState, World pLevel, BlockPos pPos, Block pBlock, BlockPos pFromPos,
		boolean pIsMoving) {
		withBlockEntityDo(pLevel, pPos, ContraptionControlsBlockEntity::updatePoweredState);
	}

	@Override
	public VoxelShape getShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos, CollisionContext pContext) {
		return AllShapes.CONTRAPTION_CONTROLS.get(pState.getValue(FACING));
	}
	
	@Override
	public VoxelShape getCollisionShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos,
		CollisionContext pContext) {
		return AllShapes.CONTRAPTION_CONTROLS_COLLISION.get(pState.getValue(FACING));
	}

	@Override
	public Class<ContraptionControlsBlockEntity> getBlockEntityClass() {
		return ContraptionControlsBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends ContraptionControlsBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.CONTRAPTION_CONTROLS.get();
	}

}
