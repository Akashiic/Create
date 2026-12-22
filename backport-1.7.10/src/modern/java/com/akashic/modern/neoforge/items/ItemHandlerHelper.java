package com.akashic.modern.neoforge.items;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.util.Mth;
import com.akashic.modern.world.item.ItemStacks;

public final class ItemHandlerHelper {

    private ItemHandlerHelper() {}

    public static boolean canItemStacksStack(ItemStack a, ItemStack b) {
        return ItemStacks.isSameItemSameComponents(a, b);
    }

    public static ItemStack copyStackWithSize(ItemStack stack, int size) {
        return ItemStacks.copyWithCount(stack, size);
    }

    /** Põe onde couber, na ordem das posições. */
    public static ItemStack insertItem(IItemHandler dest, ItemStack stack, boolean simulate) {
        if (dest == null || stack.isEmpty()) return stack;
        for (int i = 0; i < dest.getSlots() && !stack.isEmpty(); i++) stack = dest.insertItem(i, stack, simulate);
        return stack;
    }

    /** Completa primeiro as pilhas que já existem. */
    public static ItemStack insertItemStacked(IItemHandler dest, ItemStack stack, boolean simulate) {
        if (dest == null || stack.isEmpty()) return stack;
        if (!stack.isStackable()) return insertItem(dest, stack, simulate);
        int slots = dest.getSlots();
        for (int i = 0; i < slots; i++) {
            if (!canItemStacksStack(dest.getStackInSlot(i), stack)) continue;
            stack = dest.insertItem(i, stack, simulate);
            if (stack.isEmpty()) return stack;
        }
        for (int i = 0; i < slots; i++) {
            if (!dest.getStackInSlot(i)
                .isEmpty()) continue;
            stack = dest.insertItem(i, stack, simulate);
            if (stack.isEmpty()) return stack;
        }
        return stack;
    }

    public static void giveItemToPlayer(EntityPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        ItemStack rest = stack.copy();
        boolean all = player.inventory.addItemStackToInventory(rest);
        if (player.worldObj.isRemote || all && rest.stackSize <= 0) return;
        EntityItem entity = new EntityItem(player.worldObj, player.posX, player.posY + 0.5, player.posZ, rest);
        entity.delayBeforeCanPickup = 40;
        entity.motionX = entity.motionZ = 0;
        player.worldObj.spawnEntityInWorld(entity);
    }

    public static int calcRedstoneFromInventory(IItemHandler inventory) {
        if (inventory == null) return 0;
        int filled = 0;
        float proportion = 0;
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            proportion += stack.getCount() / (float) Math.min(inventory.getSlotLimit(i), stack.getMaxStackSize());
            filled++;
        }
        return Mth.floor(proportion / inventory.getSlots() * 14) + (filled > 0 ? 1 : 0);
    }
}
