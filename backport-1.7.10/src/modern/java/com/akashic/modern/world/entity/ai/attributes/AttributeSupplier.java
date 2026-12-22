package com.akashic.modern.world.entity.ai.attributes;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

import com.akashic.modern.core.Holder;

/** Valores com que os atributos de um tipo de criatura nascem. */
public final class AttributeSupplier {

    private final Map<Holder<IAttribute>, Double> values;

    private AttributeSupplier(Map<Holder<IAttribute>, Double> values) {
        this.values = values;
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean hasAttribute(Holder<IAttribute> attribute) {
        return values.containsKey(attribute);
    }

    public double getBaseValue(Holder<IAttribute> attribute) {
        Double value = values.get(attribute);
        if (value == null) throw new IllegalArgumentException("Sem o atributo " + attribute.getRegisteredName());
        return value;
    }

    public double getValue(Holder<IAttribute> attribute) {
        return getBaseValue(attribute);
    }

    /** Registra na criatura o que faltar e acerta os valores. */
    public void applyTo(EntityLivingBase entity) {
        values.forEach((attribute, value) -> {
            IAttributeInstance instance = entity.getAttribute(attribute);
            if (instance == null) instance = entity.getAttributeMap()
                .registerAttribute(attribute.value());
            instance.setBaseValue(value);
        });
    }

    public static final class Builder {

        private final Map<Holder<IAttribute>, Double> values = new LinkedHashMap<>();

        public Builder add(Holder<IAttribute> attribute) {
            return add(
                attribute,
                attribute.value()
                    .getDefaultValue());
        }

        public Builder add(Holder<IAttribute> attribute, double value) {
            values.put(attribute, value);
            return this;
        }

        public AttributeSupplier build() {
            return new AttributeSupplier(new LinkedHashMap<>(values));
        }
    }
}
