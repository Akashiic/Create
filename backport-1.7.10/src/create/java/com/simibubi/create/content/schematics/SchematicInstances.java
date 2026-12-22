package com.simibubi.create.content.schematics;

import java.util.concurrent.TimeUnit;

import javax.annotation.Nullable;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.contraptions.StructureTransform;

import net.createmod.catnip.data.WorldAttached;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Vec3i;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.akashic.modern.ext.LevelExt;

public class SchematicInstances {

	private static final WorldAttached<Cache<Integer, SchematicLevel>> LOADED_SCHEMATICS = new WorldAttached<>($ -> CacheBuilder.newBuilder()
			.expireAfterAccess(5, TimeUnit.MINUTES)
			.build());

	@Nullable
	public static SchematicLevel get(World world, ItemStack schematic) {
		Cache<Integer, SchematicLevel> map = LOADED_SCHEMATICS.get(world);
		int hash = getHash(schematic);
		SchematicLevel ifPresent = map.getIfPresent(hash);
		if (ifPresent != null)
			return ifPresent;
		SchematicLevel loadWorld = loadWorld(world, schematic);
		if (loadWorld == null)
			return null;
		map.put(hash, loadWorld);
		return loadWorld;
	}

	private static SchematicLevel loadWorld(World wrapped, ItemStack schematic) {
		if (schematic == null || !schematic.has(AllDataComponents.SCHEMATIC_FILE))
			return null;
		if (!schematic.has(AllDataComponents.SCHEMATIC_DEPLOYED))
			return null;

		StructureTemplate activeTemplate =
			SchematicItem.loadSchematic(wrapped, schematic);

		if (activeTemplate.getSize()
			.equals(Vec3i.ZERO))
			return null;

		BlockPos anchor = schematic.get(AllDataComponents.SCHEMATIC_ANCHOR);
		SchematicLevel world = new SchematicLevel(anchor, wrapped);
		StructurePlaceSettings settings = SchematicItem.getSettings(schematic);
		activeTemplate.placeInWorld(world, anchor, anchor, settings, wrapped.getRandom(), LevelExt.UPDATE_CLIENTS);

		StructureTransform transform = new StructureTransform(settings.getRotationPivot(), Direction.Axis.Y,
			settings.getRotation(), settings.getMirror());
		for (TileEntity be : world.getBlockEntities())
			transform.apply(be);

		return world;
	}

	public static void clearHash(ItemStack schematic) {
		if (schematic == null || !schematic.has(AllDataComponents.SCHEMATIC_FILE))
			return;
		schematic.remove(AllDataComponents.SCHEMATIC_HASH);
	}

	public static int getHash(ItemStack schematic) {
		if (schematic == null || !schematic.has(AllDataComponents.SCHEMATIC_FILE))
			return -1;
		if (!schematic.has(AllDataComponents.SCHEMATIC_HASH))
			schematic.set(AllDataComponents.SCHEMATIC_HASH, schematic.getComponentsPatch().hashCode());
		return schematic.getOrDefault(AllDataComponents.SCHEMATIC_HASH, -1);
	}

}
