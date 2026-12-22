package com.akashic.modern.neoforged.fml.event.config;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.config.ModConfig;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** Algo aconteceu com uma configuração. Só o mod dono dela recebe. */
public abstract class ModConfigEvent extends Event implements IModBusEvent {

    private final ModConfig config;

    protected ModConfigEvent(ModConfig config) {
        this.config = config;
    }

    public ModConfig getConfig() {
        return config;
    }

    /** Lida pela primeira vez. */
    public static class Loading extends ModConfigEvent {

        public Loading(ModConfig config) {
            super(config);
        }
    }

    /** Mudou no arquivo, na tela de configuração ou no servidor. Pode chegar em outra thread. */
    public static class Reloading extends ModConfigEvent {

        public Reloading(ModConfig config) {
            super(config);
        }
    }

    /** Deixou de valer, porque o mundo fechou. */
    public static class Unloading extends ModConfigEvent {

        public Unloading(ModConfig config) {
            super(config);
        }
    }
}
