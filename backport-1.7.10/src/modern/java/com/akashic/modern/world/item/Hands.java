package com.akashic.modern.world.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.InteractionHand;

/** Acesso à segunda mão. O port instala o Backhand; sem ele, a segunda mão está sempre vazia. */
public interface Hands {

    ItemStack getOffhand(EntityPlayer player);

    /** O item da mão principal, mesmo enquanto a segunda está agindo no lugar dela. */
    default ItemStack getMainHand(EntityPlayer player) {
        return player.getCurrentEquippedItem();
    }

    void setOffhand(EntityPlayer player, ItemStack stack);

    default void swingOffhand(EntityPlayer player) {}

    /** Se a segunda mão está agindo agora no lugar da principal, como o Backhand faz durante o uso dela. */
    default boolean usingOffhand(EntityPlayer player) {
        return false;
    }

    /** Mão que está agindo agora. */
    static InteractionHand acting(EntityPlayer player) {
        return get().usingOffhand(player) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    /** Mão que está usando {@code stack}. O Backhand chama os métodos do item com a pilha da segunda mão. */
    static InteractionHand using(EntityPlayer player, ItemStack stack) {
        return stack != null && stack != get().getMainHand(player) && stack == get().getOffhand(player)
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
