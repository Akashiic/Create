package com.akashic.modern.neoforge.common.world;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.core.BlockPos;

import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;

/**
 * Luz dos blocos em que ela depende da entidade de bloco. Quem desenha o mundo pode estar em outra linha de execução, onde
 * ler a entidade não é seguro, então ela anota aqui quanto brilha. Cada pedaço do mundo tem um, que não é gravado: a
 * entidade anota de novo quando carrega, nos dois lados.
 */
public final class AuxiliaryLightManager {

    /** Implementada por {@link Chunk}. */
    public interface Holder {

        AuxiliaryLightManager port$auxiliaryLight();
    }

    private final Chunk chunk;
    private final Long2IntMap lights = new Long2IntOpenHashMap();

    public AuxiliaryLightManager(Chunk chunk) {
        this.chunk = chunk;
    }

    /** @return {@code null} fora do que está carregado */
    @Nullable
    public static AuxiliaryLightManager of(IBlockAccess level, BlockPos pos) {
        World world = level instanceof World w ? w : behind(level, pos);
        if (world == null || !world.blockExists(pos.getX(), pos.getY(), pos.getZ())) return null;
        return ((Holder) world.getChunkFromBlockCoords(pos.getX(), pos.getZ())).port$auxiliaryLight();
    }

    /** As cópias do mundo usadas para desenhar não dizem de que mundo são, mas quem anotou a luz diz. */
    private static World behind(IBlockAccess level, BlockPos pos) {
        TileEntity be = level.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
        return be == null ? null : be.getWorldObj();
    }

    public int getLightAt(BlockPos pos) {
        synchronized (lights) {
            return lights.get(pos.asLong());
        }
    }

    public void setLightAt(BlockPos pos, int value) {
        int light = Math.max(0, Math.min(15, value));
        synchronized (lights) {
            int old = light == 0 ? lights.remove(pos.asLong()) : lights.put(pos.asLong(), light);
            if (old == light) return;
        }
        chunk.worldObj.func_147451_t(pos.getX(), pos.getY(), pos.getZ());
    }

    public void removeLightAt(BlockPos pos) {
        setLightAt(pos, 0);
    }

    /** O bloco deste lugar passou a ser outro. O mundo já refaz a luz por causa disso. */
    public void forget(int x, int y, int z) {
        synchronized (lights) {
            if (!lights.isEmpty()) lights.remove(BlockPos.asLong(x, y, z));
        }
    }
}
