package com.akashic.modern.world.level;

import net.minecraft.nbt.NBTTagCompound;

/** Uma das entidades que um gerador de monstros pode criar. */
public record SpawnData(NBTTagCompound entityToSpawn) {}
