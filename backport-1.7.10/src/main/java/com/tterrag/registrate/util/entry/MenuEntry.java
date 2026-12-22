package com.tterrag.registrate.util.entry;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;

import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.inventory.MenuType;
import com.tterrag.registrate.AbstractRegistrate;

public class MenuEntry<T extends Container> extends RegistryEntry<MenuType<?>, MenuType<T>> {

    public MenuEntry(AbstractRegistrate<?> owner, ResourceKey<MenuType<?>> key) {
        super(owner, key);
    }

    public T create(int windowId, InventoryPlayer inventory) {
        return get().create(windowId, inventory);
    }
}
