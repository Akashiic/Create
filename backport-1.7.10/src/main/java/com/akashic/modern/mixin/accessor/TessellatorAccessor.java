package com.akashic.modern.mixin.accessor;

import net.minecraft.client.renderer.Tessellator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Tessellator.class)
public interface TessellatorAccessor {

    @Accessor("isDrawing")
    boolean modern$isDrawing();

    @Accessor("isDrawing")
    void modern$setDrawing(boolean v);

    @Accessor("rawBuffer")
    int[] modern$getRawBuffer();

    @Accessor("rawBufferIndex")
    int modern$getRawBufferIndex();

    @Accessor("rawBufferIndex")
    void modern$setRawBufferIndex(int v);

    @Accessor("vertexCount")
    int modern$getVertexCount();

    @Accessor("vertexCount")
    void modern$setVertexCount(int v);

    @Accessor("addedVertices")
    int modern$getAddedVertices();

    @Accessor("addedVertices")
    void modern$setAddedVertices(int v);

    @Accessor("hasColor")
    boolean modern$hasColor();

    @Accessor("hasColor")
    void modern$setHasColor(boolean v);

    @Accessor("hasTexture")
    boolean modern$hasTexture();

    @Accessor("hasTexture")
    void modern$setHasTexture(boolean v);

    @Accessor("hasBrightness")
    boolean modern$hasBrightness();

    @Accessor("hasBrightness")
    void modern$setHasBrightness(boolean v);

    @Accessor("hasNormals")
    boolean modern$hasNormals();

    @Accessor("hasNormals")
    void modern$setHasNormals(boolean v);

    @Accessor("color")
    int modern$getColor();

    @Accessor("color")
    void modern$setColor(int v);

    @Accessor("brightness")
    int modern$getBrightness();

    @Accessor("brightness")
    void modern$setBrightness(int v);

    @Accessor("xOffset")
    double modern$getXOffset();

    @Accessor("yOffset")
    double modern$getYOffset();

    @Accessor("zOffset")
    double modern$getZOffset();

    @Invoker("reset")
    void modern$reset();
}
