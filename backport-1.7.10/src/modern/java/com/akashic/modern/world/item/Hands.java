package com.akashic.modern.world.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** Acesso à segunda mão. O port instala o Backhand; sem ele, a segunda mão está sempre vazia. */
public interface Hands {

    ItemStack getOffhand(EntityPlayer player);

    void setOffhand(EntityPlayer player, ItemStack stack);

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
