package net.createmod.catnip.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Commands;
import com.akashic.modern.commands.arguments.EntityArgument;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.PlayerCapabilities;

public class FlySpeedCommand {

	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("flySpeed")
			.requires(cs -> cs.hasPermission(2))
			.then(Commands.argument("speed", FloatArgumentType.floatArg(0))
				.then(Commands.argument("target", EntityArgument.player())
					.executes(ctx -> sendFlySpeedUpdate(ctx, EntityArgument.getPlayer(ctx, "target"),
						FloatArgumentType.getFloat(ctx, "speed"))))
				.executes(ctx -> sendFlySpeedUpdate(ctx, ctx.getSource()
					.getPlayerOrException(), FloatArgumentType.getFloat(ctx, "speed"))))
			.then(Commands.literal("reset")
				.then(Commands.argument("target", EntityArgument.player())
					.executes(ctx -> sendFlySpeedUpdate(ctx, EntityArgument.getPlayer(ctx, "target"), 0.05f)))
				.executes(ctx -> sendFlySpeedUpdate(ctx, ctx.getSource()
					.getPlayerOrException(), 0.05f))

			);
	}

	private static int sendFlySpeedUpdate(CommandContext<CommandSourceStack> ctx, EntityPlayerMP player, float speed) {
		PlayerCapabilities abilities = player.getAbilities();
		abilities.setFlyingSpeed(speed);
		player.connection.send(new ClientboundPlayerAbilitiesPacket(abilities));
		ctx.getSource().sendSuccess(() ->
				Component.literal("[Catnip]: ").withStyle(EnumChatFormatting.YELLOW).append(Component.translatable("catnip.util.fly_speed_set.message", player.getName().copy(), speed).withStyle(EnumChatFormatting.WHITE)),
			true
		);

		return Command.SINGLE_SUCCESS;
	}

}
