package dev.engine_room.flywheel.lib.model.baked;

import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;

/** Um único bloco, no resto ar. */
public class SinglePosVirtualBlockGetter extends VirtualBlockGetter {

    private BlockPos pos = BlockPos.ZERO;
    private BlockState blockState = Blocks.AIR.defaultBlockState();
    private TileEntity blockEntity;

    public SinglePosVirtualBlockGetter(int blockLight, int skyLight) {
        super(blockLight, skyLight);
    }

    public static SinglePosVirtualBlockGetter createFullDark() {
        return new SinglePosVirtualBlockGetter(0, 0);
    }

    public static SinglePosVirtualBlockGetter createFullBright() {
        return new SinglePosVirtualBlockGetter(15, 15);
    }

    public SinglePosVirtualBlockGetter pos(BlockPos pos) {
        this.pos = pos;
        return this;
    }

    public SinglePosVirtualBlockGetter blockState(BlockState state) {
        blockState = state;
        return this;
    }

    public SinglePosVirtualBlockGetter blockEntity(TileEntity be) {
        blockEntity = be;
        return this;
    }

    @Override
    public BlockState getBlockState(BlockPos at) {
        return at.equals(pos) ? blockState : Blocks.AIR.defaultBlockState();
    }

    @Override
    public TileEntity getTileEntity(int x, int y, int z) {
        return new BlockPos(x, y, z).equals(pos) ? blockEntity : null;
    }
}
