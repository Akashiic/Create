package com.akashic.modern.world.level.block.kind;

import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.RailShape;

/** Papel de trilho: vale para o da camada e para o do 1.7.10, que não herda dele. */
public interface BaseRailBlock {

    /** Só chega a ser chamado nos trilhos do 1.7.10 e de outros mods; o da camada tem o seu. */
    default RailShape getRailDirection(BlockState state, IBlockAccess level, BlockPos pos, EntityMinecart cart) {
        int shape = ((BlockRailBase) this).getBasicRailMetadata(level, cart, pos.getX(), pos.getY(), pos.getZ());
        RailShape[] shapes = RailShape.values();
        return shape >= 0 && shape < shapes.length ? shapes[shape] : RailShape.NORTH_SOUTH;
    }
}
