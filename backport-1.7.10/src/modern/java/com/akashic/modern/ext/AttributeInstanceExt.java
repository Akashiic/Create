package com.akashic.modern.ext;

import java.util.Collection;
import java.util.List;

import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.world.entity.ai.attributes.AttributeModifier;

/** Métodos do jogo moderno acrescentados a {@link IAttributeInstance}. */
public interface AttributeInstanceExt {

    private IAttributeInstance self() {
        return (IAttributeInstance) this;
    }

    default double getValue() {
        return self().getAttributeValue();
    }

    @SuppressWarnings("unchecked")
    default List<AttributeModifier> getModifiers() {
        Collection<net.minecraft.entity.ai.attributes.AttributeModifier> all = self().func_111122_c();
        return all.stream()
            .map(AttributeModifier::of)
            .toList();
    }

    default AttributeModifier getModifier(ResourceLocation id) {
        net.minecraft.entity.ai.attributes.AttributeModifier found = self().getModifier(AttributeModifier.legacyId(id));
        return found == null ? null : AttributeModifier.of(found);
    }

    default boolean hasModifier(ResourceLocation id) {
        return self().getModifier(AttributeModifier.legacyId(id)) != null;
    }

    /** Mudança que não é salva com a criatura. */
    default void addTransientModifier(AttributeModifier modifier) {
        self().applyModifier(
            modifier.toLegacy()
                .setSaved(false));
    }

    default void addOrUpdateTransientModifier(AttributeModifier modifier) {
        removeModifier(modifier.id());
        addTransientModifier(modifier);
    }

    default void addPermanentModifier(AttributeModifier modifier) {
        self().applyModifier(modifier.toLegacy());
    }

    default void addOrReplacePermanentModifier(AttributeModifier modifier) {
        removeModifier(modifier.id());
        addPermanentModifier(modifier);
    }

    default boolean removeModifier(ResourceLocation id) {
        net.minecraft.entity.ai.attributes.AttributeModifier found = self().getModifier(AttributeModifier.legacyId(id));
        if (found == null) return false;
        self().removeModifier(found);
        return true;
    }

    default void removeModifier(AttributeModifier modifier) {
        removeModifier(modifier.id());
    }
}
