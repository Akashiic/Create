package com.akashic.modern.neoforge.client;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.lwjgl.opengl.GL11;

import com.akashic.modern.client.gui.GuiGraphics;

/** Os desenhos extras de cada item, chamados depois do número de itens e da barra de desgaste. */
public final class ItemDecoratorHandler {

    private static final Map<Item, List<IItemDecorator>> DECORATORS = new IdentityHashMap<>();

    private ItemDecoratorHandler() {}

    public static void register(Item item, IItemDecorator decorator) {
        DECORATORS.computeIfAbsent(item, i -> new ArrayList<>())
            .add(decorator);
    }

    /** Desenha o que houver para a pilha, com o canto do item em {@code x}, {@code y}. */
    public static void render(FontRenderer font, ItemStack stack, int x, int y) {
        if (stack == null) return;
        List<IItemDecorator> decorators = DECORATORS.get(stack.getItem());
        if (decorators == null) return;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT);
        GuiGraphics graphics = new GuiGraphics(Minecraft.getMinecraft());
        for (IItemDecorator decorator : decorators) decorator.render(graphics, font, stack, x, y);
        graphics.flush();
        GL11.glPopAttrib();
    }
}
