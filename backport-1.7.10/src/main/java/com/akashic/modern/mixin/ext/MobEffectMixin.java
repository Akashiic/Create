package com.akashic.modern.mixin.ext;

import java.util.Map;

import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.potion.Potion;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.MobEffectExt;

/** Acrescenta {@link MobEffectExt} à classe do jogo. */
@Mixin(Potion.class)
public abstract class MobEffectMixin implements MobEffectExt {

    @Shadow
    @Final
    private boolean isBadEffect;

    @Shadow
    @Final
    private Map field_111188_I;

    @Override
    public boolean badEffect() {
        return isBadEffect;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<IAttribute, AttributeModifier> attributeModifiers() {
        return field_111188_I;
    }
}
