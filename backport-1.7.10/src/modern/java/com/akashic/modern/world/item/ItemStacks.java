package com.akashic.modern.world.item;

import com.akashic.modern.core.HolderLookup;
import java.util.Optional;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.akashic.modern.core.Flattening.FlatItem;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponentPatch;
import com.akashic.modern.ext.ItemStackExt;
import com.akashic.modern.nbt.NbtOps;
import com.akashic.modern.world.level.ItemLike;

/**
 * Ponte entre as duas convenções de pilha vazia. O código do port usa sempre {@link #EMPTY}, nunca null; o 1.7.10 usa
 * null. Converta na fronteira: {@link #wrap} ao receber do jogo, {@link #unwrap} ao entregar.
 */
public final class ItemStacks {

    /** Sentinela. Não altere nem entregue ao jogo. */
    public static final ItemStack EMPTY = new ItemStack((Item) null, 0, 0);

    private ItemStacks() {}

    public static ItemStack wrap(ItemStack stack) {
        return stack == null || stack.isEmpty() ? EMPTY : stack;
    }

    public static ItemStack unwrap(ItemStack stack) {
        return stack == null || stack.isEmpty() ? null : stack;
    }

    public static boolean isSameItem(ItemStack a, ItemStack b) {
        return a.getItem() == b.getItem()
            && (a.isEmpty() || !a.getItem().getHasSubtypes() || a.getItemDamage() == b.getItemDamage());
    }

    public static boolean isSameItemSameComponents(ItemStack a, ItemStack b) {
        if (a.isEmpty() || b.isEmpty()) return a.isEmpty() && b.isEmpty();
        return a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b);
    }

    public static boolean matches(ItemStack a, ItemStack b) {
        return isSameItemSameComponents(a, b) && a.getCount() == b.getCount();
    }

    public static ItemStack copyWithCount(ItemStack stack, int count) {
        return stack.copyWithCount(count);
    }

    public static final int DEFAULT_MAX_STACK_SIZE = 64;
    public static final int ABSOLUTE_MAX_STACK_SIZE = 64;

    public static ItemStack of(ItemLike item) {
        return of(item, 1);
    }

    /** Cria uma pilha. Serve também para os itens que no 1.7.10 são outro com certo metadata. */
    public static ItemStack of(ItemLike item, int count) {
        Item real = item == null ? null : item.asItem();
        if (real == null || count <= 0) return EMPTY;
        return real instanceof FlatItem flat ? flat.real(count) : new ItemStack(real, count);
    }

    public static ItemStack of(Holder<Item> item) {
        return of(item.value(), 1);
    }

    public static ItemStack of(Holder<Item> item, int count) {
        return of(item.value(), count);
    }

    /** @return vazio se o item não existe mais */
    public static Optional<ItemStack> parse(NBTTagCompound tag) {
        return ItemStackExt.CODEC.parse(NbtOps.INSTANCE, tag)
            .result();
    }

    public static ItemStack parseOptional(HolderLookup.Provider registries, NBTTagCompound tag) {
        return parseOptional(tag);
    }

    public static ItemStack parseOptional(NBTTagCompound tag) {
        return ItemStackExt.parseOptional(tag);
    }

    public static boolean listMatches(java.util.List<ItemStack> a, java.util.List<ItemStack> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!matches(a.get(i), b.get(i))) return false;
        return true;
    }

    public static int hashItemAndComponents(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return 0;
        int hash = 31 * System.identityHashCode(stack.getItem()) + stack.getItemDamage();
        return 31 * hash + (stack.getTagCompound() == null ? 0 : stack.getTagCompound()
            .hashCode());
    }

    /** Pilha com estes dados. */
    public static ItemStack of(ItemLike item, int count, DataComponentPatch components) {
        ItemStack stack = of(item, count);
        stack.applyComponents(components);
        return stack;
    }

    public static ItemStack of(Holder<Item> item, int count, DataComponentPatch components) {
        return of(item.value(), count, components);
    }
}
