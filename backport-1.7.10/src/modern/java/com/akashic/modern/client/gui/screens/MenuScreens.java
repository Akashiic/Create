package com.akashic.modern.client.gui.screens;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;

import com.akashic.modern.client.gui.screens.inventory.MenuAccess;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.inventory.MenuType;

/** Qual tela mostra cada tipo de menu. */
public final class MenuScreens {

    @FunctionalInterface
    public interface ScreenConstructor<M extends Container, S extends GuiScreen & MenuAccess<M>> {

        S create(M menu, InventoryPlayer inventory, Component title);
    }

    private static final Map<MenuType<?>, ScreenConstructor<?, ?>> SCREENS = new IdentityHashMap<>();

    private MenuScreens() {}

    public static <M extends Container, S extends GuiScreen & MenuAccess<M>> void register(MenuType<? extends M> type,
        ScreenConstructor<M, S> constructor) {
        if (SCREENS.putIfAbsent(type, constructor) != null)
            throw new IllegalStateException("O menu já tem uma tela: " + type);
    }

    /** @return a tela pronta para ser aberta, ou {@code null} se o menu não tem nenhuma */
    @SuppressWarnings("unchecked")
    public static <M extends Container> GuiScreen create(MenuType<M> type, M menu, InventoryPlayer inventory,
        Component title) {
        ScreenConstructor<M, ?> constructor = (ScreenConstructor<M, ?>) SCREENS.get(type);
        return constructor == null ? null : constructor.create(menu, inventory, title);
    }
}
