package com.akashic.modern.world.entity.ai.attributes;

import java.util.Map;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.google.common.collect.Multimap;

/** Os atributos de uma criatura, com as operações do jogo moderno. */
public record AttributeMap(EntityLivingBase entity) {

    public IAttributeInstance getInstance(Holder<IAttribute> attribute) {
        return entity.getAttribute(attribute);
    }

    public boolean hasAttribute(Holder<IAttribute> attribute) {
        return getInstance(attribute) != null;
    }

    public boolean hasModifier(Holder<IAttribute> attribute, ResourceLocation id) {
        IAttributeInstance instance = getInstance(attribute);
        return instance != null && instance.hasModifier(id);
    }

    public double getValue(Holder<IAttribute> attribute) {
        return entity.getAttributeValue(attribute);
    }

    public double getBaseValue(Holder<IAttribute> attribute) {
        return entity.getAttributeBaseValue(attribute);
    }

    public void addTransientAttributeModifiers(Multimap<Holder<IAttribute>, AttributeModifier> modifiers) {
        for (Map.Entry<Holder<IAttribute>, AttributeModifier> e : modifiers.entries()) {
            IAttributeInstance instance = getInstance(e.getKey());
            if (instance != null) instance.addOrUpdateTransientModifier(e.getValue());
        }
    }

    public void removeAttributeModifiers(Multimap<Holder<IAttribute>, AttributeModifier> modifiers) {
        for (Map.Entry<Holder<IAttribute>, AttributeModifier> e : modifiers.entries()) {
            IAttributeInstance instance = getInstance(e.getKey());
            if (instance != null) instance.removeModifier(e.getValue()
                .id());
        }
    }
}
