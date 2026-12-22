package com.akashic.modern.commands;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ClientCommandHandler;

import com.mojang.brigadier.CommandDispatcher;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Os comandos que rodam só no cliente. */
@SideOnly(Side.CLIENT)
public final class ClientCommands {

    private ClientCommands() {}

    /**
     * Chame uma vez, no init do cliente.
     *
     * @param register quem acrescenta os comandos, que é o evento RegisterClientCommandsEvent
     */
    public static void start(Consumer<CommandDispatcher<CommandSourceStack>> register) {
        Commands commands = new Commands();
        register.accept(commands.getDispatcher());
        // A tela de chat já consultou os comandos do cliente, então esta chamada vai direto ao servidor.
        commands.attach(
            ClientCommandHandler.instance,
            line -> Minecraft.getMinecraft().thePlayer.sendChatMessage(line));
    }
}
