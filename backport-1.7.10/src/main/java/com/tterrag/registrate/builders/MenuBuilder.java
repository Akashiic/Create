package com.tterrag.registrate.builders;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;

import com.akashic.modern.client.gui.screens.inventory.MenuAccess;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.common.extensions.IMenuTypeExtension;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.inventory.MenuType;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.MenuEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullSupplier;

import cpw.mods.fml.common.FMLCommonHandler;

/** Declara um menu e a tela que o mostra. */
public class MenuBuilder<T extends Container, S extends GuiScreen & MenuAccess<T>, P>
    extends AbstractBuilder<MenuType<?>, MenuType<T>, P, MenuBuilder<T, S, P>> {

    @FunctionalInterface
    public interface MenuFactory<T extends Container> {

        T create(MenuType<T> type, int windowId, InventoryPlayer inventory);
    }

    /** Cria o lado do cliente; {@code buffer} traz o que o servidor mandou ao abrir. */
    @FunctionalInterface
    public interface ForgeMenuFactory<T extends Container> {

        T create(MenuType<T> type, int windowId, InventoryPlayer inventory, RegistryFriendlyByteBuf buffer);
    }

    @FunctionalInterface
    public interface ScreenFactory<M extends Container, S extends GuiScreen & MenuAccess<M>> {

        S create(M menu, InventoryPlayer inventory, Component displayName);
    }

    private final ForgeMenuFactory<T> factory;

    public MenuBuilder(AbstractRegistrate<?> owner, P parent, String name, BuilderCallback callback,
        ForgeMenuFactory<T> factory, NonNullSupplier<ScreenFactory<T, S>> screenFactory) {
        super(owner, parent, name, callback, Registries.MENU);
        this.factory = factory;
        // As telas só existem no cliente.
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient()) onRegister(type -> ClientMenuProperties.setScreen(type, screenFactory));
    }

    @Override
    protected MenuType<T> createEntry() {
        NonNullSupplier<MenuType<T>> self = asSupplier();
        return IMenuTypeExtension.create((id, inventory, buffer) -> factory.create(self.get(), id, inventory, buffer));
    }

    @Override
    protected RegistryEntry<MenuType<?>, MenuType<T>> createEntryWrapper(
        DeferredHolder<MenuType<?>, MenuType<T>> delegate) {
        return new MenuEntry<>(getOwner(), delegate.getKey());
    }

    @Override
    public MenuEntry<T> register() {
        return (MenuEntry<T>) super.register();
    }
}
