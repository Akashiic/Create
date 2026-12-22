package com.simibubi.create.content.logistics.depot;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.box.PackageEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.ItemInteractionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.items.ItemStackHandler;
import com.akashic.modern.world.item.ItemStacks;

public class SharedDepotBlockMethods {

	protected static DepotBehaviour get(IBlockAccess worldIn, BlockPos pos) {
		return BlockEntityBehaviour.get(worldIn, pos, DepotBehaviour.TYPE);
	}

	public static ItemInteractionResult onUse(ItemStack stack, BlockState state, World level, BlockPos pos, EntityPlayer player,
											  InteractionHand hand, BlockHitResult ray) {
		if (ray.getDirection() != Direction.UP)
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (level.isRemote)
			return ItemInteractionResult.SUCCESS;

		DepotBehaviour behaviour = get(level, pos);
		if (behaviour == null)
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (!behaviour.canAcceptItems.get())
			return ItemInteractionResult.SUCCESS;

		boolean wasEmptyHanded = stack.isEmpty();
		boolean shouldntPlaceItem = AllBlocks.MECHANICAL_ARM.isIn(stack);

		ItemStack mainItemStack = behaviour.getHeldItemStack();
		if (!mainItemStack.isEmpty()) {
			player.getInventory()
				.placeItemBackInInventory(mainItemStack);
			behaviour.removeHeldItem();
			level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, .2f,
				1f + level.rand.nextFloat());
		}
		ItemStackHandler outputs = behaviour.processingOutputBuffer;
		for (int i = 0; i < outputs.getSlots(); i++)
			player.getInventory()
				.placeItemBackInInventory(outputs.extractItem(i, ItemStacks.ABSOLUTE_MAX_STACK_SIZE, false));

		if (!wasEmptyHanded && !shouldntPlaceItem) {
			TransportedItemStack transported = new TransportedItemStack(stack);
			transported.insertedFrom = player.getDirection();
			transported.prevBeltPosition = .25f;
			transported.beltPosition = .25f;
			behaviour.setHeldItem(transported);
			player.setItemInHand(hand, ItemStacks.EMPTY);
			AllSoundEvents.DEPOT_SLIDE.playOnServer(level, pos);
		}

		behaviour.blockEntity.notifyUpdate();
		return ItemInteractionResult.SUCCESS;
	}

	public static void onLanded(IBlockAccess worldIn, Entity entityIn) {
		ItemStack asItem = ItemHelper.fromItemEntity(entityIn);
		if (asItem.isEmpty())
			return;
		if (entityIn.level().isRemote)
			return;

		BlockPos pos = entityIn.blockPosition();
		DirectBeltInputBehaviour inputBehaviour = BlockEntityBehaviour.get(worldIn, pos, DirectBeltInputBehaviour.TYPE);
		if (inputBehaviour == null)
			return;
		Vec3 targetLocation = VecHelper.getCenterOf(pos)
			.add(0, 5 / 16f, 0);
		if (!PackageEntity.centerPackage(entityIn, targetLocation))
			return;

		ItemStack remainder = inputBehaviour.handleInsertion(asItem, Direction.DOWN, false);
		if (entityIn instanceof EntityItem)
			((EntityItem) entityIn).setItem(remainder);
		if (remainder.isEmpty())
			entityIn.discard();
	}

	public static int getComparatorInputOverride(BlockState blockState, World worldIn, BlockPos pos) {
		DepotBehaviour depotBehaviour = get(worldIn, pos);
		if (depotBehaviour == null)
			return 0;
		float f = depotBehaviour.getPresentStackSize();
		int max = depotBehaviour.maxStackSize.get();
		int limit = max == 0 ? ItemStacks.ABSOLUTE_MAX_STACK_SIZE : max;
		ItemStack held = depotBehaviour.getHeldItemStack();
		if (!held.isEmpty())
			limit = Math.min(limit, held.getMaxStackSize());
		f = f / limit;
		return Mth.clamp(Mth.floor(f * 14.0F) + (f > 0 ? 1 : 0), 0, 15);
	}

}
