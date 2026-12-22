package com.akashic.modern.neoforge.capabilities;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.IFluidContainerItem;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.capability.IFluidHandlerItem;
import com.akashic.modern.world.item.ItemStacks;

/** Recipiente de fluido do Forge 1.7.10 visto pela interface moderna. */
public abstract class LegacyFluidItem implements IFluidHandlerItem {

    protected ItemStack container;

    protected LegacyFluidItem(ItemStack container) {
        this.container = container;
    }

    @Override
    public ItemStack getContainer() {
        return container;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return resource.isEmpty() || !FluidStack.isSameFluidSameComponents(resource, getFluidInTank(0))
            ? FluidStack.EMPTY
            : drain(resource.getAmount(), action);
    }

    /** Item que guarda qualquer quantidade, como um tanque. */
    static final class Tank extends LegacyFluidItem {

        private final IFluidContainerItem item;

        Tank(ItemStack container) {
            super(container);
            item = (IFluidContainerItem) container.getItem();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.of(item.getFluid(container));
        }

        @Override
        public int getTankCapacity(int tank) {
            return item.getCapacity(container);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            // Encher uma pilha encheria todos os itens com o fluido de um só.
            if (resource.isEmpty() || container.getCount() != 1) return 0;
            return item.fill(container, resource.toLegacy(), action.execute());
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0 || container.getCount() != 1) return FluidStack.EMPTY;
            return FluidStack.of(item.drain(container, maxDrain, action.execute()));
        }
    }

    /** Recipiente que troca de item ao encher e esvaziar, como o balde. Só aceita a quantidade inteira. */
    public static class Swapped extends LegacyFluidItem {

        protected Swapped(ItemStack container) {
            super(container);
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.of(FluidContainerRegistry.getFluidForFilledItem(container));
        }

        @Override
        public int getTankCapacity(int tank) {
            int capacity = FluidContainerRegistry.getContainerCapacity(container);
            if (capacity > 0) return capacity;
            // Vazio, a capacidade depende do que entra; diz a maior.
            for (FluidContainerRegistry.FluidContainerData data : FluidContainerRegistry
                .getRegisteredFluidContainerData())
                if (data.emptyContainer != null && data.emptyContainer.isItemEqual(container))
                    capacity = Math.max(capacity, data.fluid.amount);
            return capacity;
        }

        /** Item cheio com este fluido, ou {@code null} se ele não couber inteiro. */
        private ItemStack filled(FluidStack fluid) {
            return fluid.isEmpty() ? null
                : FluidContainerRegistry.fillFluidContainer(fluid.toLegacy(), container.copyWithCount(1));
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return !stack.isEmpty() && filled(stack.copyWithAmount(Integer.MAX_VALUE)) != null;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (container.getCount() != 1 || !getFluidInTank(0).isEmpty()) return 0;
            ItemStack filled = filled(resource);
            if (filled == null) return 0;
            int amount = FluidContainerRegistry.getContainerCapacity(filled);
            if (action.execute()) container = filled;
            return amount;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            FluidStack fluid = getFluidInTank(0);
            if (container.getCount() != 1 || fluid.isEmpty() || maxDrain < fluid.getAmount()) return FluidStack.EMPTY;
            if (action.execute()) container = ItemStacks.wrap(FluidContainerRegistry.drainFluidContainer(container));
            return fluid;
        }
    }
}
