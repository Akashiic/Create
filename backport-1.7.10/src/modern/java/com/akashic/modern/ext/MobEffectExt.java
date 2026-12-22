package com.akashic.modern.ext;

import java.util.Map;
import java.util.function.BiConsumer;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.effect.MobEffectCategory;
import com.akashic.modern.world.entity.ai.attributes.AttributeModifier;

/** Métodos do jogo moderno acrescentados a {@link Potion}. */
public interface MobEffectExt {

    private Potion self() {
        return (Potion) this;
    }

    default boolean isInstantenous() {
        return self().isInstant();
    }

    /** O 1.7.10 só sabe quem jogou a poção, e não separa dele a entidade que levou o efeito até o alvo. */
    default void applyInstantenousEffect(Entity direct, Entity thrower, EntityLivingBase target, int amplifier,
        double strength) {
        self().affectEntity(thrower instanceof EntityLivingBase living ? living : null, target, amplifier, strength);
    }

    /** Chamado a cada tick em que {@link #shouldApplyEffectTickThisTick} diz que sim. */
    default boolean applyEffectTick(EntityLivingBase target, int amplifier) {
        self().performEffect(target, amplifier);
        return true;
    }

    default boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return self().isReady(duration, amplifier);
    }

    default boolean isBeneficial() {
        return getCategory() == MobEffectCategory.BENEFICIAL;
    }

    default MobEffectCategory getCategory() {
        return self().badEffect() ? MobEffectCategory.HARMFUL : MobEffectCategory.BENEFICIAL;
    }

    // Os dois campos só têm leitor no cliente; o mixin responde nos dois lados.

    default boolean badEffect() {
        throw new AssertionError();
    }

    default Map<IAttribute, net.minecraft.entity.ai.attributes.AttributeModifier> attributeModifiers() {
        throw new AssertionError();
    }

    default int getColor() {
        return self().getLiquidColor();
    }

    default String getDescriptionId() {
        return self().getName();
    }

    default Component getDisplayName() {
        return Component.translatable(getDescriptionId());
    }

    default void createModifiers(int amplifier, BiConsumer<Holder<IAttribute>, AttributeModifier> output) {
        ResourceLocation id = BuiltInRegistries.MOB_EFFECT.getKey(self());
        attributeModifiers().forEach(
            (attribute, modifier) -> output.accept(
                BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute),
                new AttributeModifier(
                    new ResourceLocation(id.getResourceDomain(), "effect." + id.getResourcePath()),
                    self().func_111183_a(amplifier, modifier),
                    AttributeModifier.Operation.byId(modifier.getOperation()))));
    }
}
