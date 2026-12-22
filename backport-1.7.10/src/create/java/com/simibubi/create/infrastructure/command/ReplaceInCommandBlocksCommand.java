package com.simibubi.create.infrastructure.command;

import org.apache.commons.lang3.mutable.MutableInt;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Commands;
import com.akashic.modern.commands.arguments.coordinates.BlockPosArgument;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.chat.Component;
import net.minecraft.world.WorldServer;
import com.akashic.modern.world.level.BaseCommandBlock;
import com.akashic.modern.world.level.block.CommandBlock;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.CommandBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public class ReplaceInCommandBlocksCommand {

	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("replaceInCommandBlocks")
			.requires(cs -> cs.hasPermission(2))
			.then(Commands.argument("begin", BlockPosArgument.blockPos())
				.then(Commands.argument("end", BlockPosArgument.blockPos())
					.then(Commands.argument("toReplace", StringArgumentType.string())
						.then(Commands.argument("replaceWith", StringArgumentType.string())
							.executes(ctx -> {
								doReplace(ctx.getSource(), BlockPosArgument.getLoadedBlockPos(ctx, "begin"),
									BlockPosArgument.getLoadedBlockPos(ctx, "end"),
									StringArgumentType.getString(ctx, "toReplace"),
									StringArgumentType.getString(ctx, "replaceWith"));
								return 1;
							})))));

	}

	private static void doReplace(CommandSourceStack source, BlockPos from, BlockPos to, String toReplace,
								  String replaceWith) {
		WorldServer world = source.getLevel();
		MutableInt blocks = new MutableInt(0);
		BlockPos.betweenClosedStream(from, to)
			.forEach(pos -> {
				BlockState blockState = world.getBlockState(pos);
				if (!(blockState.getBlock() instanceof CommandBlock))
					return;
				TileEntity blockEntity = world.getBlockEntity(pos);
				if (!(blockEntity instanceof CommandBlockEntity cb))
					return;
				BaseCommandBlock commandBlockLogic = cb.getCommandBlock();
				String command = commandBlockLogic.getCommand();
				if (command.indexOf(toReplace) != -1)
					blocks.increment();
				commandBlockLogic.setCommand(command.replaceAll(toReplace, replaceWith));
				cb.setChanged();
				world.sendBlockUpdated(pos, blockState, blockState, 2);
			});
		int intValue = blocks.intValue();
		if (intValue == 0) {
			source.sendSuccess(() -> {
				return Component.literal("Couldn't find \"" + toReplace + "\" anywhere.");
			}, true);
			return;
		}
		source.sendSuccess(() -> {
			return Component.literal("Replaced occurrences in " + intValue + " blocks.");
		}, true);
	}

}
