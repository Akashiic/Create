package com.akashic.modern.world.level.block.kind;

import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.ext.BlockExt;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.level.block.state.properties.RailShape;

/** Papel de trilho: vale para o da camada e para o do 1.7.10, que não herda dele. */
public interface BaseRailBlock extends BlockExt {

    /** O trilho reto e os que recebem energia não fazem curva, e por isso têm outra propriedade. */
    default Property<RailShape> getShapeProperty() {
        return ((BlockRailBase) this).isPowered() ? BlockStateProperties.RAIL_SHAPE_STRAIGHT
            : BlockStateProperties.RAIL_SHAPE;
    }

    /**
     * Só chega a ser chamado nos trilhos do 1.7.10 e de outros mods; o da camada tem o seu. No moderno a resposta sai
     * do estado, e o acoplamento do Create conta com isso: ele pergunta com a posição do bloco debaixo do trilho.
     */
    default RailShape getRailDirection(BlockState state, IBlockAccess level, BlockPos pos, EntityMinecart cart) {
        BlockRailBase rail = (BlockRailBase) this;
        int shape = level.getBlock(pos.getX(), pos.getY(), pos.getZ()) == rail
            ? rail.getBasicRailMetadata(level, cart, pos.getX(), pos.getY(), pos.getZ())
            : rail.isPowered() ? state.getMeta() & 7 : state.getMeta();
        RailShape[] shapes = RailShape.values();
        return shape >= 0 && shape < shapes.length ? shapes[shape] : RailShape.NORTH_SOUTH;
    }
}
