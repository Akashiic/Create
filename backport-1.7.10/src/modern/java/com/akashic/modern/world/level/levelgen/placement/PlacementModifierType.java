package com.akashic.modern.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;

public interface PlacementModifierType<P extends PlacementModifier> {

    MapCodec<P> codec();
}
