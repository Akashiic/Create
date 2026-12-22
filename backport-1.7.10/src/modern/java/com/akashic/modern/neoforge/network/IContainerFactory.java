package com.akashic.modern.neoforge.network;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.world.inventory.MenuType;

/** Cria o lado do cliente de um menu, com o que o servidor mandou ao abrir. */
@FunctionalInterface
public interface IContainerFactory<T extends Container> extends MenuType.Factory<T> {

    @Override
    T create(int id, InventoryPlayer inventory, RegistryFriendlyByteBuf extra);
}
