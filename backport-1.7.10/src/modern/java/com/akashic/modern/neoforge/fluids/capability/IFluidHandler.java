package com.akashic.modern.neoforge.fluids.capability;

import com.akashic.modern.neoforge.fluids.FluidStack;

/** Tanque visto por canos e máquinas. */
public interface IFluidHandler {

    enum FluidAction {

        EXECUTE,
        SIMULATE;

        public boolean execute() {
            return this == EXECUTE;
        }

        public boolean simulate() {
            return this == SIMULATE;
        }
    }

    int getTanks();

    /** Não altere o fluido devolvido. */
    FluidStack getFluidInTank(int tank);

    int getTankCapacity(int tank);

    boolean isFluidValid(int tank, FluidStack stack);

    /** @return quanto entrou */
    int fill(FluidStack resource, FluidAction action);

    FluidStack drain(FluidStack resource, FluidAction action);

    FluidStack drain(int maxDrain, FluidAction action);
}
