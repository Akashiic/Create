package com.akashic.modern.world.level.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.level.block.state.properties.RailShape;

/**
 * O trilho que os carrinhos e os trilhos do 1.7.10 veem no lugar de um da camada, que não herda de
 * {@link BlockRailBase}. Nunca está no mundo: responde o que o trilho de verdade, naquela posição, responderia.
 */
public final class LegacyRail extends BlockRailBase {

    private static final LegacyRail INSTANCE = new LegacyRail();

    private LegacyRail() {
        // Os da camada guardam a energia fora da forma, então aqui a forma nunca vem misturada.
        super(false);
    }

    public static boolean isModern(Block block) {
        return block instanceof BaseRailBlock;
    }

    /** O bloco como o código do 1.7.10 consegue usar. */
    public static Block view(Block block) {
        return isModern(block) ? INSTANCE : block;
    }

    public static float maxSpeed(BlockState state, World level, BlockPos pos, EntityMinecart cart) {
        if (state.getBlock() instanceof BaseRailBlock rail) return rail.getRailMaxSpeed(state, level, pos, cart);
        // Os nomes dos parâmetros dizem outra ordem, mas é assim que o jogo chama.
        return ((BlockRailBase) state.getBlock()).getRailMaxSpeed(level, cart, pos.getX(), pos.getY(), pos.getZ());
    }

    /** Muda a forma de um trilho da camada, dada pelo número do 1.7.10. */
    public static boolean setShape(World level, int x, int y, int z, int shape, int flags) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        Property<RailShape> property = ((BaseRailBlock) state.getBlock()).getShapeProperty();
        RailShape wanted = RailShape.values()[shape];
        return property.getPossibleValues()
            .contains(wanted) && level.setBlock(pos, state.setValue(property, wanted), flags);
    }

    private static BlockState at(IBlockAccess level, BlockPos pos) {
        return level.getBlockState(pos);
    }

    private static BaseRailBlock rail(BlockState state) {
        return (BaseRailBlock) state.getBlock();
    }

    @Override
    public int getBasicRailMetadata(IBlockAccess level, EntityMinecart cart, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = at(level, pos);
        return rail(state).getRailDirection(state, level, pos, cart)
            .ordinal();
    }

    @Override
    public float getRailMaxSpeed(World level, EntityMinecart cart, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        return maxSpeed(at(level, pos), level, pos, cart);
    }

    @Override
    public void onMinecartPass(World level, EntityMinecart cart, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = at(level, pos);
        rail(state).onMinecartPass(state, level, pos, cart);
    }

    @Override
    public boolean isFlexibleRail(IBlockAccess level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = at(level, pos);
        return rail(state).isFlexibleRail(state, level, pos);
    }

    @Override
    public boolean canMakeSlopes(IBlockAccess level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = at(level, pos);
        return rail(state).canMakeSlopes(state, level, pos);
    }
}
