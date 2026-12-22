package net.createmod.catnip.levelWrappers;

import java.util.function.BiFunction;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Mundo com alguns blocos trocados, para mirar através deles. No original não é um mundo inteiro, mas os blocos do
 * 1.7.10 pedem um para dizer a sua forma.
 */
public class RayTraceLevel extends WrappedLevel {

    private final BiFunction<BlockPos, BlockState, BlockState> stateGetter;

    public RayTraceLevel(World template, BiFunction<BlockPos, BlockState, BlockState> stateGetter) {
        super(template);
        this.stateGetter = stateGetter;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return stateGetter.apply(pos, level.getBlockState(pos));
    }

    @Override
    public boolean setBlock(BlockPos pos, BlockState newState, int flags) {
        return false;
    }

    @Override
    public void setBlockEntity(TileEntity be) {}

    @Override
    public void removeBlockEntity(BlockPos pos) {}
}
