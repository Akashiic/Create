package com.akashic.modern.world.level.virtual;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.IRenderHandler;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Dimensão de um mundo virtual: responde como a do mundo de origem. Não pode ser a mesma, porque a do 1.7.10 pertence a
 * um mundo só, e criar outra igual montaria de novo todo o gerador de biomas.
 */
final class VirtualProvider extends WorldProvider {

    private final WorldProvider origin;

    VirtualProvider(WorldProvider origin) {
        this.origin = origin;
        dimensionId = origin.dimensionId;
    }

    @Override
    protected void registerWorldChunkManager() {
        worldChunkMgr = origin.worldChunkMgr;
        isHellWorld = origin.isHellWorld;
        hasNoSky = origin.hasNoSky;
    }

    @Override
    protected void generateLightBrightnessTable() {
        lightBrightnessTable = origin.lightBrightnessTable;
    }

    @Override
    public String getDimensionName() {
        return origin.getDimensionName();
    }

    @Override
    public String getSaveFolder() {
        return origin.getSaveFolder();
    }

    @Override
    public BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return origin.getBiomeGenForCoords(x, z);
    }

    @Override
    public float calculateCelestialAngle(long time, float partialTicks) {
        return origin.calculateCelestialAngle(time, partialTicks);
    }

    @Override
    public int getMoonPhase(long time) {
        return origin.getMoonPhase(time);
    }

    @Override
    public float getCurrentMoonPhaseFactor() {
        return origin.getCurrentMoonPhaseFactor();
    }

    @Override
    public boolean isSurfaceWorld() {
        return origin.isSurfaceWorld();
    }

    @Override
    public boolean isDaytime() {
        return origin.isDaytime();
    }

    @Override
    public float getSunBrightnessFactor(float partialTicks) {
        return origin.getSunBrightnessFactor(partialTicks);
    }

    @Override
    public boolean canRespawnHere() {
        return origin.canRespawnHere();
    }

    @Override
    public int getRespawnDimension(EntityPlayerMP player) {
        return origin.getRespawnDimension(player);
    }

    @Override
    public int getAverageGroundLevel() {
        return origin.getAverageGroundLevel();
    }

    @Override
    public ChunkCoordinates getEntrancePortalLocation() {
        return origin.getEntrancePortalLocation();
    }

    @Override
    public double getMovementFactor() {
        return origin.getMovementFactor();
    }

    @Override
    public boolean shouldMapSpin(String entity, double x, double y, double z) {
        return origin.shouldMapSpin(entity, x, y, z);
    }

    @Override
    public boolean canMineBlock(EntityPlayer player, int x, int y, int z) {
        return origin.canMineBlock(player, x, y, z);
    }

    @Override
    public boolean isBlockHighHumidity(int x, int y, int z) {
        return origin.isBlockHighHumidity(x, y, z);
    }

    @Override
    public int getHeight() {
        return origin.getHeight();
    }

    @Override
    public int getActualHeight() {
        return origin.getActualHeight();
    }

    @Override
    public double getHorizon() {
        return origin.getHorizon();
    }

    @Override
    public void calculateInitialWeather() {}

    @Override
    public void updateWeather() {}

    @Override
    public boolean canDoLightning(Chunk chunk) {
        return false;
    }

    @Override
    public boolean canDoRainSnowIce(Chunk chunk) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vec3 getSkyColor(Entity camera, float partialTicks) {
        return origin.getSkyColor(camera, partialTicks);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vec3 drawClouds(float partialTicks) {
        return origin.drawClouds(partialTicks);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vec3 getFogColor(float celestialAngle, float partialTicks) {
        return origin.getFogColor(celestialAngle, partialTicks);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getSunBrightness(float partialTicks) {
        return origin.getSunBrightness(partialTicks);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getStarBrightness(float partialTicks) {
        return origin.getStarBrightness(partialTicks);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getCloudHeight() {
        return origin.getCloudHeight();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderHandler getSkyRenderer() {
        return origin.getSkyRenderer();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderHandler getCloudRenderer() {
        return origin.getCloudRenderer();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderHandler getWeatherRenderer() {
        return origin.getWeatherRenderer();
    }
}
