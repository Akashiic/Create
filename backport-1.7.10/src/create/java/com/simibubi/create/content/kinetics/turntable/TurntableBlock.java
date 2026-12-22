package com.simibubi.create.content.kinetics.turntable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.block.IBE;

import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.util.Mth;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.RenderShape;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.VoxelShape;

public class TurntableBlock extends KineticBlock implements IBE<TurntableBlockEntity> {

	public TurntableBlock(Properties properties) {
		super(properties);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public VoxelShape getShape(BlockState state, IBlockAccess worldIn, BlockPos pos, CollisionContext context) {
		return AllShapes.TURNTABLE_SHAPE;
	}

	@Override
	public void entityInside(BlockState state, World worldIn, BlockPos pos, Entity e) {
		if (!e.onGround())
			return;
		if (e.getDeltaMovement().y > 0)
			return;
		if (e.getY() < pos.getY() + .5f)
			return;

		withBlockEntityDo(worldIn, pos, be -> {
			float speed = ((KineticBlockEntity) be).getSpeed() * 3 / 10;
			if (speed == 0)
				return;

			World world = e.getCommandSenderWorld();
			if (world.isRemote && (e instanceof EntityPlayer)) {
				if (worldIn.getBlockState(e.blockPosition()) != state) {
					Vec3 origin = VecHelper.getCenterOf(pos);
					Vec3 offset = e.position()
						.subtract(origin);
					offset = VecHelper.rotate(offset, Mth.clamp(speed, -16, 16) / 1f, Axis.Y);
					Vec3 movement = origin.add(offset)
						.subtract(e.position());
					e.setDeltaMovement(e.getDeltaMovement()
						.add(movement));
					e.velocityChanged = true;
				}
			}

			if ((e instanceof EntityPlayer))
				return;
			if (world.isRemote)
				return;

			if (e instanceof EntityLivingBase livingEntity) {
				float diff = e.getYHeadRot() - speed;
				livingEntity.setNoActionTime(20);
				e.setYBodyRot(diff);
				e.setYHeadRot(diff);
				e.setOnGround(false);
				e.velocityChanged = true;
			}

			e.setYRot(e.getYRot() - speed);
		});
	}

	@Override
	public boolean hasShaftTowards(World world, BlockPos pos, BlockState state, Direction face) {
		return face == Direction.DOWN;
	}

	@Override
	public Axis getRotationAxis(BlockState state) {
		return Axis.Y;
	}

	@Override
	public Class<TurntableBlockEntity> getBlockEntityClass() {
		return TurntableBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends TurntableBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.TURNTABLE.get();
	}

	@Override
	public boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
		return false;
	}

}
