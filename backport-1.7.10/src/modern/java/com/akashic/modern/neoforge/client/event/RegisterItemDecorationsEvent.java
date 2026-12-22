package com.akashic.modern.neoforge.client.event;

import net.minecraft.item.Item;

import com.akashic.modern.neoforge.client.IItemDecorator;
import com.akashic.modern.neoforge.client.ItemDecoratorHandler;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.world.level.ItemLike;

/** Hora de registrar os desenhos extras sobre os itens nas telas. */
public class RegisterItemDecorationsEvent extends Event implements IModBusEvent {

    public void register(ItemLike item, IItemDecorator decorator) {
        register(item.asItem(), decorator);
    }

    public void register(Item item, IItemDecorator decorator) {
        ItemDecoratorHandler.register(item, decorator);
    }
}
