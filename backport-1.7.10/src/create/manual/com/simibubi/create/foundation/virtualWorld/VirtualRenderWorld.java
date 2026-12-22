package com.simibubi.create.foundation.virtualWorld;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import dev.engine_room.flywheel.api.visualization.VisualizationLevel;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Vec3i;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.virtual.BlockLight;
import com.akashic.modern.world.level.virtual.VirtualLevel;

/** Mundo com os blocos de uma geringonça, usado para desenhá-la. */
public class VirtualRenderWorld extends VirtualLevel implements VisualizationLevel {

    protected final World level;
    protected final int minBuildHeight;
    protected final int height;
    protected final Vec3i biomeOffset;

    protected final BlockLight lightEngine = new BlockLight(this);

    protected final Map<BlockPos, BlockState> blockStates = new HashMap<>();
    protected final Map<BlockPos, TileEntity> blockEntities = new HashMap<>();

    protected final Runnable onBlockUpdated;

    private int externalPackedLight = 0;

    public VirtualRenderWorld(World level, int minBuildHeight, int height, Vec3i biomeOffset,
        Runnable onBlockUpdated) {
        super(level);
        this.isRemote = true;
        this.level = level;
        this.minBuildHeight = nextMultipleOf16(minBuildHeight);
        this.height = nextMultipleOf16(height);
        this.biomeOffset = biomeOffset;
        this.onBlockUpdated = onBlockUpdated;
    }

    /**
     * We need to ensure that height and minBuildHeight are multiples of 16.
     * Adapted from: https://math.stackexchange.com/questions/291468
     */
    public static int nextMultipleOf16(int a) {
        if (a < 0) {
            return -(((Math.abs(a) - 1) | 15) + 1);
        } else {
            return ((a - 1) | 15) + 1;
        }
    }

    /**
     * Set an external light value that will be maxed with any light queries.
     */
    public void setExternalLight(int packedLight) {
        this.externalPackedLight = packedLight;
    }

    /**
     * Reset the external light.
     */
    public void resetExternalLight() {
        this.externalPackedLight = 0;
    }

    @Override
    public void sendBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags) {
        onBlockUpdated.run();
    }

    /** Só os blocos da própria geringonça iluminam por dentro; a luz do céu vem toda de fora. */
    @Override
    public int getBrightness(EnumSkyBlock lightType, BlockPos blockPos) {
        if (lightType == EnumSkyBlock.Sky) return LightTexture.sky(externalPackedLight);
        return Math.max(lightEngine.get(blockPos), LightTexture.block(externalPackedLight));
    }

    public void clear() {
        blockStates.clear();
        blockEntities.clear();
        lightEngine.clear();
    }

    public void setBlockEntities(Collection<TileEntity> blockEntities) {
        this.blockEntities.clear();
        blockEntities.forEach(this::setBlockEntity);
    }

    /**
     * Run this after you're done using setBlock().
     */
    public void runLightEngine() {
        lightEngine.update(blockStates);
    }

    // MEANINGFUL OVERRIDES

    @Override
    public boolean setBlock(BlockPos pos, BlockState newState, int flags) {
        if (isOutsideBuildHeight(pos)) return false;
        pos = pos.immutable();
        if (getBlockState(pos).equals(newState)) return false;
        blockStates.put(pos, newState);
        return true;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        if (isOutsideBuildHeight(pos)) return Blocks.air.defaultBlockState();
        BlockState state = blockStates.get(pos);
        return state != null ? state : Blocks.air.defaultBlockState();
    }

    public BlockState getBlockState(int x, int y, int z) {
        return getBlockState(new BlockPos(x, y, z));
    }

    @Override
    public TileEntity getBlockEntity(BlockPos pos) {
        return isOutsideBuildHeight(pos) ? null : blockEntities.get(pos);
    }

    @Override
    public void setBlockEntity(TileEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        if (!isOutsideBuildHeight(pos)) blockEntities.put(pos, blockEntity);
    }

    @Override
    public void removeBlockEntity(BlockPos pos) {
        TileEntity blockEntity = blockEntities.remove(pos);
        if (blockEntity != null) blockEntity.setRemoved();
    }

    @Override
    public int getMinBuildHeight() {
        return minBuildHeight;
    }

    @Override
    public int getHeight() {
        return height;
    }

    // BIOME OFFSET

    @Override
    public BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return level.getBiomeGenForCoords(x + biomeOffset.getX(), z + biomeOffset.getZ());
    }

    // RENDERING CONSTANTS

    @Override
    public int getMaxLocalRawBrightness(BlockPos pos) {
        return 15;
    }

    @Override
    public float getShade(Direction direction, boolean shade) {
        return 1f;
    }
}
