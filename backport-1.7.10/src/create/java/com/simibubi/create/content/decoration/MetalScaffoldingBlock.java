package com.simibubi.create.content.decoration;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import net.minecraft.world.WorldServer;
import java.util.Random;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.ScaffoldingBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

public class MetalScaffoldingBlock extends ScaffoldingBlock implements IWrenchable {

	public MetalScaffoldingBlock(Properties pProperties) {
		super(pProperties);
	}

	@Override
	public void tick(BlockState pState, WorldServer pLevel, BlockPos pPos, Random pRand) {}

	@Override
	public boolean canSurvive(BlockState pState, World pLevel, BlockPos pPos) {
		return true;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos,
		CollisionContext pContext) {
		if (pState.getValue(BOTTOM))
			return AllShapes.SCAFFOLD_HALF;
		return super.getCollisionShape(pState, pLevel, pPos, pContext);
	}
	
	@Override
	public boolean isScaffolding(BlockState state, World level, BlockPos pos, EntityLivingBase entity) {
		return true;
	}

	@Override
	public VoxelShape getShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos, CollisionContext pContext) {
		if (pState.getValue(BOTTOM))
			return AllShapes.SCAFFOLD_HALF;
		if (!pContext.isHoldingItem(pState.getBlock()
			.asItem()))
			return AllShapes.SCAFFOLD_FULL;
		return Shapes.block();
	}

	@Override
	public VoxelShape getInteractionShape(BlockState pState, IBlockAccess pLevel, BlockPos pPos) {
		return Shapes.block();
	}

	@Override
	public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, World pLevel,
		BlockPos pCurrentPos, BlockPos pFacingPos) {
		super.updateShape(pState, pFacing, pFacingState, pLevel, pCurrentPos, pFacingPos);
		BlockState stateBelow = pLevel.getBlockState(pCurrentPos.below());
		return pFacing == Direction.DOWN ? pState.setValue(BOTTOM,
			!stateBelow.is(this) && !stateBelow.isFaceSturdy(pLevel, pCurrentPos.below(), Direction.UP)) : pState;
	}

	@Override
	public boolean supportsExternalFaceHiding(BlockState state) {
		return true;
	}

	@Override
	public boolean hidesNeighborFace(IBlockAccess level, BlockPos pos, BlockState state, BlockState neighborState,
		Direction dir) {
		if (!(neighborState.getBlock() instanceof MetalScaffoldingBlock))
			return false;
		if (!neighborState.getValue(BOTTOM) && state.getValue(BOTTOM))
			return false;
		return dir.getAxis() != Axis.Y;
	}

}
