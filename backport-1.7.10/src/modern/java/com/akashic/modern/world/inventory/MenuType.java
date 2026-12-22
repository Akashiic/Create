package com.akashic.modern.world.inventory;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;

/** Tipo de menu. O servidor manda o número dele no registro, e o cliente cria o seu lado com {@link #create}. */
public class MenuType<T extends Container> {

    private final Factory<T> factory;

    public MenuType(MenuSupplier<T> constructor) {
        this((Factory<T>) (id, inventory, extra) -> constructor.create(id, inventory));
    }

    public MenuType(Factory<T> factory) {
        this.factory = factory;
    }

    public T create(int id, InventoryPlayer inventory) {
        return create(id, inventory, null);
    }

    /** @param extra o que o servidor escreveu ao abrir */
    public T create(int id, InventoryPlayer inventory, RegistryFriendlyByteBuf extra) {
        return factory.create(id, inventory, extra);
    }

    @Override
    public String toString() {
        return "MenuType[" + BuiltInRegistries.MENU.getKey(this) + "]";
    }

    @FunctionalInterface
    public interface MenuSupplier<T extends Container> {

        T create(int id, InventoryPlayer inventory);
    }

    @FunctionalInterface
    public interface Factory<T extends Container> {

        T create(int id, InventoryPlayer inventory, RegistryFriendlyByteBuf extra);
    }
}
