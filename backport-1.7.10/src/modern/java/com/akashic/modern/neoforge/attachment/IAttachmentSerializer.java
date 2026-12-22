package com.akashic.modern.neoforge.attachment;

import net.minecraft.nbt.NBTBase;

/** Grava e lê um dado. O registro de onde saem os nomes é um só no 1.7.10, então ele não vem como argumento. */
public interface IAttachmentSerializer<S extends NBTBase, T> {

    T read(IAttachmentHolder holder, S tag);

    /** @return {@code null} para não gravar */
    S write(T attachment);
}
