package com.simibubi.create.infrastructure.command;

import java.util.Collection;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.IDisplayAssemblyExceptions;

import net.createmod.catnip.platform.CatnipServices;
import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Commands;
import com.akashic.modern.commands.arguments.EntityArgument;
import com.akashic.modern.commands.arguments.coordinates.BlockPosArgument;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.chat.Component;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.world.entity.ai.attributes.Attributes;
import com.akashic.modern.world.level.ClipContext;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

public class HighlightCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("highlight")
			.then(Commands.argument("pos", BlockPosArgument.blockPos())
				.then(Commands.argument("players", EntityArgument.players())
					.executes(ctx -> {
						Collection<EntityPlayerMP> players = EntityArgument.getPlayers(ctx, "players");
						BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");

						CatnipServices.NETWORK.sendToClients(players, new HighlightPacket(pos));

						return players.size();
					}))
				// .requires(AllCommands.sourceIsPlayer)
				.executes(ctx -> {
					BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");

					CatnipServices.NETWORK.sendToClient((EntityPlayerMP) ctx.getSource().getEntity(), new HighlightPacket(pos));

					return Command.SINGLE_SUCCESS;
				}))
			// .requires(AllCommands.sourceIsPlayer)
			.executes(ctx -> {
				EntityPlayerMP player = ctx.getSource()
					.getPlayerOrException();
				return highlightAssemblyExceptionFor(player, ctx.getSource());
			});

	}

	private static void sendMissMessage(CommandSourceStack source) {
		source.sendSuccess(() -> Component.literal("Try looking at a Block that has failed to assemble a Contraption and try again."), true);
	}

	private static int highlightAssemblyExceptionFor(EntityPlayerMP player, CommandSourceStack source) {
		double distance = player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
		Vec3 start = player.getEyePosition(1);
		Vec3 look = player.getViewVector(1);
		Vec3 end = start.add(look.x * distance, look.y * distance, look.z * distance);
		World world = player.level();

		BlockHitResult ray = world.clip(
			new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
		if (ray.getType() == HitResult.Type.MISS) {
			sendMissMessage(source);
			return 0;
		}

		BlockPos pos = ray.getBlockPos();
		TileEntity be = world.getBlockEntity(pos);
		if (!(be instanceof IDisplayAssemblyExceptions display)) {
			sendMissMessage(source);
			return 0;
		}

		AssemblyException exception = display.getLastAssemblyException();
		if (exception == null) {
			sendMissMessage(source);
			return 0;
		}

		if (!exception.hasPosition()) {
			source.sendSuccess(() -> Component.literal("Can't highlight a specific position for this issue"), true);
			return Command.SINGLE_SUCCESS;
		}

		BlockPos p = exception.getPosition();
		String command = "/create highlight " + p.getX() + " " + p.getY() + " " + p.getZ();
		player.mcServer.getCommands().performPrefixedCommand(source, command);

		return Command.SINGLE_SUCCESS;
	}
}
