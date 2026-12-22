package com.akashic.modern.neoforge.event.entity.living;

import java.util.Collection;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.DamageSource;

import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** Uma criatura morreu e vai soltar itens. Cancelar impede todos. Só no servidor. */
public class LivingDropsEvent extends LivingEvent implements ICancellableEvent {

    private final DamageSource source;
    private final Collection<EntityItem> drops;
    private final boolean recentlyHit;

    public LivingDropsEvent(EntityLivingBase entity, DamageSource source, Collection<EntityItem> drops,
        boolean recentlyHit) {
        super(entity);
        this.source = source;
        this.drops = drops;
        this.recentlyHit = recentlyHit;
    }

    public DamageSource getSource() {
        return source;
    }

    public Collection<EntityItem> getDrops() {
        return drops;
    }

    /** @return se um jogador a feriu há pouco tempo */
    public boolean isRecentlyHit() {
        return recentlyHit;
    }
}
