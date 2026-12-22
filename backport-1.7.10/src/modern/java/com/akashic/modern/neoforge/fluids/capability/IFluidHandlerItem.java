package com.akashic.modern.neoforge.fluids.capability;

import net.minecraft.item.ItemStack;

public interface IFluidHandlerItem extends IFluidHandler {

    /** Item que sobra depois das operações: um balde cheio que foi esvaziado vira balde vazio. */
    ItemStack getContainer();
}
