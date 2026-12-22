package com.akashic.modern.client.gui.screens.inventory;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.inventory.DispenserMenu;

/** Tela de três por três. */
public class DispenserScreen extends AbstractContainerScreen<DispenserMenu> {

    private static final ResourceLocation BACKGROUND = new ResourceLocation("textures/gui/container/dispenser.png");

    public DispenserScreen(DispenserMenu menu, InventoryPlayer inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }
}
