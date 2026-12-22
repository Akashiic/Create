package com.akashic.modern.neoforge.event.tick;

import net.minecraft.entity.Entity;

import com.akashic.modern.neoforge.event.entity.EntityEvent;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** Antes e depois do tique de cada entidade, nos dois lados. Cancelar o primeiro pula o tique e o segundo evento. */
public abstract class EntityTickEvent extends EntityEvent {

    protected EntityTickEvent(Entity entity) {
        super(entity);
    }

    public static class Pre extends EntityTickEvent implements ICancellableEvent {

        public Pre(Entity entity) {
            super(entity);
        }
    }

    public static class Post extends EntityTickEvent {

        public Post(Entity entity) {
            super(entity);
        }
    }
}
