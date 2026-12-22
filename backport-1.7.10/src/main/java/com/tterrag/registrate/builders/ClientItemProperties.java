package com.tterrag.registrate.builders;

import java.util.function.Supplier;

import net.minecraft.item.Item;

import com.akashic.modern.client.color.item.ItemColor;
import com.akashic.modern.client.color.item.ItemColors;

/** Parte da declaração de itens que só pode ser carregada no cliente. */
final class ClientItemProperties {

    private ClientItemProperties() {}

    static void setColor(Item item, Supplier<Supplier<ItemColor>> color) {
        ItemColors.INSTANCE.register(
            color.get()
                .get(),
            item);
    }
}
