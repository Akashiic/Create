package com.akashic.modern.client.gui.screens.inventory;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.network.chat.Component;

/** Tela de baú, de uma a seis linhas. */
public class ContainerScreen extends AbstractContainerScreen<Container> {

    private static final ResourceLocation BACKGROUND = new ResourceLocation("textures/gui/container/generic_54.png");

    private final int rows;

    public ContainerScreen(Container menu, InventoryPlayer inventory, Component title) {
        super(menu, inventory, title);
        rows = (menu.inventorySlots.size() - 36) / 9;
        imageHeight = 114 + rows * 18;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int top = rows * 18 + 17;
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, top);
        graphics.blit(BACKGROUND, leftPos, topPos + top, 0, 126, imageWidth, 96);
    }
}
