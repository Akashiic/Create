package com.akashic.modern.neoforge.client.event;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.neoforged.bus.api.Event;
import com.mojang.brigadier.CommandDispatcher;

/** Hora de registrar os comandos que rodam no cliente, sem o servidor saber. */
public class RegisterClientCommandsEvent extends Event {

    private final CommandDispatcher<CommandSourceStack> dispatcher;

    public RegisterClientCommandsEvent(CommandDispatcher<CommandSourceStack> dispatcher) {
        this.dispatcher = dispatcher;
    }

    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return dispatcher;
    }
}
