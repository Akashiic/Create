package com.akashic.modern.world;

import java.util.OptionalInt;
import java.util.function.Consumer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;

/** O que o jogador faz e depende da rede ou da interface do port, que registram a implementação. */
public interface PlayerActions {

    void displayClientMessage(EntityPlayer player, Component message, boolean actionBar);

    /** @return o número da janela aberta, se abriu */
    OptionalInt openMenu(EntityPlayerMP player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extra);

    default double blockReach(EntityPlayer player) {
        return player.capabilities.isCreativeMode ? 5 : 4.5;
    }

    static PlayerActions get() {
        return Holder.instance;
    }

    static void install(PlayerActions actions) {
        Holder.instance = actions;
    }

    final class Holder {

        private static volatile PlayerActions instance = new PlayerActions() {

            @Override
            public void displayClientMessage(EntityPlayer player, Component message, boolean actionBar) {
                player.addChatMessage(message.toChat());
            }

            @Override
            public OptionalInt openMenu(EntityPlayerMP player, MenuProvider provider,
                Consumer<RegistryFriendlyByteBuf> extra) {
                throw new IllegalStateException("As telas do port ainda não foram ligadas");
            }
        };

        private Holder() {}
    }
}
