package com.akashic.modern.neoforge.fluids;

import com.akashic.modern.neoforge.fluids.capability.IFluidHandler.FluidAction;

public interface IFluidTank {

    FluidStack getFluid();

    int getFluidAmount();

    int getCapacity();

    boolean isFluidValid(FluidStack stack);

    int fill(FluidStack resource, FluidAction action);

    FluidStack drain(int maxDrain, FluidAction action);

    FluidStack drain(FluidStack resource, FluidAction action);
}
