package com.akashic.modern.world.level.dimension;

import net.minecraft.world.WorldProvider;

/** Regras de uma dimensão. */
public record DimensionType(boolean ultraWarm, boolean natural, boolean hasSkyLight, boolean hasCeiling, int minY,
    int height, int logicalHeight) {

    public static DimensionType of(WorldProvider provider) {
        return new DimensionType(
            provider.isHellWorld,
            provider.isSurfaceWorld(),
            !provider.hasNoSky,
            provider.isHellWorld,
            0,
            provider.getHeight(),
            provider.getActualHeight());
    }
}
