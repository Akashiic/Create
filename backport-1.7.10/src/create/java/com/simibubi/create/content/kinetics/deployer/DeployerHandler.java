package com.simibubi.create.content.kinetics.deployer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.tuple.Pair;
import javax.annotation.Nullable;

import com.google.common.collect.HashMultimap;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.mounted.CartAssemblerBlockItem;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItem;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity.Mode;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.BlockHelper;

import net.createmod.catnip.levelWrappers.WrappedLevel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ItemInWorldManager;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EquipmentSlot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import com.akashic.modern.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.BlockItem;
import com.akashic.modern.world.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.MobBucketItem;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.item.enchantment.EnchantmentHelper;
import com.akashic.modern.world.level.ClipContext;
import com.akashic.modern.world.level.GameType;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.BaseFireBlock;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.DoublePlantBlock;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.fluids.Fluid;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.common.CommonHooks;
import com.akashic.modern.world.level.block.kind.BaseRailBlock;
import com.akashic.modern.neoforge.common.util.TriState;
import com.akashic.modern.neoforge.event.EventHooks;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.item.ItemUses;
import com.akashic.modern.world.item.component.ItemAttributeModifiers;
import com.akashic.modern.world.level.block.BlockLogic;

public class DeployerHandler {
	private static final Map<BlockPos, List<EntityItem>> CAPTURED_BLOCK_DROPS = new HashMap<>();
	public static final Map<BlockPos, List<EntityItem>> CAPTURED_BLOCK_DROPS_VIEW = Collections.unmodifiableMap(CAPTURED_BLOCK_DROPS);

	private static final class ItemUseWorld extends WrappedLevel {
		private final Direction face;
		private final BlockPos pos;
		boolean rayMode = false;

		private ItemUseWorld(WorldServer level, Direction face, BlockPos pos) {
			super(level);
			this.face = face;
			this.pos = pos;
		}

		@Override
		public WorldServer getLevel() {
			// This is safe, we always pass WorldServer in the constructor
			return (WorldServer) level;
		}

		@Override
		public BlockHitResult clip(ClipContext context) {
			rayMode = true;
			BlockHitResult rayTraceBlocks = super.clip(context);
			rayMode = false;
			return rayTraceBlocks;
		}

		@Override
		public BlockState getBlockState(BlockPos position) {
			if (rayMode && (pos.relative(face.getOpposite(), 3)
				.equals(position)
				|| pos.relative(face.getOpposite(), 1)
				.equals(position)))
				return Blocks.BEDROCK.defaultBlockState();
			return level.getBlockState(position);
		}
	}

	static boolean shouldActivate(ItemStack held, World world, BlockPos targetPos, Direction facing) {
		if (held.getItem() instanceof BlockItem)
			if (world.getBlockState(targetPos)
				.getBlock() == ((BlockItem) held.getItem()).getBlock())
				return false;

		if (held.getItem() instanceof BucketItem bucketItem) {
			Fluid fluid = bucketItem.content();
			if (fluid != Fluids.EMPTY && world.getFluidState(targetPos)
				.getType() == fluid)
				return false;
		}

		if (!held.isEmpty() && facing == Direction.DOWN
			&& BlockEntityBehaviour.get(world, targetPos, TransportedItemStackHandlerBehaviour.TYPE) != null)
			return false;

		return true;
	}

	static void activate(DeployerFakePlayer player, Vec3 vec, BlockPos clickedPos, Vec3 extensionVector, Mode mode) {
		HashMultimap<Holder<IAttribute>, AttributeModifier> attributeModifiers = HashMultimap.create();
		ItemStack mainHandItem = player.getMainHandItem();
		ItemAttributeModifiers.of(mainHandItem)
			.modifiers()
			.forEach(e -> attributeModifiers.put(e.attribute(), e.modifier()));

		player.getAttributes()
			.addTransientAttributeModifiers(attributeModifiers);
		activateInner(player, vec, clickedPos, extensionVector, mode);
		player.getAttributes()
			.removeAttributeModifiers(attributeModifiers);
	}

