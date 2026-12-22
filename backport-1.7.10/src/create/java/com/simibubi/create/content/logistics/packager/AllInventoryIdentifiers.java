package com.simibubi.create.content.logistics.packager;

import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.api.packager.InventoryIdentifier;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.BlockFace;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.inventory.ISidedInventory;
import com.akashic.modern.world.WorldlyContainerHolder;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.ChestBlock;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.ChestType;
import com.akashic.modern.world.level.block.state.properties.Property;

public class AllInventoryIdentifiers {
	public static void registerDefaults() {
		// identify known single blocks
		InventoryIdentifier.REGISTRY.registerProvider(SimpleRegistry.Provider.forBlockTag(
			AllBlockTags.SINGLE_BLOCK_INVENTORIES.tag, AllInventoryIdentifiers::single
		));

		// connect double chests
		InventoryIdentifier.REGISTRY.registerProvider(block -> {
			Collection<Property<?>> properties = block.defaultBlockState().getProperties();
			if (properties.contains(ChestBlock.TYPE) && properties.contains(ChestBlock.FACING)) {
				return AllInventoryIdentifiers::chest;
			}
			return null;
		});

		// best-effort for WorldlyContainerHolders (just composters in vanilla)
		InventoryIdentifier.REGISTRY.registerProvider(block -> {
			if (block instanceof WorldlyContainerHolder) {
				return AllInventoryIdentifiers::worldlyContainerBlock;
			}
			return null;
		});

		// connect vaults
		InventoryIdentifier.REGISTRY.register(AllBlocks.ITEM_VAULT.get(), (level, state, face) -> {
			TileEntity be = level.getBlockEntity(face.getPos());
			return be instanceof ItemVaultBlockEntity vault ? vault.getInvId() : null;
		});
	}

	private static InventoryIdentifier single(World level, BlockState state, BlockFace face) {
		return new InventoryIdentifier.Single(face.getPos());
	}

	private static InventoryIdentifier chest(World level, BlockState state, BlockFace face) {
		ChestType type = state.getValue(ChestBlock.TYPE);

		if (type != ChestType.SINGLE) {
			Direction toOther = ChestBlock.getConnectedDirection(state);
			BlockPos otherPos = face.getPos().relative(toOther);
			BlockState otherState = level.getBlockState(otherPos);
			if (otherState.is(state.getBlock()) && ChestBlock.getConnectedDirection(otherState) == toOther.getOpposite()) {
				return new InventoryIdentifier.Pair(face.getPos(), otherPos);
			}
		}

		return new InventoryIdentifier.Single(face.getPos());
	}

	private static InventoryIdentifier worldlyContainerBlock(World level, BlockState state, BlockFace face) {
		WorldlyContainerHolder holder = (WorldlyContainerHolder) state.getBlock();
		ISidedInventory container = holder.getContainer(state, level, face.getPos());
		return ofWorldlyContainer(container, face);
	}

	private static InventoryIdentifier ofWorldlyContainer(ISidedInventory container, BlockFace face) {
		Direction side = face.getFace();
		int[] slots = container.getAccessibleSlotsFromSide(side.get3DDataValue());
		// get all faces that have the same slots as the given one
		Set<Direction> directions = EnumSet.of(side);
		for (Direction direction : Iterate.directions) {
			if (direction != side) {
				int[] faceSlots = container.getAccessibleSlotsFromSide(direction.get3DDataValue());
				if (Arrays.equals(slots, faceSlots)) {
					directions.add(direction);
				}
			}
		}
		return new InventoryIdentifier.MultiFace(face.getPos(), directions);
	}

	// called manually when no other Finder is found.
	// currently just checks for ISidedInventory BlockEntities, which would
	// fill the registry with Finders pointlessly if done through a provider.
	public static InventoryIdentifier fallback(World level, BlockState state, BlockFace face) {
		TileEntity be = level.getBlockEntity(face.getPos());
		if (be instanceof ISidedInventory container && !(be instanceof com.akashic.modern.world.level.block.entity.ModernBlockEntity)) {
			return ofWorldlyContainer(container, face);
		}

		return null;
	}
}
