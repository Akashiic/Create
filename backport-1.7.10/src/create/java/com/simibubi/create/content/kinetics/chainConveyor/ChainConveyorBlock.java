package com.simibubi.create.content.kinetics.chainConveyor;

import javax.annotation.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.IHaveBigOutline;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.ItemInteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import com.akashic.modern.world.item.ItemStacks;

public class ChainConveyorBlock extends KineticBlock implements IBE<ChainConveyorBlockEntity>, IHaveBigOutline {

	public ChainConveyorBlock(Properties properties) {
		super(properties);
	}

	@Override
	public Axis getRotationAxis(BlockState state) {
		return Axis.Y;
	}

	@Override
	public VoxelShape getInteractionShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos) {
		return AllShapes.CHAIN_CONVEYOR_INTERACTION;
	}

	@Override
	public VoxelShape getShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos, CollisionContext pContext) {
		return AllShapes.CHAIN_CONVEYOR_INTERACTION;
	}

	@Override
	public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, World level, BlockPos pos, EntityPlayer player, InteractionHand hand, BlockHitResult hitResult) {
		if (!level.isRemote && stack.is(Items.CHAIN))
			return ItemInteractionResult.SUCCESS;
		if (AllBlocks.PACKAGE_FROGPORT.isIn(stack))
			return ItemInteractionResult.SUCCESS;
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	@Override
	public BlockState playerWillDestroy(World pLevel, BlockPos pPos, BlockState pState, EntityPlayer pPlayer) {
		super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
		if (pLevel.isRemote)
			return pState;
		if (!pPlayer.isCreative())
			return pState;
		withBlockEntityDo(pLevel, pPos, be -> be.cancelDrops = true);
		return pState;
	}

	@Override
	public void playerDestroy(World level, EntityPlayer player, BlockPos pos, BlockState state, @Nullable TileEntity blockEntity, ItemStack tool) {
		super.playerDestroy(level, player, pos, state, blockEntity, tool);
	}

	@Override
	public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
		EntityPlayer player = context.getPlayer();
		if (player == null)
			return super.onSneakWrenched(state, context);

		withBlockEntityDo(context.getLevel(), context.getClickedPos(), be -> {
			be.cancelDrops = true;
			if (player.isCreative())
				return;
			for (BlockPos targetPos : be.connections) {
				int chainCost = ChainConveyorBlockEntity.getChainCost(targetPos);
				while (chainCost > 0) {
					player.getInventory()
						.placeItemBackInInventory(ItemStacks.of(Items.CHAIN, Math.min(chainCost, 64)));
					chainCost -= 64;
				}
			}
		});

		return super.onSneakWrenched(state, context);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext pContext) {
		for (int x = -1; x <= 1; x++)
			for (int z = -1; z <= 1; z++)
				if (pContext.getLevel()
					.getBlockState(pContext.getClickedPos()
						.offset(x, 0, z))
					.getBlock() == this)
					return null;

		return super.getStateForPlacement(pContext);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos,
		CollisionContext pContext) {
		return Shapes.block();
	}

	@Override
	public void onRemove(BlockState pState, World pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
		IBE.onRemove(pState, pLevel, pPos, pNewState);
	}

	@Override
	public boolean hasShaftTowards(World world, BlockPos pos, BlockState state, Direction face) {
		return face.getAxis() == getRotationAxis(state);
	}

	@Override
	public Class<ChainConveyorBlockEntity> getBlockEntityClass() {
		return ChainConveyorBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends ChainConveyorBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.CHAIN_CONVEYOR.get();
	}

}
