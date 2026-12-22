package com.simibubi.create.content.equipment.symmetryWand;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlock;
import com.simibubi.create.content.equipment.symmetryWand.mirror.CrossPlaneMirror;
import com.simibubi.create.content.equipment.symmetryWand.mirror.EmptyMirror;
import com.simibubi.create.content.equipment.symmetryWand.mirror.PlaneMirror;
import com.simibubi.create.content.equipment.symmetryWand.mirror.SymmetryMirror;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.platform.CatnipServices;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.LevelEvent;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.CollisionContext;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;
import com.akashic.modern.neoforge.common.util.BlockSnapshot;
import com.akashic.modern.neoforge.event.EventHooks;
import com.akashic.modern.ext.InventoryExt;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;
import com.akashic.modern.world.level.block.BlockLogic;

public class SymmetryWandItem extends ModernItem {

	public SymmetryWandItem(ItemProperties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		EntityPlayer player = context.getPlayer();
		BlockPos pos = context.getClickedPos();
		if (player == null)
			return InteractionResult.PASS;
		player.getCooldowns()
			.addCooldown(this, 5);
		ItemStack wand = player.getItemInHand(context.getHand());
		checkComponents(wand);

		// Shift -> open GUI
		if (player.isShiftKeyDown()) {
			if (player.level().isRemote) {
				CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> {
					openWandGUI(wand, context.getHand());
				});
				player.getCooldowns()
					.addCooldown(this, 5);
			}
			return InteractionResult.SUCCESS;
		}

		if (context.getLevel().isRemote || context.getHand() != InteractionHand.MAIN_HAND)
			return InteractionResult.SUCCESS;

		pos = pos.relative(context.getClickedFace());
		SymmetryMirror previousElement = wand.get(AllDataComponents.SYMMETRY_WAND);

		// No Shift -> Make / Move Mirror
		wand.set(AllDataComponents.SYMMETRY_WAND_ENABLE, true);
		Vec3 pos3d = new Vec3(pos.getX(), pos.getY(), pos.getZ());
		SymmetryMirror newElement = new PlaneMirror(pos3d);

		if (previousElement instanceof EmptyMirror) {
			newElement.setOrientation(
				(player.getDirection() == Direction.NORTH || player.getDirection() == Direction.SOUTH)
					? PlaneMirror.Align.XY.ordinal()
					: PlaneMirror.Align.YZ.ordinal());
			newElement.enable = true;
			wand.set(AllDataComponents.SYMMETRY_WAND_ENABLE, true);
		} else {
			previousElement.setPosition(pos3d);

			if (previousElement instanceof PlaneMirror) {
				previousElement.setOrientation(
					(player.getDirection() == Direction.NORTH || player.getDirection() == Direction.SOUTH)
						? PlaneMirror.Align.XY.ordinal()
						: PlaneMirror.Align.YZ.ordinal());
			}

			if (previousElement instanceof CrossPlaneMirror) {
				float rotation = player.getYHeadRot();
				float abs = Math.abs(rotation % 90);
				boolean diagonal = abs > 22 && abs < 45 + 22;
				previousElement
					.setOrientation(diagonal ? CrossPlaneMirror.Align.D.ordinal() : CrossPlaneMirror.Align.Y.ordinal());
			}

			newElement = previousElement;
		}

		wand.set(AllDataComponents.SYMMETRY_WAND, newElement);

		player.setItemInHand(context.getHand(), wand);
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(World worldIn, EntityPlayer playerIn, InteractionHand handIn) {
		ItemStack wand = playerIn.getItemInHand(handIn);
		checkComponents(wand);

		// Shift -> Open GUI
		if (playerIn.isShiftKeyDown()) {
			if (worldIn.isRemote) {
				CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> {
					openWandGUI(playerIn.getItemInHand(handIn), handIn);
				});
				playerIn.getCooldowns()
					.addCooldown(this, 5);
			}
			return new InteractionResultHolder<>(InteractionResult.SUCCESS, wand);
		}

