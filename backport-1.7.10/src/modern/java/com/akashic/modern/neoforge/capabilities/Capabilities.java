package com.akashic.modern.neoforge.capabilities;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandler;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandlerItem;
import com.akashic.modern.neoforge.items.IItemHandler;

/** Capacidades que todos os mods conhecem. */
public final class Capabilities {

    private Capabilities() {}

    private static ResourceLocation name(String path) {
        return new ResourceLocation("neoforge", path);
    }

    public static final class ItemHandler {

        public static final BlockCapability<IItemHandler, Direction> BLOCK = BlockCapability
            .createSided(name("item_handler"), IItemHandler.class);
        public static final EntityCapability<IItemHandler, Void> ENTITY = EntityCapability
            .createVoid(name("item_handler"), IItemHandler.class);
        /** Só o que canos e funis podem usar: exclui, por exemplo, a armadura de um cavalo. */
        public static final EntityCapability<IItemHandler, Direction> ENTITY_AUTOMATION = EntityCapability
            .createSided(name("item_handler_automation"), IItemHandler.class);
        public static final ItemCapability<IItemHandler, Void> ITEM = ItemCapability
            .createVoid(name("item_handler"), IItemHandler.class);

        private ItemHandler() {}
    }

    public static final class FluidHandler {

        public static final BlockCapability<IFluidHandler, Direction> BLOCK = BlockCapability
            .createSided(name("fluid_handler"), IFluidHandler.class);
        public static final EntityCapability<IFluidHandler, Direction> ENTITY = EntityCapability
            .createSided(name("fluid_handler"), IFluidHandler.class);
        public static final ItemCapability<IFluidHandlerItem, Void> ITEM = ItemCapability
            .createVoid(name("fluid_handler"), IFluidHandlerItem.class);

        private FluidHandler() {}
    }
}
