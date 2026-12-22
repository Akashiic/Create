package com.akashic.modern.world.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.world.entity.ai.attributes.AttributeModifier;
import com.akashic.modern.world.entity.ai.attributes.Attributes;

/** Liga o alcance da mão, que no 1.7.10 é um número fixo de cada lado, ao atributo do jogo moderno. */
public final class PlayerRange {

    public static final AttributeModifier CREATIVE = new AttributeModifier(
        new ResourceLocation("creative_mode_block_range"),
        0.5,
        AttributeModifier.Operation.ADD_VALUE);

    private static final double SURVIVAL = 4.5;

    private PlayerRange() {}

    /**
     * Quanto somar ao alcance do 1.7.10. É só a diferença para o normal, para que a mudança de outro mod continue
     * valendo.
     */
    public static double extra(EntityPlayer player) {
        double normal = SURVIVAL + (player.capabilities.isCreativeMode ? CREATIVE.amount() : 0);
        return player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) - normal;
    }
}
