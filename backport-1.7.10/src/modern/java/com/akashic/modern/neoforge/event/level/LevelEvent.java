package com.akashic.modern.neoforge.event.level;

import net.minecraft.world.World;

import com.akashic.modern.neoforged.bus.api.Event;

/** Acontecimento de um mundo, nos dois lados do jogo. */
public abstract class LevelEvent extends Event {

    private final World level;

    public LevelEvent(World level) {
        this.level = level;
    }

    public World getLevel() {
        return level;
    }

    /** O mundo foi criado. No servidor, antes de carregar a área de nascimento. */
    public static class Load extends LevelEvent {

        public Load(World level) {
            super(level);
        }
    }

    /** O mundo vai sair da memória. */
    public static class Unload extends LevelEvent {

        public Unload(World level) {
            super(level);
        }
    }

    /** O mundo foi salvo. Só no servidor. */
    public static class Save extends LevelEvent {

        public Save(World level) {
            super(level);
        }
    }
}
