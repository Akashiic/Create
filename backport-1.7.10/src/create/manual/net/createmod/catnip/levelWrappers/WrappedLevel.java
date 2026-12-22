package net.createmod.catnip.levelWrappers;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.virtual.VirtualLevel;
import com.akashic.modern.world.ticks.LevelTicks;
import com.akashic.modern.world.ticks.TickPriority;

/** Mundo que repassa blocos, entidades e atualizações a outro. As filhas trocam só o que interessa a elas. */
public class WrappedLevel extends VirtualLevel {

    protected World level;

    public WrappedLevel(World level) {
        super(level);
        this.level = level;
    }

    public World getLevel() {
        return level;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return level.getBlockState(pos);
    }

    @Override
    public TileEntity getBlockEntity(BlockPos pos) {
        return level.getBlockEntity(pos);
    }

    @Override
    public boolean setBlock(BlockPos pos, BlockState newState, int flags) {
        return level.setBlock(pos, newState, flags);
    }

    @Override
    public void setBlockEntity(TileEntity be) {
        level.setBlockEntity(be);
    }

    @Override
    public void removeBlockEntity(BlockPos pos) {
        level.removeBlockEntity(pos);
    }

    @Override
    public void blockEntityChanged(BlockPos pos) {
        level.blockEntityChanged(pos);
    }

    @Override
    public boolean hasChunk(int x, int z) {
        return level.hasChunk(x, z);
    }

    @Override
    public int getHeightValue(int x, int z) {
        return level.getHeightValue(x, z);
    }

    @Override
    public int getBrightness(EnumSkyBlock layer, BlockPos pos) {
        return level.getBrightness(layer, pos);
    }

    @Override
    public int getRawBrightness(BlockPos pos, int darken) {
        return level.getRawBrightness(pos, darken);
    }

    @Override
    public int getMaxLocalRawBrightness(BlockPos pos) {
        return 15;
    }

    @Override
    public void sendBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags) {
        level.sendBlockUpdated(pos, oldState, newState, flags);
    }

    @Override
    public LevelTicks<Block> getBlockTicks() {
        return level.getBlockTicks();
    }

    @Override
    public LevelTicks<Fluid> getFluidTicks() {
        return level.getFluidTicks();
    }

    @Override
    public void scheduleTick(BlockPos pos, Block block, int delay) {
        level.scheduleTick(pos, block, delay);
    }

    @Override
    public void scheduleTick(BlockPos pos, Block block, int delay, TickPriority priority) {
        level.scheduleTick(pos, block, delay, priority);
    }

    @Override
    public void scheduleTick(BlockPos pos, Fluid fluid, int delay) {
        level.scheduleTick(pos, fluid, delay);
    }

    @Override
    public void scheduleTick(BlockPos pos, Fluid fluid, int delay, TickPriority priority) {
        level.scheduleTick(pos, fluid, delay, priority);
    }

    @Override
    public boolean addFreshEntity(Entity entityIn) {
        entityIn.setWorld(level);
        return level.addFreshEntity(entityIn);
    }

    @Override
    public int getUniqueDataId(String key) {
        return level.getUniqueDataId(key);
    }

    @Override
    public BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return level.getBiomeGenForCoords(x, z);
    }

    @Override
    public float getShade(Direction face, boolean shade) {
        return level.getShade(face, shade);
    }
}
