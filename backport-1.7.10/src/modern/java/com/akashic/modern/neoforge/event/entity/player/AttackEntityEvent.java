package com.akashic.modern.neoforge.event.entity.player;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** O jogador bateu em uma entidade. Cancelar anula o golpe. Dispara nos dois lados. */
public class AttackEntityEvent extends PlayerEvent implements ICancellableEvent {

    private final Entity target;

    public AttackEntityEvent(EntityPlayer player, Entity target) {
        super(player);
        this.target = target;
    }

    public Entity getTarget() {
        return target;
    }
}
