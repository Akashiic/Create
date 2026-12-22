package com.akashic.modern.neoforge.capabilities;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.level.block.entity.ModernBlockEntity;

/**
 * Entidade do port que os funis, canos e máquinas do 1.7.10 devem enxergar como inventário. Só as que registram a
 * capacidade de itens a recebem, porque há canos que se ligam a qualquer inventário, mesmo vazio.
 */
public interface LegacyItemAccess extends ISidedInventory {

    LegacyItemView port$items();

    private ModernBlockEntity port$self() {
        return (ModernBlockEntity) this;
    }

    @Override
    default int getSizeInventory() {
        return port$items().size();
    }

    @Override
    default ItemStack getStackInSlot(int slot) {
        return port$items().get(slot);
    }

    @Override
    default ItemStack decrStackSize(int slot, int amount) {
        return port$items().take(slot, amount);
    }

    @Override
    default ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    default void setInventorySlotContents(int slot, ItemStack stack) {
        port$items().set(slot, stack);
    }

    @Override
    default String getInventoryName() {
        return port$self().getBlockState()
            .getBlock()
            .getUnlocalizedName() + ".name";
    }

    @Override
    default boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    default int getInventoryStackLimit() {
        return port$items().limit();
    }

    @Override
    default boolean isUseableByPlayer(EntityPlayer player) {
        ModernBlockEntity self = port$self();
        return !self.isInvalid() && player.getDistanceSq(self.xCoord + 0.5, self.yCoord + 0.5, self.zCoord + 0.5) <= 64;
    }

    @Override
    default void openInventory() {}

    @Override
    default void closeInventory() {}

    @Override
    default boolean isItemValidForSlot(int slot, ItemStack stack) {
        return port$items().accepts(slot, stack);
    }

    @Override
    default int[] getAccessibleSlotsFromSide(int side) {
        return port$items().slots(side);
    }

    @Override
    default boolean canInsertItem(int slot, ItemStack stack, int side) {
        return port$items().accepts(slot, stack, side);
    }

    @Override
    default boolean canExtractItem(int slot, ItemStack stack, int side) {
        return port$items().gives(slot, stack, side);
    }
}
