package com.akashic.modern.neoforge.event.entity;

import net.minecraft.entity.EntityLivingBase;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.ai.attributes.AttributeSupplier;

/** Hora de cada mod dizer com que atributos nascem as suas criaturas. */
public class EntityAttributeCreationEvent extends Event implements IModBusEvent {

    public void put(EntityType<? extends EntityLivingBase> type, AttributeSupplier attributes) {
        if (type.defaultAttributes() != null)
            throw new IllegalStateException("Atributos repetidos para " + EntityType.getKey(type));
        type.setDefaultAttributes(attributes);
    }
}
