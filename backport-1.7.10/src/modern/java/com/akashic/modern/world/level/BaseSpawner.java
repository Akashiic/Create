package com.akashic.modern.world.level;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityMobSpawner;

import com.akashic.modern.util.random.WeightedEntry;
import com.akashic.modern.util.random.WeightedRandomList;

/** O que um gerador de monstros do 1.7.10 pode criar, no momento em que foi perguntado. */
public final class BaseSpawner {

    public final WeightedRandomList<WeightedEntry.Wrapper<SpawnData>> spawnPotentials;
    public final SpawnData nextSpawnData;

    private BaseSpawner(NBTTagCompound tag) {
        List<WeightedEntry.Wrapper<SpawnData>> found = new ArrayList<>();
        NBTTagList potentials = tag.getTagList("SpawnPotentials", 10);
        for (int i = 0; i < potentials.tagCount(); i++) {
            NBTTagCompound each = potentials.getCompoundTagAt(i);
            found.add(
                new WeightedEntry.Wrapper<>(
                    spawn(each.getString("Type"), each.getCompoundTag("Properties")),
                    each.getInteger("Weight")));
        }
        spawnPotentials = new WeightedRandomList<>(found);
        nextSpawnData = spawn(tag.getString("EntityId"), tag.getCompoundTag("SpawnData"));
    }

    public static BaseSpawner of(TileEntityMobSpawner spawner) {
        NBTTagCompound tag = new NBTTagCompound();
        spawner.func_145881_a()
            .writeToNBT(tag);
        return new BaseSpawner(tag);
    }

    private static SpawnData spawn(String entity, NBTTagCompound properties) {
        NBTTagCompound tag = (NBTTagCompound) properties.copy();
        tag.setString("id", entity);
        return new SpawnData(tag);
    }
}
