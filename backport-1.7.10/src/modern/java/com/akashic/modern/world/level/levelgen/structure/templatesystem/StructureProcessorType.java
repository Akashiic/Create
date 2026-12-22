package com.akashic.modern.world.level.levelgen.structure.templatesystem;

import com.mojang.serialization.MapCodec;

public interface StructureProcessorType<P extends StructureProcessor> {

    MapCodec<P> codec();
}
