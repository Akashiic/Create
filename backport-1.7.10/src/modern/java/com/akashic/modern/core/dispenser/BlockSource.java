package com.akashic.modern.core.dispenser;

import net.minecraft.dispenser.IBlockSource;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;

/**
 * O ejetor que está soltando um item. Serve também de {@link IBlockSource}, para chamar os comportamentos do 1.7.10.
 *
 * @param blockEntity o ejetor, ou {@code null} se quem ejeta é uma estrutura em movimento
 */
public record BlockSource(WorldServer level, BlockPos pos, BlockState state, TileEntity blockEntity)
    implements IBlockSource {

    public static BlockSource of(IBlockSource source) {
        if (source instanceof BlockSource modern) return modern;
        BlockPos pos = new BlockPos(source.getXInt(), source.getYInt(), source.getZInt());
        World level = source.getWorld();
        return new BlockSource((WorldServer) level, pos, level.getBlockState(pos), source.getBlockTileEntity());
    }

    public Vec3 center() {
        return pos.getCenter();
    }

    @Override
    public World getWorld() {
        return level;
    }

    @Override
    public double getX() {
        return pos.getX() + 0.5;
    }

    @Override
    public double getY() {
        return pos.getY() + 0.5;
    }

    @Override
    public double getZ() {
        return pos.getZ() + 0.5;
    }

    @Override
    public int getXInt() {
        return pos.getX();
    }

    @Override
    public int getYInt() {
        return pos.getY();
    }

    @Override
    public int getZInt() {
        return pos.getZ();
    }

    @Override
    public int getBlockMetadata() {
        return state.getMeta();
    }

    @Override
    public TileEntity getBlockTileEntity() {
        return blockEntity;
    }
}
