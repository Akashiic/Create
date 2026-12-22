package com.akashic.modern.world.level;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.MobSpawnerBaseLogic;

/** O que um gerador de criaturas do 1.7.10 vai gerar. É uma cópia: não acompanha o gerador. */
public final class BaseSpawner {

    /** O que ele pode sortear; vazio se gera sempre a mesma coisa. */
    public final List<SpawnData> spawnPotentials;
    public final SpawnData nextSpawnData;

    public BaseSpawner(MobSpawnerBaseLogic spawner) {
        NBTTagCompound tag = new NBTTagCompound();
        spawner.writeToNBT(tag);
        nextSpawnData = new SpawnData(entity(tag.getString("EntityId"), tag.getCompoundTag("SpawnData")));
        List<SpawnData> found = new ArrayList<>();
        NBTTagList list = tag.getTagList("SpawnPotentials", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            found.add(new SpawnData(entity(entry.getString("Type"), entry.getCompoundTag("Properties"))));
        }
        spawnPotentials = List.copyOf(found);
    }

    private static NBTTagCompound entity(String name, NBTTagCompound properties) {
        NBTTagCompound entity = (NBTTagCompound) properties.copy();
        entity.setString("id", name);
        return entity;
    }
}
