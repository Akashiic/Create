package com.akashic.modern.neoforge.capabilities;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandler.FluidAction;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;

/** Entidade do port que os canos e tanques do 1.7.10 devem enxergar como tanque: as que registram a capacidade. */
public interface LegacyTankAccess extends IFluidHandler {

    private com.akashic.modern.neoforge.fluids.capability.IFluidHandler port$tank(ForgeDirection side) {
        ModernBlockEntity self = (ModernBlockEntity) this;
        return self.getLevel() == null ? null
            : Capabilities.FluidHandler.BLOCK.getCapability(
                self.getLevel(),
                self.getBlockPos(),
                self.getBlockState(),
                self,
                side == null || side == ForgeDirection.UNKNOWN ? null : Direction.from3DDataValue(side.ordinal()));
    }

    private static com.akashic.modern.neoforge.fluids.FluidStack modern(FluidStack stack) {
        return com.akashic.modern.neoforge.fluids.FluidStack.of(stack);
    }

    private static FluidAction action(boolean execute) {
        return execute ? FluidAction.EXECUTE : FluidAction.SIMULATE;
    }

    @Override
    default int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
        var tank = port$tank(from);
        return tank == null || resource == null || resource.amount <= 0 ? 0
            : tank.fill(modern(resource), action(doFill));
    }

    @Override
    default FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
        var tank = port$tank(from);
        return tank == null || resource == null || resource.amount <= 0 ? null
            : tank.drain(modern(resource), action(doDrain))
                .toLegacy();
    }

    @Override
    default FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
        var tank = port$tank(from);
        return tank == null || maxDrain <= 0 ? null
            : tank.drain(maxDrain, action(doDrain))
                .toLegacy();
    }

    /** Se algum tanque aceita o fluido, mesmo cheio. Os canos usam isto para decidir se vale a pena tentar. */
    @Override
    default boolean canFill(ForgeDirection from, Fluid fluid) {
        var tank = port$tank(from);
        if (tank == null) return false;
        if (fluid == null) return true;
        var one = new com.akashic.modern.neoforge.fluids.FluidStack(fluid, 1);
        for (int i = 0; i < tank.getTanks(); i++) if (tank.isFluidValid(i, one)) return true;
        return false;
    }

    @Override
    default boolean canDrain(ForgeDirection from, Fluid fluid) {
        var tank = port$tank(from);
        if (tank == null) return false;
        if (fluid == null) return true;
        for (int i = 0; i < tank.getTanks(); i++) if (tank.getFluidInTank(i)
            .getFluid() == fluid) return true;
        return false;
    }

    @Override
    default FluidTankInfo[] getTankInfo(ForgeDirection from) {
        var tank = port$tank(from);
        if (tank == null) return new FluidTankInfo[0];
        FluidTankInfo[] info = new FluidTankInfo[tank.getTanks()];
        for (int i = 0; i < info.length; i++) info[i] = new FluidTankInfo(
            tank.getFluidInTank(i)
                .toLegacy(),
            tank.getTankCapacity(i));
        return info;
    }
}