	private static void activateInner(DeployerFakePlayer player, Vec3 vec, BlockPos clickedPos, Vec3 extensionVector,
									  Mode mode) {
		Vec3 rayOrigin = vec.add(extensionVector.scale(3 / 2f + 1 / 64f));
		Vec3 rayTarget = vec.add(extensionVector.scale(5 / 2f - 1 / 64f));
		player.setPos(rayOrigin.x, rayOrigin.y, rayOrigin.z);
		BlockPos pos = BlockPos.containing(vec);
		ItemStack stack = player.getMainHandItem();
		Item item = stack.getItem();

		// Check for entities
		final WorldServer level = player.serverLevel();
		List<Entity> entities = level.getEntitiesOfClass(Entity.class, new AABB(clickedPos))
			.stream()
			.filter(e -> !(e instanceof AbstractContraptionEntity))
			.toList();
		InteractionHand hand = InteractionHand.MAIN_HAND;
		if (!entities.isEmpty()) {
			Entity entity = entities.get(level.rand.nextInt(entities.size()));
			List<EntityItem> capturedDrops = new ArrayList<>();
			boolean success = false;
			entity.captureDrops(capturedDrops);

			// Use on entity
			if (mode == Mode.USE) {
				InteractionResult cancelResult = CommonHooks.onInteractEntity(player, entity, hand);
				if (cancelResult == InteractionResult.FAIL) {
					entity.captureDrops(null);
					return;
				}
				if (cancelResult == null) {
					if (entity.interact(player, hand)
						.consumesAction()) {
						if (entity instanceof EntityVillager villager) {
							if (villager.getTradingPlayer() instanceof DeployerFakePlayer)
								villager.setTradingPlayer(null);
						}
						success = true;
					} else if (entity instanceof EntityLivingBase livingEntity && ItemUses.interactLivingEntity(stack, player, livingEntity, hand)
						.consumesAction())
						success = true;
				}
				if (!success && entity instanceof EntityPlayer playerEntity) {
					if (stack.has(DataComponents.FOOD)) {
						FoodProperties foodProperties = item.getFoodProperties(stack, player);
						if (foodProperties != null && playerEntity.canEat(foodProperties.canAlwaysEat())) {
							ItemStack copy = stack.copy();
							player.setItemInHand(hand, stack.finishUsingItem(level, playerEntity));
							player.spawnedItemEffects = copy;
							success = true;
						}
					}
					if (AllItemTags.DEPLOYABLE_DRINK.matches(stack)) {
						player.spawnedItemEffects = stack.copy();
						player.setItemInHand(hand, stack.finishUsingItem(level, playerEntity));
						success = true;
					}
				}
			}

			// Punch entity
			if (mode == Mode.PUNCH) {
				player.resetAttackStrengthTicker();
				player.attack(entity);
				success = true;
			}

			entity.captureDrops(null);
			capturedDrops.forEach(e -> player.getInventory()
				.placeItemBackInInventory(e.getItem()));
			if (success)
				return;
		}

		// Shoot ray
		ClipContext rayTraceContext =
			new ClipContext(rayOrigin, rayTarget, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player);
		BlockHitResult result = level.clip(rayTraceContext);
		if (result.getBlockPos() != clickedPos)
			result = new BlockHitResult(result.getLocation(), result.getDirection(), clickedPos, result.isInside());
		BlockState clickedState = level.getBlockState(clickedPos);
		Direction face = result.getDirection();
		if (face == null)
			face = Direction.getNearest(extensionVector.x, extensionVector.y, extensionVector.z)
				.getOpposite();

		// Left click
		if (mode == Mode.PUNCH) {
			if (!level.mayInteract(player, clickedPos))
				return;
			if (clickedState.getShape(level, clickedPos)
				.isEmpty()) {
				player.blockBreakingProgress = null;
				return;
			}
			LeftClickBlock event = CommonHooks.onLeftClickBlock(player, clickedPos, face, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
			if (event.isCanceled())
				return;
			if (BlockHelper.extinguishFire(level, player, clickedPos, face))
				return;
			if (event.getUseBlock() != TriState.FALSE)
				clickedState.attack(level, clickedPos, player);
			if (stack.isEmpty())
				return;

			float progress = clickedState.getDestroyProgress(player, level, clickedPos) * 16;
			float before = 0;
			Pair<BlockPos, Float> blockBreakingProgress = player.blockBreakingProgress;
			if (blockBreakingProgress != null)
				before = blockBreakingProgress.getValue();
			progress += before;
			level.playSound(null, clickedPos, clickedState.getSoundType()
				.getHitSound(), SoundSource.NEUTRAL, .25f, 1);

			if (progress >= 1) {
				tryHarvestBlock(player, player.gameMode(), clickedPos);
				level.destroyBlockProgress(player.getId(), clickedPos, -1);
				player.blockBreakingProgress = null;
				return;
			}
			if (progress <= 0) {
				player.blockBreakingProgress = null;
				return;
			}

			if ((int) (before * 10) != (int) (progress * 10))
				level.destroyBlockProgress(player.getId(), clickedPos, (int) (progress * 10));
			player.blockBreakingProgress = Pair.of(clickedPos, progress);
			return;
		}

		// Right click
		UseOnContext itemusecontext = new UseOnContext(player, hand, result);
		TriState useBlock = TriState.DEFAULT;
		TriState useItem = TriState.DEFAULT;
		if (!clickedState.getShape(level, clickedPos)
			.isEmpty()) {
			RightClickBlock event = CommonHooks.onRightClickBlock(player, hand, clickedPos, result);
			useBlock = event.getUseBlock();
			useItem = event.getUseItem();
		}

		// Item has custom active use
		if (useItem != TriState.FALSE) {
			InteractionResult actionresult = ItemUses.onItemUseFirst(stack, itemusecontext);
			if (actionresult != InteractionResult.PASS)
				return;
		}

		boolean holdingSomething = !player.getMainHandItem()
			.isEmpty();
		boolean flag1 =
			!(player.isShiftKeyDown() && holdingSomething) || (stack.doesSneakBypassUse(level, clickedPos, player));

		// Use on block
		if (useBlock != TriState.FALSE && flag1
			&& safeOnUse(clickedState, level, clickedPos, player, hand, result).consumesAction())
			return;
		if (stack.isEmpty())
			return;
		if (useItem == TriState.FALSE)
			return;
		if (item instanceof CartAssemblerBlockItem
			&& clickedState.canBeReplaced(new BlockPlaceContext(itemusecontext)))
			return;

		// Reposition fire placement for convenience
		if (item == Items.FLINT_AND_STEEL) {
			Direction newFace = result.getDirection();
			BlockPos newPos = result.getBlockPos();
			if (!BaseFireBlock.canBePlacedAt(level, clickedPos, newFace))
				newFace = Direction.UP;
			if (clickedState.isAir())
				newPos = newPos.relative(face.getOpposite());
			result = new BlockHitResult(result.getLocation(), newFace, newPos, result.isInside());
			itemusecontext = new UseOnContext(player, hand, result);
		}

		// 'Inert' item use behaviour & block placement
		InteractionResult onItemUse = ItemUses.useOn(stack, itemusecontext);
		if (onItemUse.consumesAction()) {
			if (item instanceof BlockItem bi
				&& (bi.getBlock() instanceof com.akashic.modern.world.level.block.kind.BaseRailBlock || bi.getBlock() instanceof ITrackBlock))
				player.placedTracks = true;
			return;
		}

		if (item == Items.ENDER_PEARL)
			return;
		if (AllItemTags.DEPLOYABLE_DRINK.matches(item))
			return;

		// buckets create their own ray, We use a fake wall to contain the active area
		World itemUseWorld = level;
		if (item instanceof BucketItem || item instanceof SandPaperItem)
			itemUseWorld = new ItemUseWorld(level, face, pos);

		InteractionResultHolder<ItemStack> onItemRightClick = ItemUses.use(item, itemUseWorld, player, hand);

		if (onItemRightClick.getResult().consumesAction() && item instanceof MobBucketItem bucketItem)
			bucketItem.checkExtraContent(player, level, stack, clickedPos);

		ItemStack resultStack = onItemRightClick.getObject();
		if (resultStack != stack || resultStack.getCount() != stack.getCount() || resultStack.getUseDuration(player) > 0
			|| resultStack.getDamageValue() != stack.getDamageValue()) {
			player.setItemInHand(hand, onItemRightClick.getObject());
		}

		if (stack.getItem() instanceof SandPaperItem && stack.has(AllDataComponents.SAND_PAPER_POLISHING)) {
			player.spawnedItemEffects = stack.get(AllDataComponents.SAND_PAPER_POLISHING).item();
			AllSoundEvents.SANDING_SHORT.playOnServer(level, pos, .25f, 1f);
		}

		if (!player.getUseItem()
			.isEmpty())
			player.setItemInHand(hand, stack.finishUsingItem(level, player));

		player.stopUsingItem();
	}

	public static boolean tryHarvestBlock(EntityPlayerMP player, ItemInWorldManager interactionManager, BlockPos pos) {
		// <> PlayerInteractionManager#tryHarvestBlock

		WorldServer world = player.serverLevel();
		BlockState blockstate = world.getBlockState(pos);
		GameType gameType = interactionManager.getGameModeForPlayer();

		if (CommonHooks.fireBlockBreak(world, gameType, player, pos, blockstate).isCanceled())
			return false;

		TileEntity blockEntity = world.getBlockEntity(pos);
		if (player.blockActionRestricted(world, pos, gameType))
			return false;

		ItemStack prevHeldItem = player.getMainHandItem();
		ItemStack heldItem = prevHeldItem.copy();

		boolean canHarvest = blockstate.canHarvestBlock(world, pos, player);
		prevHeldItem.mineBlock(world, blockstate, pos, player);
		if (prevHeldItem.isEmpty() && !heldItem.isEmpty())
			EventHooks.onPlayerDestroyItem(player, heldItem, InteractionHand.MAIN_HAND);

		BlockPos posUp = pos.above();
		BlockState stateUp = world.getBlockState(posUp);
		if (blockstate.getBlock() instanceof net.minecraft.block.BlockDoublePlant
			&& blockstate.getValue(com.akashic.modern.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER
			&& stateUp.getBlock() == blockstate.getBlock()
			&& stateUp.getValue(com.akashic.modern.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
			// hack to prevent DoublePlantBlock from dropping a duplicate item
			world.setBlock(pos, Blocks.AIR.defaultBlockState(), LevelExt.UPDATE_ALL | LevelExt.UPDATE_SUPPRESS_DROPS);
			world.setBlock(posUp, Blocks.AIR.defaultBlockState(), LevelExt.UPDATE_ALL | LevelExt.UPDATE_SUPPRESS_DROPS);
		} else {
			if (!blockstate.onDestroyedByPlayer(world, pos, player, canHarvest, world.getFluidState(pos)))
				return true;
		}

		blockstate.getBlock()
			.destroy(world, pos, blockstate);
		if (!canHarvest)
			return true;

		BlockLogic.getDrops(blockstate, world, pos, blockEntity, player, prevHeldItem)
			.forEach(item -> player.getInventory().placeItemBackInInventory(item));
		blockstate.spawnAfterBreak(world, pos, prevHeldItem, true);
		return true;
	}

	public static InteractionResult safeOnUse(BlockState state, World world, BlockPos pos, EntityPlayer player,
											  InteractionHand hand, BlockHitResult ray) {
		List<EntityItem> drops = new ArrayList<>(4);
		CAPTURED_BLOCK_DROPS.put(pos, drops);
		try {
			InteractionResult result = BlockHelper.invokeUse(state, world, player, hand, ray);
			for (EntityItem itemEntity : drops)
				player.getInventory().placeItemBackInInventory(itemEntity.getItem());
			return result;
		} finally {
			CAPTURED_BLOCK_DROPS.remove(pos);
		}
	}

}
