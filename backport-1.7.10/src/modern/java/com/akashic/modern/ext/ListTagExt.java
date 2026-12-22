package com.akashic.modern.ext;

import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

/** Métodos do jogo moderno acrescentados a {@link NBTTagList}. */
public interface ListTagExt extends Iterable<NBTBase> {

    static NBTTagList of(List<? extends NBTBase> tags) {
        NBTTagList list = new NBTTagList();
        for (NBTBase tag : tags) list.add(tag);
        return list;
    }

    /** Os itens da própria lista, e não uma cópia. */
    default List<NBTBase> asList() {
        return values();
    }

    private List<NBTBase> values() {
        return ((ListAccess) this).modern$values();
    }

    default int size() {
        return values().size();
    }

    default boolean isEmpty() {
        return values().isEmpty();
    }

    default NBTBase get(int index) {
        return values().get(index);
    }

    default boolean add(NBTBase tag) {
        add(size(), tag);
        return true;
    }

    default void add(int index, NBTBase tag) {
        List<NBTBase> values = values();
        if (!values.isEmpty() && values.get(0)
            .getId() != tag.getId()) throw new UnsupportedOperationException(
                "Lista de " + values.get(0)
                    .getId() + " não aceita " + tag.getId());
        ((ListAccess) this).modern$setType(tag.getId());
        values.add(index, tag);
    }

    default NBTBase set(int index, NBTBase tag) {
        return values().set(index, tag);
    }

    default NBTBase remove(int index) {
        return values().remove(index);
    }

    default void clear() {
        values().clear();
    }

    default NBTTagCompound getCompound(int index) {
        return at(index) instanceof NBTTagCompound c ? c : new NBTTagCompound();
    }

    default NBTTagList getList(int index) {
        return at(index) instanceof NBTTagList l ? l : new NBTTagList();
    }

    default String getString(int index) {
        return at(index) instanceof NBTTagString s ? s.func_150285_a_() : "";
    }

    default float getFloat(int index) {
        return at(index) instanceof NBTTagFloat f ? f.func_150288_h() : 0;
    }

    default double getDouble(int index) {
        return at(index) instanceof NBTTagDouble d ? d.func_150286_g() : 0;
    }

    default int getInt(int index) {
        return at(index) instanceof NBTTagInt i ? i.func_150287_d() : 0;
    }

    default int[] getIntArray(int index) {
        return at(index) instanceof NBTTagIntArray a ? a.func_150302_c() : new int[0];
    }

    private NBTBase at(int index) {
        List<NBTBase> values = values();
        return index >= 0 && index < values.size() ? values.get(index) : null;
    }

    default Stream<NBTBase> stream() {
        return values().stream();
    }

    @Override
    default Iterator<NBTBase> iterator() {
        return values().iterator();
    }
}
