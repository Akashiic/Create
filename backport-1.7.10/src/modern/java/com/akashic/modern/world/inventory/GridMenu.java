package com.akashic.modern.world.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.ItemStacks;

/** Menu de um bloco que só guarda itens: a grade dele em cima e o inventário do jogador embaixo. */
abstract class GridMenu extends ModernMenu {

    private static final int SLOT = 18;

    private final IInventory container;
    private final int size;

    GridMenu(MenuType<?> type, int id, InventoryPlayer inventory, IInventory container, int columns, int rows, int left,
        int top, int inventoryTop) {
        super(type, id);
        this.container = container;
        size = columns * rows;
        container.openInventory();
        for (int y = 0; y < rows; y++) for (int x = 0; x < columns; x++)
            addSlot(new Slot(container, x + y * columns, left + x * SLOT, top + y * SLOT));
        for (int y = 0; y < 3; y++)
            for (int x = 0; x < 9; x++) addSlot(new Slot(inventory, 9 + x + y * 9, 8 + x * SLOT, inventoryTop + y * SLOT));
        for (int x = 0; x < 9; x++) addSlot(new Slot(inventory, x, 8 + x * SLOT, inventoryTop + 58));
    }

    public IInventory getContainer() {
        return container;
    }

    @Override
    public boolean stillValid(EntityPlayer player) {
        return container.isUseableByPlayer(player);
    }

    @Override
    public ItemStack quickMoveStack(EntityPlayer player, int index) {
        Slot slot = getSlot(index);
        if (!slot.hasItem()) return ItemStacks.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved = index < size ? moveItemStackTo(stack, size, slots.size(), true)
            : moveItemStackTo(stack, 0, size, false);
        if (!moved) return ItemStacks.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStacks.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == before.getCount()) return ItemStacks.EMPTY;
        slot.onTake(player, stack);
        return before;
    }

    @Override
    public void removed(EntityPlayer player) {
        super.removed(player);
        container.closeInventory();
    }
}
