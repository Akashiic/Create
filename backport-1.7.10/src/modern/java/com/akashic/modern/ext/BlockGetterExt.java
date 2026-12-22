package com.akashic.modern.ext;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.WaterBridge;
import net.minecraft.world.World;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.neoforge.common.world.AuxiliaryLightManager;

/** Métodos do jogo moderno acrescentados a {@link IBlockAccess}. */
public interface BlockGetterExt {

    default BlockState getBlockState(BlockPos pos) {
        IBlockAccess self = (IBlockAccess) this;
        Block block = self.getBlock(pos.getX(), pos.getY(), pos.getZ());
        int meta = self.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ());
        if (block instanceof ModernBlock modern && modern.getStateDefinition().isWaterloggable())
            return modern.getStateDefinition().get(meta, WaterBridge.get().isWaterlogged(self, pos));
        return BlockState.of(block, meta);
    }

    default FluidState getFluidState(BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    default TileEntity getBlockEntity(BlockPos pos) {
        return ((IBlockAccess) this).getTileEntity(pos.getX(), pos.getY(), pos.getZ());
    }

    /** Quanto a face é escurecida pela direção para onde aponta. */
    default float getShade(Direction face, boolean shade) {
        if (!shade) return 1;
        return switch (face) {
            case DOWN -> 0.5F;
            case UP -> 1;
            case NORTH, SOUTH -> 0.8F;
            case WEST, EAST -> 0.6F;
        };
    }

    default boolean isEmptyBlock(BlockPos pos) {
        return ((IBlockAccess) this).isAirBlock(pos.getX(), pos.getY(), pos.getZ());
    }

    default int getMinBuildHeight() {
        return 0;
    }

    default int getMaxBuildHeight() {
        return this instanceof World world ? world.getHeight() : 256;
    }

    /** Luz de blocos cuja intensidade depende da entidade deles, ou {@code null} se este mundo não a guarda. */
    default AuxiliaryLightManager getAuxLightManager(BlockPos pos) {
        return this instanceof World world ? AuxiliaryLightManager.of(world, pos) : null;
    }

    default ModelData getModelData(BlockPos pos) {
        TileEntity be = getBlockEntity(pos);
        return be == null ? ModelData.EMPTY : be.getModelData();
    }
}
