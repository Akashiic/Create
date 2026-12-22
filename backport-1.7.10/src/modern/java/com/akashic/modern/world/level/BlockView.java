package com.akashic.modern.world.level;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Vista de um mundo que só muda o que alguns blocos parecem ser. Quem implementa responde pelos métodos modernos, e os
 * do 1.7.10 saem deles, para que um bloco veja a mesma coisa por qualquer dos dois.
 */
public interface BlockView extends IBlockAccess {

    /** O mundo por trás da vista. */
    IBlockAccess behind();

    @Override
    BlockState getBlockState(BlockPos pos);

    @Override
    TileEntity getBlockEntity(BlockPos pos);

    @Override
    default Block getBlock(int x, int y, int z) {
        return getBlockState(new BlockPos(x, y, z)).getBlock();
    }

    @Override
    default int getBlockMetadata(int x, int y, int z) {
        return getBlockState(new BlockPos(x, y, z)).getMeta();
    }

    @Override
    default TileEntity getTileEntity(int x, int y, int z) {
        return getBlockEntity(new BlockPos(x, y, z));
    }

    @Override
    default boolean isAirBlock(int x, int y, int z) {
        return getBlock(x, y, z).isAir(this, x, y, z);
    }

    @Override
    default int getLightBrightnessForSkyBlocks(int x, int y, int z, int block) {
        return behind().getLightBrightnessForSkyBlocks(x, y, z, block);
    }

    @Override
    default int isBlockProvidingPowerTo(int x, int y, int z, int side) {
        return getBlock(x, y, z).isProvidingStrongPower(this, x, y, z, side);
    }

    @Override
    default BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return behind().getBiomeGenForCoords(x, z);
    }

    @Override
    default int getHeight() {
        return behind().getHeight();
    }

    @Override
    default boolean extendedLevelsInChunkCache() {
        return behind().extendedLevelsInChunkCache();
    }

    @Override
    default boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean unloaded) {
        return getBlock(x, y, z).isSideSolid(this, x, y, z, side);
    }

    @Override
    default float getShade(Direction face, boolean shade) {
        return behind().getShade(face, shade);
    }
}
