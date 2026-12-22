package com.akashic.modern.compat.neostates;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.LiquidBlockContainer;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.material.WaterBridge;

/**
 * Guarda a água dos blocos do port na camada da NeoStates, que já cuida de salvar, mandar ao cliente, escoar, desenhar e
 * molhar quem está dentro. Os métodos são achados pelo nome, para o port abrir também sem ela.
 */
public final class NeoStatesWater implements WaterBridge {

    private static final String API = "com.akashic.neostates.api.NeoStates";
    private static final byte HOLDS = 2;
    private static final byte REFUSES = 1;

    private final MethodHandle isWaterAt;
    private final MethodHandle setWaterlogged;
    private final MethodHandle setLayer;
    private final MethodHandle schedule;
    private final MethodHandle mark;

    private NeoStatesWater() throws ReflectiveOperationException {
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();
        Class<?> api = Class.forName(API);
        isWaterAt = lookup.findStatic(
            api,
            "isWaterAt",
            MethodType.methodType(boolean.class, IBlockAccess.class, int.class, int.class, int.class));
        setWaterlogged = lookup.findStatic(
            api,
            "setWaterlogged",
            MethodType.methodType(boolean.class, World.class, int.class, int.class, int.class, boolean.class));
        setLayer = lookup.findStatic(
            Class.forName("com.akashic.neostates.water.WaterLayer"),
            "set",
            MethodType.methodType(boolean.class, Chunk.class, int.class, int.class, int.class, boolean.class));
        schedule = lookup.findStatic(
            Class.forName("com.akashic.neostates.water.WaterTicks"),
            "schedule",
            MethodType.methodType(void.class, World.class, int.class, int.class, int.class));
        mark = lookup.findVirtual(
            Class.forName("com.akashic.neostates.water.HolderFlag"),
            "neostates$holder",
            MethodType.methodType(void.class, byte.class))
            .asType(MethodType.methodType(void.class, Block.class, byte.class));
    }

    public static void install() throws ReflectiveOperationException {
        WaterBridge.install(new NeoStatesWater());
    }

    @Override
    public void declare(Block block, boolean holds) {
        try {
            mark.invokeExact(block, holds ? HOLDS : REFUSES);
        } catch (Throwable e) {
            throw failure(e);
        }
    }

    @Override
    public boolean isWaterlogged(IBlockAccess level, BlockPos pos) {
        try {
            return (boolean) isWaterAt.invokeExact(level, pos.getX(), pos.getY(), pos.getZ());
        } catch (Throwable e) {
            throw failure(e);
        }
    }

    @Override
    public void setWaterlogged(World level, BlockPos pos, boolean waterlogged) {
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        try {
            if (!level.isRemote) {
                boolean changed = (boolean) setWaterlogged.invokeExact(level, x, y, z, waterlogged);
            } else if (level.blockExists(x, y, z)
                && (boolean) setLayer.invokeExact(level.getChunkFromBlockCoords(x, z), x, y, z, waterlogged)) {
                    level.markBlockForUpdate(x, y, z);
                }
        } catch (Throwable e) {
            throw failure(e);
        }
    }

    @Override
    public void scheduleTick(World level, BlockPos pos, int delay) {
        if (!isWaterlogged(level, pos)) return;
        try {
            schedule.invokeExact(level, pos.getX(), pos.getY(), pos.getZ());
        } catch (Throwable e) {
            throw failure(e);
        }
    }

    private static RuntimeException failure(Throwable e) {
        if (e instanceof Error error) throw error;
        return e instanceof RuntimeException runtime ? runtime : new IllegalStateException(e);
    }

    // Chamados pelos mixins na NeoStates

    /** Se a face {@code side} do bloco do port em {@code pos} tapa a passagem da água. */
    public static boolean closed(World level, BlockPos pos, int side) {
        return level.getBlockState(pos)
            .getCollisionShape(level, pos)
            .isFaceFull(Direction.from3DDataValue(side));
    }

    /** Duas fontes vizinhas enchem o bloco, se o estado dele aceitar. A fogueira, por exemplo, se apaga. */
    public static boolean fill(World level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof LiquidBlockContainer container
            && container.canPlaceLiquid(null, level, pos, state, Fluids.WATER)
            && container.placeLiquid(level, pos, state, Fluids.WATER.getSource(false));
    }

    public static boolean isOurs(Block block) {
        return block instanceof ModernBlock;
    }
}
