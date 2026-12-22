package com.akashic.modern.world.effect;

import net.minecraft.util.EnumChatFormatting;

/** Se um efeito ajuda ou atrapalha; decide a cor dele nas dicas. */
public enum MobEffectCategory {

    BENEFICIAL(EnumChatFormatting.BLUE),
    HARMFUL(EnumChatFormatting.RED),
    NEUTRAL(EnumChatFormatting.BLUE);

    private final EnumChatFormatting tooltipFormatting;

    MobEffectCategory(EnumChatFormatting tooltipFormatting) {
        this.tooltipFormatting = tooltipFormatting;
    }

    public EnumChatFormatting getTooltipFormatting() {
        return tooltipFormatting;
    }
}
