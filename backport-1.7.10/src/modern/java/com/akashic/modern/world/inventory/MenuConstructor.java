package com.akashic.modern.world.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;

@FunctionalInterface
public interface MenuConstructor {

    /** @return {@code null} se o jogador não puder abrir */
    Container createMenu(int id, InventoryPlayer inventory, EntityPlayer player);
}
