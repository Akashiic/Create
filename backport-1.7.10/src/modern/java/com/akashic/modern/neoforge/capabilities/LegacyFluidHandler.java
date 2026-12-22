package com.akashic.modern.neoforge.capabilities;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidTankInfo;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandler;

/** Lado de um tanque do Forge 1.7.10 visto pela interface moderna. */
final class LegacyFluidHandler implements IFluidHandler {

    private static final FluidTankInfo[] NONE = {};

    private final net.minecraftforge.fluids.IFluidHandler tank;
    private final ForgeDirection side;

    LegacyFluidHandler(net.minecraftforge.fluids.IFluidHandler tank, ForgeDirection side) {
        this.tank = tank;
        this.side = side;
    }

    private FluidTankInfo[] info() {
        // Vários mods devolvem null nos lados em que não há tanque.
        FluidTankInfo[] info = tank.getTankInfo(side);
        return info == null ? NONE : info;
    }

    private FluidTankInfo info(int index) {
        FluidTankInfo[] info = info();
        return index >= 0 && index < info.length ? info[index] : null;
    }

    @Override
    public int getTanks() {
        return info().length;
    }

    @Override
    public FluidStack getFluidInTank(int index) {
        FluidTankInfo info = info(index);
        return info == null ? FluidStack.EMPTY : FluidStack.of(info.fluid);
    }

    @Override
    public int getTankCapacity(int index) {
        FluidTankInfo info = info(index);
        return info == null ? 0 : info.capacity;
    }

    @Override
    public boolean isFluidValid(int index, FluidStack stack) {
        return !stack.isEmpty() && tank.canFill(side, stack.getFluid());
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !tank.canFill(side, resource.getFluid())) return 0;
        return tank.fill(side, resource.toLegacy(), action.execute());
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !tank.canDrain(side, resource.getFluid())) return FluidStack.EMPTY;
        return FluidStack.of(tank.drain(side, resource.toLegacy(), action.execute()));
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return maxDrain <= 0 ? FluidStack.EMPTY : FluidStack.of(tank.drain(side, maxDrain, action.execute()));
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof LegacyFluidHandler h && h.tank == tank && h.side == side;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(tank) * 31 + side.ordinal();
    }
}
