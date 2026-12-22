package com.simibubi.create.infrastructure.command;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Commands;
import com.akashic.modern.commands.arguments.UuidArgument;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.resources.ResourceKey;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.world.level.GameType;
import net.minecraft.world.World;

public class TrainCommand {

	static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("train")
			.requires(cs -> cs.hasPermission(2))
			.then(Commands.literal("remove")
				.then(Commands.argument("train", UuidArgument.uuid())
					.executes(ctx -> runDelete(ctx.getSource(), UuidArgument.getUuid(ctx, "train")))
				)
			).then(Commands.literal("tp")
				.then(Commands.argument("train", UuidArgument.uuid())
					.requires(CommandSourceStack::isPlayer)
					.executes(ctx -> runTeleport(ctx.getSource(), UuidArgument.getUuid(ctx, "train")))
				)
			);
	}

	private static int runDelete(CommandSourceStack source, UUID argument) {
		Train train = Create.RAILWAYS.trains.get(argument);
		if (train == null) {
			source.sendFailure(Component.literal("No Train with id " + argument.toString()
				.substring(0, 5) + "[...] was found"));
			return 0;
		}

		train.invalid = true;
		source.sendSuccess(() -> {
			return Component.literal("Train '").append(train.name)
				.append("' removed successfully");
		}, true);
		return Command.SINGLE_SUCCESS;
	}

	private static int runTeleport(CommandSourceStack source, UUID argument) throws CommandSyntaxException {
		EntityPlayerMP serverPlayer = source.getPlayerOrException();
		GameType gameMode = serverPlayer.gameMode().getGameModeForPlayer();
		if (gameMode != GameType.CREATIVE && gameMode != GameType.SPECTATOR) {
			source.sendFailure(Component.literal("Can only teleport to train when in Creative or Spectator Mode!"));
			return 0;
		}

		Train train = Create.RAILWAYS.trains.get(argument);
		if (train == null) {
			source.sendFailure(Component.literal("No Train with id " + argument.toString()
				.substring(0, 5) + "[...] was found"));
			return 0;
		}

		List<ResourceKey<World>> presentDimensions = train.getPresentDimensions();

		if (presentDimensions.isEmpty()) {
			source.sendFailure(Component.literal("Unable to teleport to Train. No valid location found"));
			return 0;
		}

		ResourceKey<World> levelKey = presentDimensions.get(0);
		WorldServer serverLevel = serverPlayer.getServer().getLevel(levelKey);
		Optional<BlockPos> positionInDimension = train.getPositionInDimension(levelKey);

		if (positionInDimension.isEmpty() || serverLevel == null) {
			source.sendFailure(Component.literal("Unable to teleport to Train. No valid location found"));
			return 0;
		}

		BlockPos pos = positionInDimension.get();

		serverPlayer.moveAndSync(
			serverLevel,
			pos.getX(),
			pos.getY() + 5,
			pos.getZ(),
			serverPlayer.getViewYRot(0),
			serverPlayer.getViewXRot(0)
		);

		source.sendSuccess(() -> {
			return Component.literal("Teleported to Train '").append(train.name)
				.append("' successfully");
		}, true);
		return Command.SINGLE_SUCCESS;
	}

}
