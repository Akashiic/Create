package com.akashic.modern.world.level.block.entity;

/** A colmeia do Et Futurum. Os métodos já existem nela. */
public interface BeehiveBlockEntity {

    /** Os nomes são os mesmos que o Et Futurum usa. */
    enum BeeReleaseStatus {
        HONEY_DELIVERED,
        BEE_RELEASED,
        EMERGENCY
    }

    int getHoneyLevel();

    void setHoneyLevel(int level);
}
