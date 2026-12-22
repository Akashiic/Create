package com.akashic.modern.world;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;

import com.akashic.modern.network.chat.Component;

/** Quem sabe abrir uma tela com inventário. */
public interface MenuProvider {

    Component getDisplayName();

    Container createMenu(int id, InventoryPlayer inventory, EntityPlayer player);
}
