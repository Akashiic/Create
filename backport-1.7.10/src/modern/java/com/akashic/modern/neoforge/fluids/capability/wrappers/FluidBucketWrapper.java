package com.akashic.modern.neoforge.fluids.capability.wrappers;

import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.capabilities.LegacyFluidItem;
import com.akashic.modern.neoforge.fluids.FluidStack;

/** O tanque de um balde comum ou de leite: cheio ou vazio, sempre com um balde inteiro. */
public class FluidBucketWrapper extends LegacyFluidItem.Swapped {

    public FluidBucketWrapper(ItemStack container) {
        super(container);
    }

    public FluidStack getFluid() {
        return getFluidInTank(0);
    }
}
