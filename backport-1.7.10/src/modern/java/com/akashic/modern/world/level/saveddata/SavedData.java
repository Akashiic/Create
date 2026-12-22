package com.akashic.modern.world.level.saveddata;

import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.nbt.NBTTagCompound;

/** Dados que um mod guarda junto de um mundo. Quem grava e lê é o {@link DimensionDataStorage}. */
public abstract class SavedData {

    private boolean dirty;

    public abstract NBTTagCompound save(NBTTagCompound tag);

    public void setDirty() {
        setDirty(true);
    }

    public void setDirty(boolean dirty) {
        this.dirty = dirty;
    }

    public boolean isDirty() {
        return dirty;
    }

    /** @param deserializer lê o que {@link #save} gravou */
    public record Factory<T extends SavedData>(Supplier<T> constructor, Function<NBTTagCompound, T> deserializer) {}
}