		// No Shift -> Clear Mirror
		wand.set(AllDataComponents.SYMMETRY_WAND_ENABLE, false);
		return new InteractionResultHolder<>(InteractionResult.SUCCESS, wand);
	}

	@SideOnly(Side.CLIENT)
	private void openWandGUI(ItemStack wand, InteractionHand hand) {
		ScreenOpener.open(new SymmetryWandScreen(wand, hand));
	}

	private static void checkComponents(ItemStack wand) {
		if (!wand.has(AllDataComponents.SYMMETRY_WAND)) {
			wand.set(AllDataComponents.SYMMETRY_WAND, new EmptyMirror(new Vec3(0, 0, 0)));
			wand.set(AllDataComponents.SYMMETRY_WAND_ENABLE, false);
		}
	}

	public static boolean isEnabled(ItemStack stack) {
		checkComponents(stack);
		return stack.getOrDefault(AllDataComponents.SYMMETRY_WAND_ENABLE, false) &&
				!stack.getOrDefault(AllDataComponents.SYMMETRY_WAND_SIMULATE, false);
	}

	public static SymmetryMirror getMirror(ItemStack stack) {
		checkComponents(stack);
		return stack.get(AllDataComponents.SYMMETRY_WAND);
	}

	public static void configureSettings(ItemStack stack, SymmetryMirror mirror) {
		checkComponents(stack);
		stack.set(AllDataComponents.SYMMETRY_WAND, mirror);
	}

	public static void apply(World world, ItemStack wand, EntityPlayer player, BlockPos pos, BlockState block) {
		checkComponents(wand);
		if (!isEnabled(wand))
			return;
		if (!(com.akashic.modern.world.item.BlockItems.get(block.getBlock()) != null))
			return;

		Map<BlockPos, BlockState> blockSet = new HashMap<>();
		blockSet.put(pos, block);
		SymmetryMirror symmetry = wand.get(AllDataComponents.SYMMETRY_WAND);

		Vec3 mirrorPos = symmetry.getPosition();
		if (mirrorPos.distanceTo(Vec3.atLowerCornerOf(pos)) > AllConfigs.server().equipment.maxSymmetryWandRange.get())
			return;
		if (!player.isCreative() && isHoldingBlock(player, block)
			&& BlockHelper.findAndRemoveInInventory(block, player, 1) == 0)
			return;

		symmetry.process(blockSet);
		BlockPos to = BlockPos.containing(mirrorPos);
		List<BlockPos> targets = new ArrayList<>();
		targets.add(pos);

		for (BlockPos position : blockSet.keySet()) {
			if (position.equals(pos))
				continue;

			if (world.isUnobstructed(block, position, CollisionContext.of(player))) {
				BlockState blockState = blockSet.get(position);
				for (Direction face : Iterate.directions)
					blockState = blockState.updateShape(face, world.getBlockState(position.relative(face)), world,
						position, position.relative(face));

				if (player.isCreative()) {
					world.setBlockAndUpdate(position, blockState);
					targets.add(position);
					continue;
				}

				BlockState toReplace = world.getBlockState(position);
				if (!toReplace.canBeReplaced())
					continue;
				if (toReplace.getDestroySpeed(world, position) == -1)
					continue;

				if (AllBlocks.CART_ASSEMBLER.has(blockState)) {
					BlockState railBlock = CartAssemblerBlock.getRailBlock(blockState);
					if (BlockHelper.findAndRemoveInInventory(railBlock, player, 1) == 0)
						continue;
					if (BlockHelper.findAndRemoveInInventory(blockState, player, 1) == 0)
						blockState = railBlock;
				} else {
					if (BlockHelper.findAndRemoveInInventory(blockState, player, 1) == 0)
						continue;
				}

				BlockSnapshot blocksnapshot = BlockSnapshot.create(world.dimension(), world, position);
				FluidState ifluidstate = world.getFluidState(position);
				world.setBlock(position, ifluidstate.createLegacyBlock(), LevelExt.UPDATE_KNOWN_SHAPE);
				world.setBlockAndUpdate(position, blockState);

				wand.set(AllDataComponents.SYMMETRY_WAND_SIMULATE, true);
				boolean placeInterrupted = EventHooks.onBlockPlace(player, blocksnapshot, Direction.UP);
				wand.set(AllDataComponents.SYMMETRY_WAND_SIMULATE, false);

				if (placeInterrupted) {
					blocksnapshot.restore(LevelExt.UPDATE_CLIENTS);
					continue;
				}
				targets.add(position);
			}
		}

		CatnipServices.NETWORK.sendToClientsTrackingAndSelf(player, new SymmetryEffectPacket(to, targets));
	}

	private static boolean isHoldingBlock(EntityPlayer player, BlockState block) {
		ItemStack itemBlock = BlockHelper.getRequiredItem(block);
		return player.isHolding(itemBlock.getItem());
	}

	public static void remove(World world, ItemStack wand, EntityPlayer player, BlockPos pos) {
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockState ogBlock = world.getBlockState(pos);
		checkComponents(wand);
		if (!isEnabled(wand))
			return;

		Map<BlockPos, BlockState> blockSet = new HashMap<>();
		blockSet.put(pos, air);
		SymmetryMirror symmetry = wand.get(AllDataComponents.SYMMETRY_WAND);

		Vec3 mirrorPos = symmetry.getPosition();
		if (mirrorPos.distanceTo(Vec3.atLowerCornerOf(pos)) > AllConfigs.server().equipment.maxSymmetryWandRange.get())
			return;

		symmetry.process(blockSet);

		BlockPos to = BlockPos.containing(mirrorPos);
		List<BlockPos> targets = new ArrayList<>();

		targets.add(pos);
		for (BlockPos position : blockSet.keySet()) {
			if (!player.isCreative() && ogBlock.getBlock() != world.getBlockState(position)
				.getBlock())
				continue;
			if (position.equals(pos))
				continue;

			BlockState blockstate = world.getBlockState(position);
			if (!blockstate.isAir()) {
				targets.add(position);
				world.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, position, BlockLogic.getId(blockstate));
				world.setBlock(position, air, LevelExt.UPDATE_ALL);

				if (!player.isCreative()) {
					if (!player.getMainHandItem()
						.isEmpty())
						player.getMainHandItem()
							.mineBlock(world, blockstate, position, player);
					TileEntity blockEntity = blockstate.hasBlockEntity() ? world.getBlockEntity(position) : null;
					BlockLogic.dropResources(blockstate, world, pos, blockEntity, player, player.getMainHandItem()); // Add fortune, silk touch and other loot modifiers
				}
			}
		}

		CatnipServices.NETWORK.sendToClientsTrackingAndSelf(player, new SymmetryEffectPacket(to, targets));
	}

	public static boolean presentInHotbar(EntityPlayer player) {
		InventoryPlayer inv = player.getInventory();
		for (int i = 0; i < InventoryExt.getSelectionSize(); i++)
			if (AllItems.WAND_OF_SYMMETRY.isIn(inv.getItem(i)))
				return true;
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(SimpleCustomRenderer.create(this, new SymmetryWandItemRenderer()));
	}

}
