package com.akashic.modern.world.item;

import java.util.Random;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.common.util.TriState;

/** Item que troca as migalhas e o som de quem o está usando. */
public interface UseEffects {

    /** Se os efeitos saem neste tique. {@code DEFAULT} segue o ritmo do jogo. */
    default TriState useEffectsNow(ItemStack stack, EntityLivingBase entity) {
        return TriState.DEFAULT;
    }

    /** @return {@code true} se o item já fez os efeitos dele e os do jogo não devem sair */
    boolean triggerUseEffects(ItemStack stack, EntityLivingBase entity, int count, Random random);
}
