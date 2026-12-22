package com.akashic.modern.compat.nei;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.client.gui.screens.inventory.AbstractContainerScreen;
import com.akashic.modern.network.chat.Component;

import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.guihook.IContainerTooltipHandler;

/**
 * O NEI desenha ele mesmo a dica dos itens em toda tela com inventário. Nas nossas quem desenha é a própria tela, porque várias
 * do Create acrescentam linhas, e o NEI só fornece o texto.
 */
public final class NeiTooltips implements IContainerTooltipHandler {

    private NeiTooltips() {}

    public static void init() {
        GuiContainerManager.addTooltipHandler(new NeiTooltips());
        AbstractContainerScreen.setTooltipLines(NeiTooltips::lines);
    }

    private static List<Component> lines(GuiContainer screen, ItemStack stack) {
        List<String> lines = GuiContainerManager.itemDisplayNameMultiline(stack, screen, true);
        GuiContainerManager.applyItemCountDetails(lines, stack);
        GuiContainerManager manager = GuiContainerManager.getManager(screen);
        if (manager != null) {
            Minecraft minecraft = Minecraft.getMinecraft();
            int x = (int) (minecraft.mouseHandler()
                .xpos() * screen.width / minecraft.displayWidth);
            int y = (int) (minecraft.mouseHandler()
                .ypos() * screen.height / minecraft.displayHeight);
            for (IContainerTooltipHandler handler : manager.instanceTooltipHandlers)
                if (!(handler instanceof NeiTooltips)) lines = handler.handleItemTooltip(screen, stack, x, y, lines);
        }
        return lines.stream()
            .map(line -> (Component) Component.literal(line))
            .collect(Collectors.toCollection(ArrayList::new));
    }

    /** Sem linhas o NEI não desenha nada, e o resto dele, como o item ampliado, continua igual. */
    @Override
    public List<String> handleItemTooltip(GuiContainer screen, ItemStack stack, int mouseX, int mouseY, List<String> lines) {
        return screen instanceof AbstractContainerScreen<?> ours && ours.getSlotUnderMouse() != null ? new ArrayList<>() : lines;
    }
}
