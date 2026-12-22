package com.akashic.modern.world.entity.ai.attributes;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** O atributo da altura do degrau, que no 1.7.10 é um campo da entidade e não aceita mudanças por cima. */
public record StepHeightInstance(Entity entity) implements IAttributeInstance {

    @Override
    public IAttribute getAttribute() {
        return Attributes.STEP_HEIGHT.value();
    }

    @Override
    public double getBaseValue() {
        return entity.stepHeight;
    }

    @Override
    public void setBaseValue(double value) {
        entity.stepHeight = (float) value;
    }

    @Override
    public Collection<AttributeModifier> func_111122_c() {
        return List.of();
    }

    @Override
    public AttributeModifier getModifier(UUID id) {
        return null;
    }

    @Override
    public void applyModifier(AttributeModifier modifier) {
        throw new UnsupportedOperationException("A altura do degrau é um campo: use setBaseValue");
    }

    @Override
    public void removeModifier(AttributeModifier modifier) {}

    @Override
    @SideOnly(Side.CLIENT)
    public void removeAllModifiers() {}

    @Override
    public double getAttributeValue() {
        return entity.stepHeight;
    }
}
