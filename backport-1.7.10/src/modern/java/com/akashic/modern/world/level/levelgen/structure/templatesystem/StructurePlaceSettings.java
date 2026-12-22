package com.akashic.modern.world.level.levelgen.structure.templatesystem;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.block.Mirror;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.levelgen.structure.BoundingBox;

/** Como pôr uma estrutura no mundo. */
public class StructurePlaceSettings {

    private Mirror mirror = Mirror.NONE;
    private Rotation rotation = Rotation.NONE;
    private BlockPos rotationPivot = BlockPos.ZERO;
    private boolean ignoreEntities;
    private boolean knownShape;
    private boolean waterlogging = true;
    private BoundingBox boundingBox;
    private Random random;
    private final List<StructureProcessor> processors = new ArrayList<>();

    public StructurePlaceSettings copy() {
        StructurePlaceSettings copy = new StructurePlaceSettings();
        copy.mirror = mirror;
        copy.rotation = rotation;
        copy.rotationPivot = rotationPivot;
        copy.ignoreEntities = ignoreEntities;
        copy.knownShape = knownShape;
        copy.waterlogging = waterlogging;
        copy.boundingBox = boundingBox;
        copy.random = random;
        copy.processors.addAll(processors);
        return copy;
    }

    public StructurePlaceSettings setMirror(Mirror mirror) {
        this.mirror = mirror;
        return this;
    }

    public StructurePlaceSettings setRotation(Rotation rotation) {
        this.rotation = rotation;
        return this;
    }

    public StructurePlaceSettings setRotationPivot(BlockPos pivot) {
        rotationPivot = pivot;
        return this;
    }

    public StructurePlaceSettings setIgnoreEntities(boolean ignore) {
        ignoreEntities = ignore;
        return this;
    }

    public StructurePlaceSettings setBoundingBox(BoundingBox box) {
        boundingBox = box;
        return this;
    }

    public StructurePlaceSettings setRandom(Random random) {
        this.random = random;
        return this;
    }

    /** Verdadeiro para não reconectar cercas, vidraças e afins aos vizinhos. */
    public StructurePlaceSettings setKnownShape(boolean known) {
        knownShape = known;
        return this;
    }

    public StructurePlaceSettings addProcessor(StructureProcessor processor) {
        processors.add(processor);
        return this;
    }

    public StructurePlaceSettings clearProcessors() {
        processors.clear();
        return this;
    }

    public Mirror getMirror() {
        return mirror;
    }

    public Rotation getRotation() {
        return rotation;
    }

    public BlockPos getRotationPivot() {
        return rotationPivot;
    }

    public boolean isIgnoreEntities() {
        return ignoreEntities;
    }

    public boolean getKnownShape() {
        return knownShape;
    }

    public boolean shouldApplyWaterlogging() {
        return waterlogging;
    }

    public BoundingBox getBoundingBox() {
        return boundingBox;
    }

    public List<StructureProcessor> getProcessors() {
        return processors;
    }

    /** Sorteios da estrutura: os do chamador ou, sem eles, sempre os mesmos para a mesma posição. */
    public Random getRandom(BlockPos pos) {
        if (random != null) return random;
        return pos == null ? new Random() : new Random(Mth.getSeed(pos));
    }
}
