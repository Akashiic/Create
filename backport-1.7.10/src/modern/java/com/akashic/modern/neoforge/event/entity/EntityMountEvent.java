package com.akashic.modern.neoforge.event.entity;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** Uma entidade vai montar em outra, ou desmontar. Cancelar a deixa como está. */
public class EntityMountEvent extends EntityEvent implements ICancellableEvent {

    private final Entity mounting;
    private final Entity mounted;
    private final World level;
    private final boolean isMounting;

    public EntityMountEvent(Entity mounting, Entity mounted, World level, boolean isMounting) {
        super(mounting);
        this.mounting = mounting;
        this.mounted = mounted;
        this.level = level;
        this.isMounting = isMounting;
    }

    public boolean isMounting() {
        return isMounting;
    }

    public boolean isDismounting() {
        return !isMounting;
    }

    public Entity getEntityMounting() {
        return mounting;
    }

    public Entity getEntityBeingMounted() {
        return mounted;
    }

    public World getLevel() {
        return level;
    }
}
