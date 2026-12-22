package com.akashic.modern.world.level.virtual;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

/** Chunk sem conteúdo próprio: quem o lê recebe as respostas do mundo virtual. */
public class VirtualChunk extends Chunk {

    private final VirtualLevel level;

    public VirtualChunk(VirtualLevel level, int x, int z) {
        super(level, x, z);
        this.level = level;
        isTerrainPopulated = true;
        isLightPopulated = true;
    }

    private int worldX(int x) {
        return (xPosition << 4) + (x & 15);
    }

    private int worldZ(int z) {
        return (zPosition << 4) + (z & 15);
    }

    @Override
    public Block getBlock(int x, int y, int z) {
        return level.getBlock(worldX(x), y, worldZ(z));
    }

    @Override
    public int getBlockMetadata(int x, int y, int z) {
        return level.getBlockMetadata(worldX(x), y, worldZ(z));
    }

    @Override
    public int func_150808_b(int x, int y, int z) {
        return level.getBlockLightOpacity(worldX(x), y, worldZ(z));
    }

    /** Os blocos só mudam pelo mundo. */
    @Override
    public boolean func_150807_a(int x, int y, int z, Block block, int meta) {
        return false;
    }

    @Override
    public boolean setBlockMetadata(int x, int y, int z, int meta) {
        return false;
    }

    @Override
    public TileEntity func_150806_e(int x, int y, int z) {
        return level.getTileEntity(worldX(x), y, worldZ(z));
    }

    @Override
    public TileEntity getTileEntityUnsafe(int x, int y, int z) {
        return func_150806_e(x, y, z);
    }

    @Override
    public void addTileEntity(TileEntity be) {}

    @Override
    public void func_150812_a(int x, int y, int z, TileEntity be) {}

    @Override
    public void removeTileEntity(int x, int y, int z) {}

    @Override
    public void removeInvalidTileEntity(int x, int y, int z) {}

    @Override
    public int getHeightValue(int x, int z) {
        return level.getHeightValue(worldX(x), worldZ(z));
    }

    @Override
    public int getTopFilledSegment() {
        return Math.max(0, level.getMaxBuildHeight() - 16);
    }

    @Override
    public int getPrecipitationHeight(int x, int z) {
        return getHeightValue(x, z);
    }

    @Override
    public void generateHeightMap() {}

    @Override
    public void generateSkylightMap() {}

    @Override
    public int getSavedLightValue(EnumSkyBlock layer, int x, int y, int z) {
        return level.getSavedLightValue(layer, worldX(x), y, worldZ(z));
    }

    @Override
    public void setLightValue(EnumSkyBlock layer, int x, int y, int z, int value) {}

    @Override
    public int getBlockLightValue(int x, int y, int z, int darken) {
        return level.getBlockLightValue(worldX(x), y, worldZ(z));
    }

    @Override
    public boolean canBlockSeeTheSky(int x, int y, int z) {
        return level.canBlockSeeTheSky(worldX(x), y, worldZ(z));
    }

    @Override
    public void func_150804_b(boolean skipLight) {}

    @Override
    public void resetRelightChecks() {}

    @Override
    public void enqueueRelightChecks() {}

    @Override
    public void func_150809_p() {}

    @Override
    public BiomeGenBase getBiomeGenForWorldCoords(int x, int z, WorldChunkManager manager) {
        return level.getBiomeGenForCoords(worldX(x), worldZ(z));
    }

    @Override
    public void addEntity(Entity entity) {}

    @Override
    public void removeEntity(Entity entity) {}

    @Override
    public void removeEntityAtIndex(Entity entity, int section) {}

    @Override
    @SuppressWarnings("rawtypes")
    public void getEntitiesWithinAABBForEntity(Entity except, AxisAlignedBB box, List found, IEntitySelector filter) {}

    @Override
    @SuppressWarnings("rawtypes")
    public void getEntitiesOfTypeWithinAAAB(Class type, AxisAlignedBB box, List found, IEntitySelector filter) {}

    @Override
    public void onChunkLoad() {}

    @Override
    public void onChunkUnload() {}

    @Override
    public void setChunkModified() {}

    @Override
    public boolean needsSaving(boolean all) {
        return false;
    }

    @Override
    public void populateChunk(IChunkProvider provider, IChunkProvider generator, int x, int z) {}

    @Override
    public boolean getAreLevelsEmpty(int from, int to) {
        return false;
    }
}
