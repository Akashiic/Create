package com.akashic.modern.ext;

import java.util.List;

import net.minecraft.nbt.NBTBase;

/** Acesso à lista guardada num {@link net.minecraft.nbt.NBTTagList}, dado pelo mixin. */
public interface ListAccess {

    List<NBTBase> modern$values();

    void modern$setType(byte type);
}
