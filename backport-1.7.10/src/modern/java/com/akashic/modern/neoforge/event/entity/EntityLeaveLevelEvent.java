package com.akashic.modern.neoforge.event.entity;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

/** Uma entidade saiu do mundo, por qualquer motivo, incluindo o chunk dela sair da memória. */
public class EntityLeaveLevelEvent extends EntityEvent {

    private final World level;

    public EntityLeaveLevelEvent(Entity entity, World level) {
        super(entity);
        this.level = level;
    }

    public World getLevel() {
        return level;
    }
}
