package com.akashic.modern.world;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;

import com.akashic.modern.network.chat.Component;

public record SimpleMenuProvider(MenuConstructor constructor, Component title) implements MenuProvider {

    @FunctionalInterface
    public interface MenuConstructor {

        Container createMenu(int id, InventoryPlayer inventory, EntityPlayer player);
    }

    @Override
    public Component getDisplayName() {
        return title;
    }

    @Override
    public Container createMenu(int id, InventoryPlayer inventory, EntityPlayer player) {
        return constructor.createMenu(id, inventory, player);
    }
}
