package com.akashic.modern.neoforge.client.extensions.common;

import net.minecraft.item.Item;

import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** A hora de um mod dizer como os itens e fluidos dele são desenhados, sem mexer nas classes deles. */
public class RegisterClientExtensionsEvent extends Event implements IModBusEvent {

    public void registerItem(IClientItemExtensions extensions, Item... items) {
        for (Item item : items) if (isItemRegistered(item))
            throw new IllegalStateException("O desenho do item já foi registrado: " + item.getUnlocalizedName());
        IClientItemExtensions.register(extensions, items);
    }

    public void registerFluidType(IClientFluidTypeExtensions extensions, FluidType... types) {
        for (FluidType type : types) {
            if (isFluidTypeRegistered(type)) throw new IllegalStateException("A aparência do fluido já foi registrada: " + type);
            type.setRenderProperties(extensions);
        }
    }

    public boolean isItemRegistered(Item item) {
        return IClientItemExtensions.of(item) != IClientItemExtensions.DEFAULT;
    }

    public boolean isFluidTypeRegistered(FluidType type) {
        return IClientFluidTypeExtensions.of(type) != IClientFluidTypeExtensions.DEFAULT;
    }
}
