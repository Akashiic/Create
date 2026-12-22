package com.simibubi.create.infrastructure.command;

import java.util.List;

import com.google.common.collect.Lists;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Commands;
import com.akashic.modern.commands.arguments.coordinates.BlockPosArgument;
import com.akashic.modern.core.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.chat.Component;
import net.minecraft.world.WorldServer;
import com.akashic.modern.world.Clearable;
import com.akashic.modern.world.level.GameRules;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.pattern.BlockInWorld;
import com.akashic.modern.world.level.levelgen.structure.BoundingBox;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.ext.LevelExt;

public class CloneCommand {
	private static final Dynamic2CommandExceptionType CLONE_TOO_BIG_EXCEPTION = new Dynamic2CommandExceptionType(
		(arg1, arg2) -> Component.translatable("commands.clone.toobig", arg1, arg2));

	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("clone")
			.requires(cs -> cs.hasPermission(2))
			.then(Commands.argument("begin", BlockPosArgument.blockPos())
				.then(Commands.argument("end", BlockPosArgument.blockPos())
					.then(Commands.argument("destination", BlockPosArgument.blockPos())
						.then(Commands.literal("skipBlocks")
							.executes(ctx -> doClone(ctx.getSource(), BlockPosArgument.getLoadedBlockPos(ctx, "begin"),
								BlockPosArgument.getLoadedBlockPos(ctx, "end"),
								BlockPosArgument.getLoadedBlockPos(ctx, "destination"), false)))
						.executes(ctx -> doClone(ctx.getSource(), BlockPosArgument.getLoadedBlockPos(ctx, "begin"),
							BlockPosArgument.getLoadedBlockPos(ctx, "end"),
							BlockPosArgument.getLoadedBlockPos(ctx, "destination"), true)))))
			.executes(ctx -> {
				ctx.getSource().sendSuccess(() -> Component.literal("Clones all blocks as well as super glue from the specified area to the target destination"), true);

				return Command.SINGLE_SUCCESS;
			});
	}

	private static int doClone(CommandSourceStack source, BlockPos begin, BlockPos end, BlockPos destination,
							   boolean cloneBlocks) throws CommandSyntaxException {
		BoundingBox sourceArea = BoundingBox.fromCorners(begin, end);
		BlockPos destinationEnd = destination.offset(sourceArea.getLength());
		BoundingBox destinationArea = BoundingBox.fromCorners(destination, destinationEnd);

		WorldServer world = source.getLevel();

		int i = sourceArea.getXSpan() * sourceArea.getYSpan() * sourceArea.getZSpan();
		int limit = world.getGameRules().getInt(GameRules.RULE_COMMAND_MODIFICATION_BLOCK_LIMIT);
		if (i > limit)
			throw CLONE_TOO_BIG_EXCEPTION.create(limit, i);

		if (!world.hasChunksAt(begin, end) || !world.hasChunksAt(destination, destinationEnd))
			throw BlockPosArgument.ERROR_NOT_LOADED.create();

		BlockPos diffToTarget = new BlockPos(destinationArea.minX() - sourceArea.minX(),
			destinationArea.minY() - sourceArea.minY(), destinationArea.minZ() - sourceArea.minZ());

		int blockPastes = cloneBlocks ? cloneBlocks(sourceArea, world, diffToTarget) : 0;
		int gluePastes = cloneGlue(sourceArea, world, diffToTarget);

		if (cloneBlocks)
			source.sendSuccess(() -> {
				return Component.literal("Successfully cloned " + blockPastes + " Blocks");
			}, true);

		source.sendSuccess(() -> {
			return Component.literal("Successfully applied glue " + gluePastes + " times");
		}, true);
		return blockPastes + gluePastes;

	}

	private static int cloneGlue(BoundingBox sourceArea, WorldServer world, BlockPos diffToTarget) {
		int gluePastes = 0;

		AABB bb = new AABB(sourceArea.minX(), sourceArea.minY(), sourceArea.minZ(), sourceArea.maxX() + 1,
			sourceArea.maxY() + 1, sourceArea.maxZ() + 1);
		for (SuperGlueEntity g : SuperGlueEntity.collectCropped(world, bb)) {
			g.setPos(g.position()
				.add(Vec3.atLowerCornerOf(diffToTarget)));
			world.addFreshEntity(g);
			gluePastes++;
		}

		return gluePastes;
	}

	private static int cloneBlocks(BoundingBox sourceArea, WorldServer world, BlockPos diffToTarget) {
		int blockPastes = 0;

		List<StructureTemplate.StructureBlockInfo> blocks = Lists.newArrayList();
		List<StructureTemplate.StructureBlockInfo> beBlocks = Lists.newArrayList();

		for (int z = sourceArea.minZ(); z <= sourceArea.maxZ(); ++z) {
			for (int y = sourceArea.minY(); y <= sourceArea.maxY(); ++y) {
				for (int x = sourceArea.minX(); x <= sourceArea.maxX(); ++x) {
					BlockPos currentPos = new BlockPos(x, y, z);
					BlockPos newPos = currentPos.offset(diffToTarget);
					BlockInWorld cached = new BlockInWorld(world, currentPos, false);
					BlockState state = cached.getState();
					TileEntity be = world.getBlockEntity(currentPos);
					if (be != null) {
						NBTTagCompound nbt = be.saveWithFullMetadata();
						beBlocks.add(new StructureTemplate.StructureBlockInfo(newPos, state, nbt));
					} else {
						blocks.add(new StructureTemplate.StructureBlockInfo(newPos, state, null));
					}
				}
			}
		}

		List<StructureTemplate.StructureBlockInfo> allBlocks = Lists.newArrayList();
		allBlocks.addAll(blocks);
		allBlocks.addAll(beBlocks);

		List<StructureTemplate.StructureBlockInfo> reverse = Lists.reverse(allBlocks);

		for (StructureTemplate.StructureBlockInfo info : reverse) {
			TileEntity be = world.getBlockEntity(info.pos());
			Clearable.tryClear(be);
			world.setBlock(info.pos(), Blocks.BARRIER.defaultBlockState(), LevelExt.UPDATE_CLIENTS);
		}

		for (StructureTemplate.StructureBlockInfo info : allBlocks) {
			if (world.setBlock(info.pos(), info.state(), LevelExt.UPDATE_CLIENTS))
				blockPastes++;
		}

		for (StructureTemplate.StructureBlockInfo info : beBlocks) {
			TileEntity be = world.getBlockEntity(info.pos());
			if (be != null && info.nbt() != null) {
				info.nbt().putInt("x", info.pos().getX());
				info.nbt().putInt("y", info.pos().getY());
				info.nbt().putInt("z", info.pos().getZ());
				be.loadWithComponents(info.nbt());
				be.setChanged();
			}

			// idk why the state is set twice for a be, but its done like this in the
			// original clone command
			world.setBlock(info.pos(), info.state(), LevelExt.UPDATE_CLIENTS);
		}

		for (StructureTemplate.StructureBlockInfo info : reverse) {
			world.blockUpdated(info.pos(), info.state().getBlock());
		}

		world.getBlockTicks()
			.copyArea(sourceArea, diffToTarget);

		return blockPastes;
	}

}
