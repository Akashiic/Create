package com.simibubi.create.infrastructure.command;

import static com.akashic.modern.commands.Commands.literal;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.debugInfo.ServerDebugInfoPacket;

import net.createmod.catnip.platform.CatnipServices;
import com.akashic.modern.commands.CommandSourceStack;
import net.minecraft.entity.player.EntityPlayerMP;

public class DebugInfoCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return literal("debuginfo").executes(ctx -> {
			CommandSourceStack source = ctx.getSource();
			EntityPlayerMP player = source.getPlayerOrException();

			Create.lang().translate("command.debuginfo.sending")
				.sendChat(player);
			CatnipServices.NETWORK.sendToClient(player, new ServerDebugInfoPacket(player));
			return Command.SINGLE_SUCCESS;
		});
	}
}
