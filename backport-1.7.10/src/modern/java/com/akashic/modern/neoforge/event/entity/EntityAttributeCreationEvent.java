package com.akashic.modern.neoforge.event.entity;

import net.minecraft.entity.EntityLivingBase;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.ai.attributes.AttributeSupplier;

/** Hora de dizer com que atributos nascem as criaturas novas. Vem logo depois dos registros. */
public class EntityAttributeCreationEvent extends Event implements IModBusEvent {

    public void put(EntityType<? extends EntityLivingBase> entity, AttributeSupplier attributes) {
        if (entity.defaultAttributes() != null)
            throw new IllegalStateException("Os atributos de " + entity + " já foram definidos");
        entity.setDefaultAttributes(attributes);
    }
}
