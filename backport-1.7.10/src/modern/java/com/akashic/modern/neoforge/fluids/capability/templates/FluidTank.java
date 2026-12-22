package com.akashic.modern.neoforge.fluids.capability.templates;

import java.util.function.Predicate;

import net.minecraft.nbt.NBTTagCompound;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.IFluidTank;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandler;

public class FluidTank implements IFluidHandler, IFluidTank {

    protected Predicate<FluidStack> validator;
    protected FluidStack fluid = FluidStack.EMPTY;
    protected int capacity;

    public FluidTank(int capacity) {
        this(capacity, stack -> true);
    }

    public FluidTank(int capacity, Predicate<FluidStack> validator) {
        this.capacity = capacity;
        this.validator = validator;
    }

    public FluidTank setCapacity(int capacity) {
        this.capacity = capacity;
        return this;
    }

    public FluidTank setValidator(Predicate<FluidStack> validator) {
        if (validator != null) this.validator = validator;
        return this;
    }

    @Override
    public boolean isFluidValid(FluidStack stack) {
        return validator.test(stack);
    }

    @Override
    public int getCapacity() {
        return capacity;
    }

    @Override
    public FluidStack getFluid() {
        return fluid;
    }

    @Override
    public int getFluidAmount() {
        return fluid.getAmount();
    }

    public FluidTank readFromNBT(NBTTagCompound tag) {
        fluid = FluidStack.parseOptional(tag.getCompoundTag("Fluid"));
        return this;
    }

    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        if (!fluid.isEmpty()) tag.setTag("Fluid", fluid.save());
        return tag;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return getFluid();
    }

    @Override
    public int getTankCapacity(int tank) {
        return getCapacity();
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return isFluidValid(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !isFluidValid(resource)) return 0;
        if (!fluid.isEmpty() && !FluidStack.isSameFluidSameComponents(fluid, resource)) return 0;
        int filled = Math.min(getSpace(), resource.getAmount());
        if (action.simulate()) return filled;
        if (fluid.isEmpty()) fluid = resource.copyWithAmount(filled);
        else fluid.grow(filled);
        if (filled > 0) onContentsChanged();
        return filled;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return resource.isEmpty() || !FluidStack.isSameFluidSameComponents(resource, fluid) ? FluidStack.EMPTY
            : drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        int drained = Math.min(maxDrain, fluid.getAmount());
        FluidStack stack = fluid.copyWithAmount(drained);
        if (action.execute() && drained > 0) {
            fluid.shrink(drained);
            onContentsChanged();
        }
        return stack;
    }

    protected void onContentsChanged() {}

    public void setFluid(FluidStack stack) {
        fluid = stack;
    }

    public boolean isEmpty() {
        return fluid.isEmpty();
    }

    public int getSpace() {
        return Math.max(0, capacity - fluid.getAmount());
    }
}
