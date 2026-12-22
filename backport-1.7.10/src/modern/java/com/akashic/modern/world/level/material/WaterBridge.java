package com.akashic.modern.world.level.material;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;

/** Quem guarda a água dentro dos blocos. O port instala a NeoStates; sem ela, nenhum bloco fica alagado. */
public interface WaterBridge {

    WaterBridge NONE = new WaterBridge() {

        @Override
        public boolean isWaterlogged(IBlockAccess level, BlockPos pos) {
            return false;
        }

        @Override
        public void setWaterlogged(World level, BlockPos pos, boolean waterlogged) {}
    };

    boolean isWaterlogged(IBlockAccess level, BlockPos pos);

    void setWaterlogged(World level, BlockPos pos, boolean waterlogged);

    /** Agenda o escoamento da água guardada em {@code pos}. Não faz nada se não houver água ali. */
    default void scheduleTick(World level, BlockPos pos, int delay) {}

    /** Avisa se o bloco pode guardar água. Vale para todos os estados dele; cada estado ainda pode recusar. */
    default void declare(Block block, boolean holds) {}

    static WaterBridge get() {
        return Holder.instance;
    }

    static void install(WaterBridge bridge) {
        Holder.instance = bridge;
    }

    final class Holder {

        private static volatile WaterBridge instance = NONE;

        private Holder() {}
    }
}
