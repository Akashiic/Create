package com.akashic.modern.neoforge.client.event;

import net.minecraft.item.Item;

import com.akashic.modern.client.gui.ItemDecorations;
import com.akashic.modern.neoforge.client.IItemDecorator;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.world.level.ItemLike;

/** A hora de um mod registrar enfeites sobre itens. */
public class RegisterItemDecorationsEvent extends Event implements IModBusEvent {

    public void register(ItemLike item, IItemDecorator decorator) {
        ItemDecorations.register(item.asItem(), decorator);
    }

    public void register(Item item, IItemDecorator decorator) {
        ItemDecorations.register(item, decorator);
    }
}
