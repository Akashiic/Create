package com.tterrag.registrate.builders;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.inventory.Container;

import com.akashic.modern.client.gui.screens.MenuScreens;
import com.akashic.modern.client.gui.screens.inventory.MenuAccess;
import com.akashic.modern.world.inventory.MenuType;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

/** Parte da declaração de menus que só pode ser carregada no cliente. */
final class ClientMenuProperties {

    private ClientMenuProperties() {}

    static <T extends Container, S extends GuiScreen & MenuAccess<T>> void setScreen(MenuType<T> type,
        NonNullSupplier<MenuBuilder.ScreenFactory<T, S>> screen) {
        MenuScreens.<T, S>register(
            type,
            (menu, inventory, title) -> screen.get()
                .create(menu, inventory, title));
    }
}
