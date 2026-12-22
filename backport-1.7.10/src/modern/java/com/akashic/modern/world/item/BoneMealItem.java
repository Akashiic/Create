package com.akashic.modern.world.item;

import net.minecraft.item.ItemDye;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;

/** Partículas da farinha de osso. O item em si é o {@link ItemDye} do 1.7.10. */
public final class BoneMealItem {

    private BoneMealItem() {}

    public static void addGrowthParticles(World level, BlockPos pos, int count) {
        // O método do 1.7.10 só existe no cliente, que é onde as partículas aparecem.
        if (level.isRemote) ItemDye.func_150918_a(level, pos.getX(), pos.getY(), pos.getZ(), count);
    }
}
