package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;

import net.minecraft.client.Minecraft;
import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Commands;
import com.akashic.modern.network.chat.Component;

import com.akashic.modern.neoforge.common.NeoForgeConfig;

public class FixLightingCommand {
	static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("fixLighting")
			.requires(cs -> cs.hasPermission(0))
			.executes(ctx -> {
				NeoForgeConfig.CLIENT.experimentalForgeLightPipelineEnabled.set(true);
				Minecraft.getMinecraft().levelRenderer.allChanged();

				ctx.getSource().sendSuccess(() -> Component.literal("NeoForge's experimental block rendering pipeline is now enabled."), true);
				return Command.SINGLE_SUCCESS;
			});
	}
}
