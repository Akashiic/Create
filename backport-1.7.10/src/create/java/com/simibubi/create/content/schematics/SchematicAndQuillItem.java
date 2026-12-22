package com.simibubi.create.content.schematics;

import java.util.Iterator;

import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;

import net.createmod.catnip.nbt.NBTHelper;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import com.akashic.modern.core.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;

public class SchematicAndQuillItem extends ModernItem {

	public SchematicAndQuillItem(ItemProperties properties) {
		super(properties);
	}

	public static void replaceStructureVoidWithAir(NBTTagCompound nbt) {
		String air = RegisteredObjectsHelper.getKeyOrThrow(Blocks.AIR)
			.toString();
		String structureVoid = RegisteredObjectsHelper.getKeyOrThrow(Blocks.STRUCTURE_VOID)
			.toString();

		NBTHelper.iterateCompoundList(nbt.getList("palette", 10), c -> {
			if (c.contains("Name") && c.getString("Name")
				.equals(structureVoid)) {
				c.putString("Name", air);
			}
		});
	}

	public static void clampGlueBoxes(World level, AABB aabb, NBTTagCompound nbt) {
		NBTTagList listtag = (NBTTagList) nbt.getList("entities", 10).copy();

		for (Iterator<NBTBase> iterator = listtag.iterator(); iterator.hasNext();) {
			NBTBase tag = iterator.next();
			if (!(tag instanceof NBTTagCompound compoundtag))
				continue;
			if (compoundtag.contains("nbt") && new ResourceLocation(compoundtag.getCompound("nbt")
				.getString("id")).equals(AllEntityTypes.SUPER_GLUE.getId())) {
				iterator.remove();
			}
		}

		for (SuperGlueEntity entity : SuperGlueEntity.collectCropped(level, aabb)) {
			Vec3 vec3 = new Vec3(entity.getX() - aabb.minX, entity.getY() - aabb.minY, entity.getZ() - aabb.minZ);
			NBTTagCompound compoundtag = new NBTTagCompound();
			entity.save(compoundtag);
			BlockPos blockpos = BlockPos.containing(vec3);

			NBTTagCompound entityTag = new NBTTagCompound();
			entityTag.put("pos", newDoubleNBTList(vec3.x, vec3.y, vec3.z));
			entityTag.put("blockPos", newIntegerList(blockpos.getX(), blockpos.getY(), blockpos.getZ()));
			entityTag.put("nbt", compoundtag.copy());
			listtag.add(entityTag);
		}

		nbt.put("entities", listtag);
	}

	private static NBTTagList newIntegerList(int... pValues) {
		NBTTagList listtag = new NBTTagList();
		for (int i : pValues)
			listtag.add(new NBTTagInt(i));
		return listtag;
	}

	private static NBTTagList newDoubleNBTList(double... pValues) {
		NBTTagList listtag = new NBTTagList();
		for (double d0 : pValues)
			listtag.add(new NBTTagDouble(d0));
		return listtag;
	}

}
