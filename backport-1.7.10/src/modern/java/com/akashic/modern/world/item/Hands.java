package com.akashic.modern.world.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.InteractionHand;

/** Acesso à segunda mão. O port instala o Backhand; sem ele, a segunda mão está sempre vazia. */
public interface Hands {

    ItemStack getOffhand(EntityPlayer player);

    void setOffhand(EntityPlayer player, ItemStack stack);

    default void swingOffhand(EntityPlayer player) {}

    /** Mão que está usando {@code stack}. O Backhand chama os métodos do item com a pilha da segunda mão. */
    static InteractionHand using(EntityPlayer player, ItemStack stack) {
        return stack != null && stack != player.getCurrentEquippedItem() && stack == get().getOffhand(player)
            ? InteractionHand.OFF_HAND
            : InteractionHand.MAIN_HAND;
    }

    static Hands get() {
        return Holder.instance;
    }

    static void install(Hands hands) {
        Holder.instance = hands;
    }

    final class Holder {

        private static volatile Hands instance = new Hands() {

            @Override
            public ItemStack getOffhand(EntityPlayer player) {
                return null;
            }

            @Override
            public void setOffhand(EntityPlayer player, ItemStack stack) {}
        };

        private Holder() {}
    }
}
