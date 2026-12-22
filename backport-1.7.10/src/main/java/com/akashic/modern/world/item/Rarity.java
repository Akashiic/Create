package com.akashic.modern.world.item;

import net.minecraft.item.EnumRarity;
import net.minecraft.util.EnumChatFormatting;

public enum Rarity {

    COMMON(EnumRarity.common),
    UNCOMMON(EnumRarity.uncommon),
    RARE(EnumRarity.rare),
    EPIC(EnumRarity.epic);

    private final EnumRarity legacy;

    Rarity(EnumRarity legacy) {
        this.legacy = legacy;
    }

    public EnumChatFormatting color() {
        return legacy.rarityColor;
    }

    public EnumRarity toLegacy() {
        return legacy;
    }
}
