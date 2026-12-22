package com.akashic.modern.world.item.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import net.minecraft.item.ItemStack;

import com.akashic.modern.core.NonNullList;
import com.akashic.modern.ext.ItemStackExt;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.world.item.ItemStacks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Itens guardados dentro de um item. As pilhas não mudam depois de criadas; os métodos devolvem cópias. */
public final class ItemContainerContents {

    private static final int MAX_SIZE = 256;

    public static final ItemContainerContents EMPTY = new ItemContainerContents(List.of());

    public static final Codec<ItemContainerContents> CODEC = Slot.CODEC.sizeLimitedListOf(MAX_SIZE)
        .xmap(ItemContainerContents::fromSlots, ItemContainerContents::asSlots);
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemContainerContents> STREAM_CODEC = ItemStackExt.OPTIONAL_LIST_STREAM_CODEC
        .map(ItemContainerContents::fromItems, c -> c.items);

    private record Slot(int index, ItemStack item) {

        static final Codec<Slot> CODEC = RecordCodecBuilder.create(
            i -> i.group(
                Codec.intRange(0, MAX_SIZE - 1)
                    .fieldOf("slot")
                    .forGetter(Slot::index),
                ItemStackExt.CODEC.fieldOf("item")
                    .forGetter(Slot::item))
                .apply(i, Slot::new));
    }

    private final List<ItemStack> items;

    private ItemContainerContents(List<ItemStack> items) {
        this.items = items;
    }

    /** Copia as pilhas até o último espaço ocupado. */
    public static ItemContainerContents fromItems(List<ItemStack> stacks) {
        OptionalInt last = IntStream.range(0, stacks.size())
            .filter(
                i -> !stacks.get(i)
                    .isEmpty())
            .max();
        if (last.isEmpty()) return EMPTY;
        List<ItemStack> copies = new ArrayList<>();
        for (int i = 0; i <= last.getAsInt(); i++) copies.add(copy(stacks.get(i)));
        return new ItemContainerContents(copies);
    }

    private static ItemContainerContents fromSlots(List<Slot> slots) {
        NonNullList<ItemStack> stacks = NonNullList.withSize(
            slots.stream()
                .mapToInt(Slot::index)
                .max()
                .orElse(-1) + 1,
            ItemStacks.EMPTY);
        for (Slot s : slots) stacks.set(s.index, s.item);
        return fromItems(stacks);
    }

    private List<Slot> asSlots() {
        List<Slot> slots = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) if (!items.get(i)
            .isEmpty()) slots.add(new Slot(i, items.get(i)));
        return slots;
    }

    private static ItemStack copy(ItemStack stack) {
        return stack.isEmpty() ? ItemStacks.EMPTY : stack.copy();
    }

    public void copyInto(NonNullList<ItemStack> target) {
        for (int i = 0; i < target.size(); i++) target.set(i, i < items.size() ? copy(items.get(i)) : ItemStacks.EMPTY);
    }

    public ItemStack copyOne() {
        return items.isEmpty() ? ItemStacks.EMPTY : copy(items.get(0));
    }

    public Stream<ItemStack> stream() {
        return items.stream()
            .map(ItemContainerContents::copy);
    }

    public Stream<ItemStack> nonEmptyStream() {
        return items.stream()
            .filter(s -> !s.isEmpty())
            .map(ItemStack::copy);
    }

    public Iterable<ItemStack> nonEmptyItems() {
        return nonEmptyStream().toList();
    }

    public int getSlots() {
        return items.size();
    }

    public ItemStack getStackInSlot(int slot) {
        if (slot < 0 || slot >= items.size())
            throw new IndexOutOfBoundsException("Espaço " + slot + " de " + items.size());
        return copy(items.get(slot));
    }

    public Optional<ItemStack> first() {
        return nonEmptyStream().findFirst();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ItemContainerContents c && ItemStacks.listMatches(items, c.items);
    }

    @Override
    public int hashCode() {
        int hash = 0;
        for (ItemStack s : items) hash = hash * 31 + ItemStacks.hashItemAndComponents(s);
        return hash;
    }
}
