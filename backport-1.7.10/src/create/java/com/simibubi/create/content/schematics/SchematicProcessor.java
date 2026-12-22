package com.simibubi.create.content.schematics;

import java.util.Optional;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllStructureProcessorTypes;

import net.createmod.catnip.nbt.NBTProcessors;
import com.akashic.modern.core.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EntityType;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.EntityBlock;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureProcessor;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class SchematicProcessor extends StructureProcessor {
	public static final SchematicProcessor INSTANCE = new SchematicProcessor();
	public static final MapCodec<SchematicProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

	private SchematicProcessor() {
	}

	@Nullable
	@Override
	public StructureTemplate.StructureBlockInfo process(World world, BlockPos pos, BlockPos anotherPos, StructureTemplate.StructureBlockInfo rawInfo,
			StructureTemplate.StructureBlockInfo info, StructurePlaceSettings settings, @Nullable StructureTemplate template) {
		if (info.nbt() != null && info.state().hasBlockEntity()) {
			TileEntity be = ((EntityBlock) info.state().getBlock()).newBlockEntity(info.pos(), info.state());
			if (be != null) {
				NBTTagCompound nbt = NBTProcessors.process(info.state(), be, info.nbt(), false);
				if (nbt != info.nbt())
					return new StructureTemplate.StructureBlockInfo(info.pos(), info.state(), nbt);
			}
		}
		return info;
	}

	@Nullable
	@Override
	public StructureTemplate.StructureEntityInfo processEntity(World world, BlockPos pos, StructureTemplate.StructureEntityInfo rawInfo,
			StructureTemplate.StructureEntityInfo info, StructurePlaceSettings settings, StructureTemplate template) {
		return EntityType.by(info.nbt).flatMap(type -> {
			if (world instanceof World) {
				Entity e = type.create((World) world);
				if (e != null && !e.onlyOpCanSetNbt()) {
					return Optional.of(info);
				}
			}
			return Optional.empty();
		}).orElse(null);
	}

	@Override
	protected StructureProcessorType<?> getType() {
		return AllStructureProcessorTypes.SCHEMATIC.get();
	}
}
