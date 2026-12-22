package com.akashic.modern.neoforge.client.event;

import net.minecraft.client.settings.KeyBinding;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

import cpw.mods.fml.client.registry.ClientRegistry;

/** Hora de pôr teclas na tela de controles. O jogo lê as que o jogador escolheu logo depois. */
public class RegisterKeyMappingsEvent extends Event implements IModBusEvent {

    public void register(KeyBinding key) {
        ClientRegistry.registerKeyBinding(key);
    }
}
