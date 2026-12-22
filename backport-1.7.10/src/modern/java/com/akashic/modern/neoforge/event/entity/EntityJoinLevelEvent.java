package com.akashic.modern.neoforge.event.entity;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** Uma entidade vai entrar no mundo. Cancelar a deixa de fora. */
public class EntityJoinLevelEvent extends EntityEvent implements ICancellableEvent {

    private final World level;
    private final boolean loadedFromDisk;

    public EntityJoinLevelEvent(Entity entity, World level) {
        this(entity, level, false);
    }

    public EntityJoinLevelEvent(Entity entity, World level, boolean loadedFromDisk) {
        super(entity);
        this.level = level;
        this.loadedFromDisk = loadedFromDisk;
    }

    public World getLevel() {
        return level;
    }

    /** @return se ela veio de um chunk salvo. Sempre {@code false} no cliente. */
    public boolean loadedFromDisk() {
        return loadedFromDisk;
    }
}
