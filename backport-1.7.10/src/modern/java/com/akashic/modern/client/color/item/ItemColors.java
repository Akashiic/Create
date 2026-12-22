package com.akashic.modern.client.color.item;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Cores aplicadas às faces de item com "tintindex". */
public final class ItemColors {

    public static final ItemColors INSTANCE = new ItemColors();

    private final Map<Item, ItemColor> colors = new IdentityHashMap<>();

    private ItemColors() {}

    public void register(ItemColor color, Item... items) {
        for (Item item : items) colors.put(item, color);
    }

    public int getColor(ItemStack stack, int tintIndex) {
        ItemColor color = colors.get(stack.getItem());
        return color != null ? color.getColor(stack, tintIndex) : stack.getItem()
            .getColorFromItemStack(stack, tintIndex);
    }
}
