package dev.engine_room.flywheel.lib.model.baked;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/** Mundo de mentira, com luz constante, para montar modelos longe de qualquer lugar. */
public abstract class VirtualBlockGetter implements IBlockAccess {

    private final int light;

    protected VirtualBlockGetter(int blockLight, int skyLight) {
        light = LightTexture.pack(blockLight, skyLight);
    }

    @Override
    public abstract BlockState getBlockState(BlockPos pos);

    @Override
    public Block getBlock(int x, int y, int z) {
        return getBlockState(new BlockPos(x, y, z)).getBlock();
    }

    @Override
    public int getBlockMetadata(int x, int y, int z) {
        return getBlockState(new BlockPos(x, y, z)).getMeta();
    }

    @Override
    public TileEntity getTileEntity(int x, int y, int z) {
        return null;
    }

    @Override
    public int getLightBrightnessForSkyBlocks(int x, int y, int z, int minimum) {
        return Math.max(light & 0xFFFF, minimum << 4) | light & 0xFFFF0000;
    }

    @Override
    public int isBlockProvidingPowerTo(int x, int y, int z, int side) {
        return 0;
    }

    @Override
    public boolean isAirBlock(int x, int y, int z) {
        return getBlock(x, y, z) == Blocks.air;
    }

    @Override
    public BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return BiomeGenBase.plains;
    }

    @Override
    public int getHeight() {
        return 256;
    }

    @Override
    public boolean extendedLevelsInChunkCache() {
        return false;
    }

    @Override
    public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean fallback) {
        return fallback;
    }
}
