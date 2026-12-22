package com.akashic.modern.neoforge.event;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.neoforged.bus.api.Event;
import com.mojang.brigadier.CommandDispatcher;

/** Hora de registrar os comandos do servidor. */
public class RegisterCommandsEvent extends Event {

    private final CommandDispatcher<CommandSourceStack> dispatcher;

    public RegisterCommandsEvent(CommandDispatcher<CommandSourceStack> dispatcher) {
        this.dispatcher = dispatcher;
    }

    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return dispatcher;
    }
}
