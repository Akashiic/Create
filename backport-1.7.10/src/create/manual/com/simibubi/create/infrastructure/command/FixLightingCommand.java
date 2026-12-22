package com.simibubi.create.infrastructure.command;

import net.minecraft.client.Minecraft;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Commands;
import com.akashic.modern.network.chat.Component;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;

/**
 * O original liga o desenho experimental de luz do NeoForge, que não existe no 1.7.10. Aqui sobra a outra metade, que é
 * redesenhar o mundo.
 */
public class FixLightingCommand {

	static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("fixLighting")
			.requires(cs -> cs.hasPermission(0))
			.executes(ctx -> {
				Minecraft.getMinecraft().renderGlobal.loadRenderers();

				ctx.getSource().sendSuccess(() -> Component.literal("Redrew the world. The experimental lighting this command enables does not exist in this version."), true);
				return Command.SINGLE_SUCCESS;
			});
	}
}
