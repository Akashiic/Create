package com.akashic.modern.world;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.akashic.modern.world.item.ItemStacks;

/** Grava e lê listas de itens no formato que os inventários do jogo usam. */
public final class ContainerHelper {

    private static final String ITEMS = "Items";
    private static final String SLOT = "Slot";

    private ContainerHelper() {}

    /** @param always se grava a lista mesmo vazia, para quem lê saber que os itens saíram */
    public static NBTTagCompound saveAllItems(NBTTagCompound tag, List<ItemStack> items, boolean always) {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            NBTTagCompound saved = (NBTTagCompound) stack.saveOptional();
            saved.setByte(SLOT, (byte) i);
            list.appendTag(saved);
        }
        if (always || list.tagCount() > 0) tag.setTag(ITEMS, list);
        return tag;
    }

    public static void loadAllItems(NBTTagCompound tag, List<ItemStack> items) {
        NBTTagList list = tag.getTagList(ITEMS, 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound saved = list.getCompoundTagAt(i);
            int slot = saved.getByte(SLOT) & 255;
            if (slot < items.size()) items.set(slot, ItemStacks.parseOptional(saved));
        }
    }
}
