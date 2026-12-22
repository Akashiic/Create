package com.akashic.modern.neoforge.common.util;

import java.util.Objects;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.level.block.state.BlockState;

/** O que havia numa posição antes de uma mudança, para desfazê-la se alguém a proibir. */
public class BlockSnapshot {

    private final ResourceKey<World> dim;
    private final World level;
    private final BlockPos pos;
    private final BlockState block;
    private final int flags;
    @Nullable
    private final NBTTagCompound nbt;

    private BlockSnapshot(ResourceKey<World> dim, World level, BlockPos pos, BlockState block,
        @Nullable NBTTagCompound nbt, int flags) {
        this.dim = dim;
        this.level = level;
        this.pos = pos.immutable();
        this.block = block;
        this.nbt = nbt;
        this.flags = flags;
    }

    public static BlockSnapshot create(ResourceKey<World> dim, World level, BlockPos pos) {
        return create(dim, level, pos, LevelExt.UPDATE_ALL);
    }

    public static BlockSnapshot create(ResourceKey<World> dim, World level, BlockPos pos, int flags) {
        TileEntity be = level.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
        NBTTagCompound tag = null;
        if (be != null) be.writeToNBT(tag = new NBTTagCompound());
        return new BlockSnapshot(dim, level, pos, level.getBlockState(pos), tag, flags);
    }

    /** O mesmo registro, no formato em que o Forge 1.7.10 o guarda. */
    public static BlockSnapshot of(net.minecraftforge.common.util.BlockSnapshot legacy) {
        return new BlockSnapshot(
            legacy.world.dimension(),
            legacy.world,
            new BlockPos(legacy.x, legacy.y, legacy.z),
            BlockState.of(legacy.getReplacedBlock(), legacy.meta),
            savedTag(legacy),
            legacy.flag);
    }

    /** O Forge guarda os dados da entidade de bloco num campo privado, mas os entrega ao gravar. */
    @Nullable
    private static NBTTagCompound savedTag(net.minecraftforge.common.util.BlockSnapshot legacy) {
        NBTTagCompound saved = new NBTTagCompound();
        legacy.writeToNBT(saved);
        return saved.hasKey("tileEntity") ? saved.getCompoundTag("tileEntity") : null;
    }

    public net.minecraftforge.common.util.BlockSnapshot toLegacy() {
        return new net.minecraftforge.common.util.BlockSnapshot(
            level,
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            block.getBlock(),
            block.getMeta(),
            nbt);
    }

    public World getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public int getFlags() {
        return flags;
    }

    @Nullable
    public NBTTagCompound getTag() {
        return nbt;
    }

    /** O estado registrado, que pode não ser mais o do mundo. */
    public BlockState getState() {
        return block;
    }

    public BlockState getCurrentState() {
        return level.getBlockState(pos);
    }

    /** Devolve o mundo ao que era, com os avisos de quando foi registrado. */
    public boolean restore() {
        return restore(flags);
    }

    public boolean restore(int flags) {
        return restoreToLocation(level, pos, flags);
    }

    public boolean restoreToLocation(World level, BlockPos pos, int flags) {
        // Enquanto isto vale o Forge não deixa itens caírem, o que duplicaria os do bloco desfeito.
        boolean before = level.restoringBlockSnapshots;
        level.restoringBlockSnapshots = true;
        try {
            if (level.getBlockState(pos) != block && !level.setBlock(pos, block, flags)) return false;
            if (nbt != null) {
                TileEntity be = level.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
                if (be != null) {
                    NBTTagCompound moved = (NBTTagCompound) nbt.copy();
                    moved.setInteger("x", pos.getX());
                    moved.setInteger("y", pos.getY());
                    moved.setInteger("z", pos.getZ());
                    be.readFromNBT(moved);
                    be.markDirty();
                    level.markBlockForUpdate(pos.getX(), pos.getY(), pos.getZ());
                }
            }
            return true;
        } finally {
            level.restoringBlockSnapshots = before;
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof BlockSnapshot s && s.dim == dim
            && s.pos.equals(pos)
            && s.block == block
            && s.flags == flags
            && Objects.equals(s.nbt, nbt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dim, pos, block, flags, nbt);
    }

    @Override
    public String toString() {
        return "BlockSnapshot[" + dim + ", " + pos + ", " + block + ", " + nbt + "]";
    }
}
