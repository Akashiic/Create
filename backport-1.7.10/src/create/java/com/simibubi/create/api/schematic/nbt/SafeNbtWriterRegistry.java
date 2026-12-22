package com.simibubi.create.api.schematic.nbt;

import com.simibubi.create.api.registry.SimpleRegistry;

import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityType;

/**
 * Registry for safe NBT writers, used for filtering unsafe TileEntity data out of schematics.
 * <p>
 * This is used to exclude specific tags that would result in exploits, ex. signs that execute commands when clicked.
 * <p>
 * This is provided as an alternative to {@link PartialSafeNBT}.
 */
public class SafeNbtWriterRegistry {
	public static final SimpleRegistry<BlockEntityType<?>, SafeNbtWriter> REGISTRY = SimpleRegistry.create();

	@FunctionalInterface
	public interface SafeNbtWriter {
		/**
		 * Write filtered, safe NBT to the given tag. This is always called on the logical server.
		 * @param tag the NBT tag to write to
		 */
		void writeSafe(TileEntity be, NBTTagCompound tag);
	}

	private SafeNbtWriterRegistry() {
		throw new AssertionError("This class should not be instantiated");
	}
}
