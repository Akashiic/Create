package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Commands;
import com.akashic.modern.commands.arguments.coordinates.BlockPosArgument;
import com.akashic.modern.core.BlockPos;
import net.minecraft.world.WorldServer;

public class GlueCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("glue")
			.requires(cs -> cs.hasPermission(2))
			.then(Commands.argument("from", BlockPosArgument.blockPos())
				.then(Commands.argument("to", BlockPosArgument.blockPos())
					.executes(ctx -> {
						BlockPos from = BlockPosArgument.getLoadedBlockPos(ctx, "from");
						BlockPos to = BlockPosArgument.getLoadedBlockPos(ctx, "to");

						WorldServer world = ctx.getSource()
							.getLevel();

						SuperGlueEntity entity = new SuperGlueEntity(world, SuperGlueEntity.span(from, to));
						entity.playPlaceSound();
						world.addFreshEntity(entity);
						return 1;
					})));

	}
}
