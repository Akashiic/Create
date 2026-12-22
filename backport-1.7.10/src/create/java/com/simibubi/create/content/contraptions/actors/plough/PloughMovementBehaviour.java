package com.simibubi.create.content.contraptions.actors.plough;

import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.content.contraptions.actors.plough.PloughBlock.PloughFakePlayer;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.kinetics.base.BlockBreakingMovementBehaviour;
import com.simibubi.create.content.trains.track.FakeTrackBlock;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.foundation.advancement.AllAdvancements;

import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.component.DataComponents;
import net.minecraft.world.WorldServer;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.component.Unbreakable;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.ClipContext;
import com.akashic.modern.world.level.ClipContext.Block;
import com.akashic.modern.world.level.ClipContext.Fluid;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.AnvilBlock;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.BubbleColumnBlock;
import com.akashic.modern.world.level.block.FarmBlock;
import com.akashic.modern.world.level.block.LiquidBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.storage.loot.LootParams;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult.Type;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.ItemUses;

public class PloughMovementBehaviour extends BlockBreakingMovementBehaviour {

	@Override
	public boolean isActive(MovementContext context) {
		return super.isActive(context)
			&& !VecHelper.isVecPointingTowards(context.relativeMotion, context.state.getValue(PloughBlock.FACING)
			.getOpposite());
	}

	@Override
	public void visitNewPosition(MovementContext context, BlockPos pos) {
		super.visitNewPosition(context, pos);
		World world = context.world;
		if (world.isRemote)
			return;
		BlockPos below = pos.below();
		if (!world.isLoaded(below))
			return;

		Vec3 vec = VecHelper.getCenterOf(pos);
		PloughFakePlayer player = getPlayer(context);

		if (player == null)
			return;

		BlockHitResult ray = world.clip(new ClipContext(vec, vec.add(0, -1, 0), Block.OUTLINE, Fluid.NONE, player));
		if (ray.getType() != Type.BLOCK)
			return;

		UseOnContext ctx = new UseOnContext(player, InteractionHand.MAIN_HAND, ray);
		ItemUses.useOn(player.getMainHandItem(), ctx);
	}

	@Override
	protected void throwEntity(MovementContext context, Entity entity) {
		super.throwEntity(context, entity);
		if (!(entity instanceof EntityFallingBlock fbe))
			return;
		if (!(fbe.getBlockState()
			.getBlock() instanceof AnvilBlock))
			return;
		if (entity.getDeltaMovement()
			.length() < 0.25f)
			return;
		entity.level().getEntitiesOfClass(EntityPlayer.class, new AABB(entity.blockPosition()).inflate(32))
			.forEach(AllAdvancements.ANVIL_PLOUGH::awardTo);
	}

	@Override
	public Vec3 getActiveAreaOffset(MovementContext context) {
		return Vec3.atLowerCornerOf(context.state.getValue(PloughBlock.FACING)
				.getNormal())
			.scale(.45);
	}

	@Override
	protected boolean throwsEntities(World level) {
		return true;
	}

	@Override
	public boolean canBreak(World world, BlockPos breakingPos, BlockState state) {
		if (state.isAir())
			return false;
		if (world.getBlockState(breakingPos.below())
			.getBlock() instanceof FarmBlock)
			return false;
		if (state.getBlock() instanceof LiquidBlock)
			return false;
		if (state.getBlock() instanceof BubbleColumnBlock)
			return false;
		if (state.getBlock() instanceof ITrackBlock)
			return true;
		if (state.getBlock() instanceof FakeTrackBlock)
			return false;
		if (AllBlockTags.PLOUGH_BLACKLIST.matches(state.getBlock()))
			return false;
		if (AllBlockTags.PLOUGH_WHITELIST.matches(state.getBlock()))
			return true;
		return state.getCollisionShape(world, breakingPos)
			.isEmpty();
	}

	@Override
	protected void onBlockBroken(MovementContext context, BlockPos pos, BlockState brokenState) {
		super.onBlockBroken(context, pos, brokenState);

		if (brokenState.getBlock() == Blocks.SNOW && context.world instanceof WorldServer world) {
			brokenState.getDrops(new LootParams.Builder(world).withParameter(LootContextParams.BLOCK_STATE, brokenState)
					.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
					.withParameter(LootContextParams.THIS_ENTITY, getPlayer(context))
					.withParameter(LootContextParams.TOOL, ItemStacks.of(Items.IRON_SHOVEL)))
				.forEach(s -> collectOrDropItem(context, s));
		}
	}

	@Override
	public void stopMoving(MovementContext context) {
		super.stopMoving(context);
		if (context.temporaryData instanceof PloughFakePlayer)
			((PloughFakePlayer) context.temporaryData).discard();
	}

	private PloughFakePlayer getPlayer(MovementContext context) {
		if (!(context.temporaryData instanceof PloughFakePlayer) && context.world != null) {
			PloughFakePlayer player = new PloughFakePlayer((WorldServer) context.world);
			ItemStack heldItem = ItemStacks.of(Items.DIAMOND_HOE);
			heldItem.set(DataComponents.UNBREAKABLE, new Unbreakable(false));
			player.setItemInHand(InteractionHand.MAIN_HAND, heldItem);
			context.temporaryData = player;
		}
		return (PloughFakePlayer) context.temporaryData;
	}

}
