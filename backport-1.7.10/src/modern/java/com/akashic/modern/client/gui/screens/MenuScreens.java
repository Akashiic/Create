package com.akashic.modern.client.gui.screens;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.client.gui.screens.inventory.ContainerScreen;
import com.akashic.modern.client.gui.screens.inventory.DispenserScreen;
import com.akashic.modern.client.gui.screens.inventory.LecternScreen;
import com.akashic.modern.client.gui.screens.inventory.MenuAccess;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.inventory.ChestMenu;
import com.akashic.modern.world.inventory.MenuType;

/** Que tela mostra cada tipo de menu. */
public final class MenuScreens {

    private static final Logger LOGGER = LogManager.getLogger("Create");
    private static final Map<MenuType<?>, ScreenConstructor<?, ?>> SCREENS = new HashMap<>();
    static {
        for (MenuType<ChestMenu> chest : List.of(
            MenuType.GENERIC_9x1,
            MenuType.GENERIC_9x2,
            MenuType.GENERIC_9x3,
            MenuType.GENERIC_9x4,
            MenuType.GENERIC_9x5,
            MenuType.GENERIC_9x6)) register(chest, ContainerScreen::new);
        register(MenuType.GENERIC_3x3, DispenserScreen::new);
        register(MenuType.LECTERN, LecternScreen::new);
    }

    private MenuScreens() {}

    public static <M extends Container, U extends GuiScreen & MenuAccess<M>> void register(MenuType<? extends M> type,
        ScreenConstructor<M, U> constructor) {
        if (SCREENS.putIfAbsent(type, constructor) != null) throw new IllegalStateException("Tela repetida: " + type);
    }

    /** Cria o menu do lado do cliente e mostra a tela dele. */
    public static void open(ResourceLocation name, Minecraft minecraft, int id, Component title,
        RegistryFriendlyByteBuf extra) {
        MenuType<?> type = MenuType.byName(name);
        if (type == null || !SCREENS.containsKey(type)) {
            LOGGER.error("O servidor abriu um menu sem tela: {}", name);
            return;
        }
        open(type, minecraft, id, title, extra);
    }

    @SuppressWarnings("unchecked")
    private static <M extends Container, U extends GuiScreen & MenuAccess<M>> void open(MenuType<M> type,
        Minecraft minecraft, int id, Component title, RegistryFriendlyByteBuf extra) {
        M menu = type.create(id, minecraft.thePlayer.inventory, extra);
        if (menu == null) return;
        GuiScreen screen = ((ScreenConstructor<M, U>) SCREENS.get(type)).create(menu, minecraft.thePlayer.inventory, title);
        minecraft.thePlayer.openContainer = menu;
        menu.windowId = id;
        minecraft.displayGuiScreen(screen);
    }

    @FunctionalInterface
    public interface ScreenConstructor<M extends Container, U extends GuiScreen & MenuAccess<M>> {

        U create(M menu, InventoryPlayer inventory, Component title);
    }
}
