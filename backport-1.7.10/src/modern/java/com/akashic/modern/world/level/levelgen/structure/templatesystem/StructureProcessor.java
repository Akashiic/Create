package com.akashic.modern.world.level.levelgen.structure.templatesystem;

import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureEntityInfo;

/** Altera ou descarta blocos e entidades na hora de pôr uma estrutura no mundo. */
public abstract class StructureProcessor {

    /**
     * @param raw    o bloco como está na estrutura
     * @param placed o mesmo bloco já na posição do mundo
     * @return o que pôr, ou {@code null} para pular
     */
    public StructureBlockInfo process(World level, BlockPos offset, BlockPos pivot, StructureBlockInfo raw,
        StructureBlockInfo placed, StructurePlaceSettings settings, StructureTemplate template) {
        return placed;
    }

    /** Como {@link #process}, para entidades. */
    public StructureEntityInfo processEntity(World level, BlockPos offset, StructureEntityInfo raw,
        StructureEntityInfo placed, StructurePlaceSettings settings, StructureTemplate template) {
        return placed;
    }

    protected abstract StructureProcessorType<?> getType();
}
