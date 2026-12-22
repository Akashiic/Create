package com.akashic.modern.world;

import net.minecraft.inventory.Container;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.inventory.MenuConstructor;

/** Quem sabe abrir uma tela com inventário. */
public interface MenuProvider extends MenuConstructor {

    Component getDisplayName();

    /** Escreve o que o cliente precisa para criar o lado dele do menu. */
    default void writeClientSideData(Container menu, RegistryFriendlyByteBuf buffer) {}
}
