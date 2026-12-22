package com.akashic.modern.world.level.virtual;

import java.io.File;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.storage.IPlayerFileData;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;

/** Entrega os dados gerais do mundo de origem e não grava nada. */
public final class VirtualSaveHandler implements ISaveHandler {

    private final World origin;

    VirtualSaveHandler(World origin) {
        this.origin = origin;
    }

    @Override
    public WorldInfo loadWorldInfo() {
        return origin.getWorldInfo();
    }

    @Override
    public void checkSessionLock() {}

    @Override
    public IChunkLoader getChunkLoader(WorldProvider provider) {
        return null;
    }

    @Override
    public void saveWorldInfoWithPlayer(WorldInfo info, NBTTagCompound player) {}

    @Override
    public void saveWorldInfo(WorldInfo info) {}

    @Override
    public IPlayerFileData getSaveHandler() {
        return null;
    }

    @Override
    public void flush() {}

    @Override
    public File getWorldDirectory() {
        return null;
    }

    @Override
    public File getMapFileFromName(String name) {
        return null;
    }

    @Override
    public String getWorldDirectoryName() {
        return "none";
    }
}
