package com.akashic.modern.client.gui;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.client.IItemDecorator;

/** Enfeites registrados para aparecer sobre certos itens, nas telas do port e nas do 1.7.10. */
public final class ItemDecorations {

    private static final Map<Item, List<IItemDecorator>> DECORATORS = new IdentityHashMap<>();

    private ItemDecorations() {}

    public static void register(Item item, IItemDecorator decorator) {
        DECORATORS.computeIfAbsent(item, i -> new ArrayList<>())
            .add(decorator);
    }

    public static boolean has(ItemStack stack) {
        return stack != null && DECORATORS.containsKey(stack.getItem());
    }

    static void render(GuiGraphics graphics, FontRenderer font, ItemStack stack, int x, int y) {
        for (IItemDecorator decorator : DECORATORS.getOrDefault(stack.getItem(), List.of()))
            decorator.render(graphics, font, stack, x, y);
    }

    /** Para a hora em que o 1.7.10 desenha a quantidade de um item. */
    public static void renderLegacy(FontRenderer font, ItemStack stack, int x, int y) {
        GuiGraphics graphics = GuiFrame.begin();
        graphics.pose()
            .pushPose();
        render(graphics, font, stack, x, y);
        graphics.pose()
            .popPose();
        GuiFrame.end();
    }
}
