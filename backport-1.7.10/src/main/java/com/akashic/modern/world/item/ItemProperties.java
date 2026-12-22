package com.akashic.modern.world.item;

import net.minecraft.item.Item;

/** Propriedades fixas do item, com os nomes do jogo moderno. */
public class ItemProperties {

    int maxStackSize = 64;
    int maxDamage;
    Rarity rarity = Rarity.COMMON;
    boolean fireResistant;
    boolean noRepair;
    Item craftRemainder;

    public ItemProperties stacksTo(int v) {
        maxStackSize = v;
        return this;
    }

    public ItemProperties durability(int v) {
        maxDamage = v;
        maxStackSize = 1;
        return this;
    }

    public ItemProperties rarity(Rarity v) {
        rarity = v;
        return this;
    }

    public ItemProperties fireResistant() {
        fireResistant = true;
        return this;
    }

    public ItemProperties setNoRepair() {
        noRepair = true;
        return this;
    }

    public ItemProperties craftRemainder(Item v) {
        craftRemainder = v;
        return this;
    }

    public boolean isFireResistant() {
        return fireResistant;
    }

    /** Aplica ao item o que o 1.7.10 guarda nele mesmo. */
    void apply(Item item) {
        item.setMaxStackSize(maxStackSize);
        if (maxDamage > 0) item.setMaxDamage(maxDamage);
        if (noRepair) item.setNoRepair();
        if (craftRemainder != null) item.setContainerItem(craftRemainder);
    }
}
