package com.akashic.modern.client.gui.font.glyphs;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;

/** Espaço: ocupa lugar e não desenha nada. */
public final class EmptyGlyph extends BakedGlyph {

    public static final EmptyGlyph INSTANCE = new EmptyGlyph();

    EmptyGlyph() {}

    @Override
    public void render(boolean italic, float x, float y, Matrix4f pose, VertexConsumer buffer, float r, float g,
        float b, float a, int light) {}
}
