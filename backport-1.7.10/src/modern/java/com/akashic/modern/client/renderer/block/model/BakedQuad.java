package com.akashic.modern.client.renderer.block.model;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import com.akashic.modern.core.Direction;

/**
 * Quatro vértices prontos para desenhar, no mesmo formato do jogo moderno: posição (3 floats), cor, u, v, luz e
 * normal, um int cada.
 */
public class BakedQuad {

    public static final int STRIDE = 8;
    public static final int COLOR = 3;
    public static final int UV = 4;
    public static final int LIGHT = 6;
    public static final int NORMAL = 7;

    protected final int[] vertices;
    protected final int tintIndex;
    protected final Direction direction;
    protected final TextureAtlasSprite sprite;
    private final boolean shade;
    private final boolean ambientOcclusion;

    public BakedQuad(int[] vertices, int tintIndex, Direction direction, TextureAtlasSprite sprite, boolean shade) {
        this(vertices, tintIndex, direction, sprite, shade, true);
    }

    public BakedQuad(int[] vertices, int tintIndex, Direction direction, TextureAtlasSprite sprite, boolean shade,
        boolean ambientOcclusion) {
        this.vertices = vertices;
        this.tintIndex = tintIndex;
        this.direction = direction;
        this.sprite = sprite;
        this.shade = shade;
        this.ambientOcclusion = ambientOcclusion;
    }

    public int[] getVertices() {
        return vertices;
    }

    public float x(int vertex) {
        return Float.intBitsToFloat(vertices[vertex * STRIDE]);
    }

    public float y(int vertex) {
        return Float.intBitsToFloat(vertices[vertex * STRIDE + 1]);
    }

    public float z(int vertex) {
        return Float.intBitsToFloat(vertices[vertex * STRIDE + 2]);
    }

    /** Cor do vértice, do byte mais baixo para o mais alto: vermelho, verde, azul e opacidade. */
    public int color(int vertex) {
        return vertices[vertex * STRIDE + COLOR];
    }

    public float u(int vertex) {
        return Float.intBitsToFloat(vertices[vertex * STRIDE + UV]);
    }

    public float v(int vertex) {
        return Float.intBitsToFloat(vertices[vertex * STRIDE + UV + 1]);
    }

    public int light(int vertex) {
        return vertices[vertex * STRIDE + LIGHT];
    }

    /** Normal empacotada, ou 0 quando vale a de {@link #getDirection()}. */
    public int normal(int vertex) {
        return vertices[vertex * STRIDE + NORMAL];
    }

    public static int packNormal(float x, float y, float z) {
        return (Math.round(x * 127) & 0xFF) | (Math.round(y * 127) & 0xFF) << 8 | (Math.round(z * 127) & 0xFF) << 16;
    }

    public boolean isTinted() {
        return tintIndex != -1;
    }

    public int getTintIndex() {
        return tintIndex;
    }

    public Direction getDirection() {
        return direction;
    }

    public TextureAtlasSprite getSprite() {
        return sprite;
    }

    public boolean isShade() {
        return shade;
    }

    public boolean hasAmbientOcclusion() {
        return ambientOcclusion;
    }
}
