// Escrito à mão: no original um mixin em LivingEntity procura esta interface; no port quem a chama é a UseEffects da camada.
package com.simibubi.create.foundation.item;

import net.createmod.catnip.data.TriState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.UseEffects;

public interface CustomUseEffectsItem extends UseEffects {

    /** Se os efeitos saem neste tique. {@link TriState#DEFAULT} segue o ritmo do jogo. */
    default TriState shouldTriggerUseEffects(ItemStack stack, EntityLivingBase entity) {
        return TriState.DEFAULT;
    }

    @Override
    default com.akashic.modern.neoforge.common.util.TriState useEffectsNow(ItemStack stack, EntityLivingBase entity) {
        return switch (shouldTriggerUseEffects(stack, entity)) {
            case TRUE -> com.akashic.modern.neoforge.common.util.TriState.TRUE;
            case FALSE -> com.akashic.modern.neoforge.common.util.TriState.FALSE;
            case DEFAULT -> com.akashic.modern.neoforge.common.util.TriState.DEFAULT;
        };
    }
}
