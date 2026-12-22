package com.akashic.modern.neoforge.event.tick;

import java.util.function.BooleanSupplier;

import net.minecraft.world.World;

import com.akashic.modern.neoforged.bus.api.Event;

/** Antes e depois de cada tique de um mundo, nos dois lados do jogo. */
public abstract class LevelTickEvent extends Event {

    private final BooleanSupplier haveTime;
    private final World level;

    protected LevelTickEvent(BooleanSupplier haveTime, World level) {
        this.haveTime = haveTime;
        this.level = level;
    }

    /** @return se o servidor ainda está dentro dos 50 ms deste tique */
    public boolean hasTime() {
        return haveTime.getAsBoolean();
    }

    public World getLevel() {
        return level;
    }

    public static class Pre extends LevelTickEvent {

        public Pre(BooleanSupplier haveTime, World level) {
            super(haveTime, level);
        }
    }

    public static class Post extends LevelTickEvent {

        public Post(BooleanSupplier haveTime, World level) {
            super(haveTime, level);
        }
    }
}
