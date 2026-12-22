package com.akashic.modern.world.level;

import net.minecraft.nbt.NBTTagCompound;

/** @param entityToSpawn NBT da criatura, com o tipo dela em {@code id} */
public record SpawnData(NBTTagCompound entityToSpawn) {}
