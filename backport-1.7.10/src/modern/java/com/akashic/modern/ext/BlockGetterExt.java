package com.akashic.modern.ext;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.neoforge.common.world.AuxiliaryLightManager;
import com.akashic.modern.world.level.ColorResolver;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.material.WaterBridge;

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
        FluidState fluid = getBlockState(pos).getFluidState();
        // A NeoStates também alaga blocos do próprio jogo, que não têm onde dizer isso no estado.
        if (fluid.isEmpty() && WaterBridge.get().isWaterlogged((IBlockAccess) this, pos)) return Fluids.WATER.getSource(false);
        return fluid;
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

    /** Média das cores dos biomas em volta, no mesmo quadrado de 3 por 3 que a grama do 1.7.10 usa. */
    default int getBlockTint(BlockPos pos, ColorResolver resolver) {
        int red = 0, green = 0, blue = 0;
        for (int x = pos.getX() - 1; x <= pos.getX() + 1; x++) for (int z = pos.getZ() - 1; z <= pos.getZ() + 1; z++) {
            int color = resolver.getColor(((IBlockAccess) this).getBiomeGenForCoords(x, z), x, z);
            red += color >> 16 & 255;
            green += color >> 8 & 255;
            blue += color & 255;
        }
        return red / 9 << 16 | green / 9 << 8 | blue / 9;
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

    /** Luz que as entidades de bloco anotam; {@code null} fora do que está carregado. */
    default AuxiliaryLightManager getAuxLightManager(BlockPos pos) {
        return AuxiliaryLightManager.of((IBlockAccess) this, pos);
    }

    default ModelData getModelData(BlockPos pos) {
        TileEntity be = getBlockEntity(pos);
        return be == null ? ModelData.EMPTY : be.getModelData();
    }
}
