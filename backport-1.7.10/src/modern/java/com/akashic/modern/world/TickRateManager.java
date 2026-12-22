package com.akashic.modern.world;

import net.minecraft.entity.Entity;

/** Velocidade do jogo. O 1.7.10 não a deixa mudar. */
public final class TickRateManager {

    public static final TickRateManager NORMAL = new TickRateManager();

    private TickRateManager() {}

    public float tickrate() {
        return 20;
    }

    public boolean isFrozen() {
        return false;
    }

    public boolean runsNormally() {
        return true;
    }

    public boolean isEntityFrozen(Entity entity) {
        return false;
    }
}
