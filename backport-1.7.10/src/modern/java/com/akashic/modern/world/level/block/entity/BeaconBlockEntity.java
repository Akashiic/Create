package com.akashic.modern.world.level.block.entity;

import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.Heightmap;

/** O sinalizador do 1.7.10. */
public interface BeaconBlockEntity {

    /** Opacidade que corta o feixe. */
    int OPAQUE = 15;

    /** Se algo entre o sinalizador e o céu corta o feixe. Como no jogo moderno, não depende da pirâmide. */
    default boolean isBeamBlocked() {
        TileEntity self = (TileEntity) this;
        World level = self.getWorldObj();
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, self.xCoord, self.zCoord);
        for (int y = self.yCoord + 1; y < top; y++) {
            BlockPos pos = new BlockPos(self.xCoord, y, self.zCoord);
            BlockState state = level.getBlockState(pos);
            if (state.getLightBlock(level, pos) >= OPAQUE && state.getBlock() != Blocks.bedrock) return true;
        }
        return false;
    }
}
