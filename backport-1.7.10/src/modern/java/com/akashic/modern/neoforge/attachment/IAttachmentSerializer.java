package com.akashic.modern.neoforge.attachment;

import net.minecraft.nbt.NBTBase;

import com.akashic.modern.core.HolderLookup;

/** Grava e lê um dado. */
public interface IAttachmentSerializer<S extends NBTBase, T> {

    T read(IAttachmentHolder holder, S tag, HolderLookup.Provider provider);

    /** @return {@code null} para não gravar */
    S write(T attachment, HolderLookup.Provider provider);
}
