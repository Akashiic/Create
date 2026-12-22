package dev.engine_room.flywheel.lib.model.baked;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;

public class EmptyVirtualBlockGetter extends VirtualBlockGetter {

    public static final EmptyVirtualBlockGetter FULL_BRIGHT = new EmptyVirtualBlockGetter(15, 15);
    public static final EmptyVirtualBlockGetter FULL_DARK = new EmptyVirtualBlockGetter(0, 0);

    public EmptyVirtualBlockGetter(int blockLight, int skyLight) {
        super(blockLight, skyLight);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return Blocks.AIR.defaultBlockState();
    }
}
