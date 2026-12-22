package net.createmod.catnip.levelWrappers;

import java.util.HashMap;

import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/** Mundo vazio que anota os blocos que alguém poria. */
public class PlacementSimulationServerLevel extends WrappedServerLevel {

    public HashMap<BlockPos, BlockState> blocksAdded;

    public PlacementSimulationServerLevel(World wrapped) {
        super(wrapped);
        blocksAdded = new HashMap<>();
    }

    public void clear() {
        blocksAdded.clear();
    }

    @Override
    public boolean setBlock(BlockPos pos, BlockState newState, int flags) {
        blocksAdded.put(pos.immutable(), newState);
        return true;
    }

    @Override
    public boolean setBlockAndUpdate(BlockPos pos, BlockState state) {
        return setBlock(pos, state, 0);
    }

    @Override
    public boolean hasChunk(int x, int z) {
        return true;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        BlockState added = blocksAdded.get(pos);
        return added != null ? added : Blocks.air.defaultBlockState();
    }

    @Override
    public TileEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public void setBlockEntity(TileEntity be) {}

    @Override
    public void removeBlockEntity(BlockPos pos) {}

    @Override
    public void blockEntityChanged(BlockPos pos) {}
}
