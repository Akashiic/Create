package com.akashic.modern.client.gui;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.neoforge.client.IItemDecorator;

/** Enfeites registrados para aparecer sobre certos itens, nas telas do port e nas do 1.7.10. */
public final class ItemDecorations {

    private static final Map<Item, List<IItemDecorator>> DECORATORS = new IdentityHashMap<>();

    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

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

    /**
     * Para a hora em que o 1.7.10 desenha a quantidade de um item. Mantém o deslocamento e o tamanho que a tela dele
     * tiver ligado.
     */
    public static void renderLegacy(FontRenderer font, ItemStack stack, int x, int y) {
        MATRIX.clear();
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, MATRIX);
        // Há mods que desenham a quantidade no mundo, em perspectiva. Lá não há tela onde pôr o enfeite.
        if (MATRIX.get(15) == 0) return;
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MATRIX);
        GuiGraphics graphics = GuiFrame.begin();
        graphics.pose()
            .pushPose();
        graphics.pose()
            .translate(MATRIX.get(12), MATRIX.get(13), 0);
        graphics.pose()
            .scale(MATRIX.get(0), MATRIX.get(5), 1);
        try {
            render(graphics, font, stack, x, y);
        } finally {
            graphics.flush();
            graphics.pose()
                .popPose();
            GuiFrame.end();
        }
    }
}
