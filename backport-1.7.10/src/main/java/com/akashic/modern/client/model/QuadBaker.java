package com.akashic.modern.client.model;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;

import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.core.Direction;

/** Transforma as caixas dos modelos JSON em quads. */
final class QuadBaker {

    /** Rotação própria de um elemento, em graus, em torno de {@code origin} (coordenadas de bloco). */
    record Rotation(Vector3f origin, Direction.Axis axis, float angle, boolean rescale) {}

    /** Textura de uma face: retângulo u0, v0, u1, v1 em pixels (0 a 16) e rotação em graus. */
    record FaceUv(float[] rect, int rotation) {}

    // Cantos de cada face, na ordem em que o jogo os desenha. Cada trio diz se x, y e z vêm do canto máximo.
    private static final int[][][] CORNERS = {
        { { 0, 0, 1 }, { 0, 0, 0 }, { 1, 0, 0 }, { 1, 0, 1 } }, // baixo
        { { 0, 1, 0 }, { 0, 1, 1 }, { 1, 1, 1 }, { 1, 1, 0 } }, // cima
        { { 1, 1, 0 }, { 1, 0, 0 }, { 0, 0, 0 }, { 0, 1, 0 } }, // norte
        { { 0, 1, 1 }, { 0, 0, 1 }, { 1, 0, 1 }, { 1, 1, 1 } }, // sul
        { { 0, 1, 0 }, { 0, 0, 0 }, { 0, 0, 1 }, { 0, 1, 1 } }, // oeste
        { { 1, 1, 1 }, { 1, 0, 1 }, { 1, 0, 0 }, { 1, 1, 0 } }, // leste
    };

    private QuadBaker() {}

    /** Retângulo usado quando a face não declara um: a projeção da caixa sobre a textura. */
    static float[] defaultUv(Vector3f from, Vector3f to, Direction face) {
        return switch (face) {
            case DOWN -> new float[] { from.x, 16 - to.z, to.x, 16 - from.z };
            case UP -> new float[] { from.x, from.z, to.x, to.z };
            case NORTH -> new float[] { 16 - to.x, 16 - to.y, 16 - from.x, 16 - from.y };
            case SOUTH -> new float[] { from.x, 16 - to.y, to.x, 16 - from.y };
            case WEST -> new float[] { from.z, 16 - to.y, to.z, 16 - from.y };
            case EAST -> new float[] { 16 - to.z, 16 - to.y, 16 - from.z, 16 - from.y };
        };
    }

    static BakedQuad bake(Vector3f from, Vector3f to, Direction face, FaceUv uv, int tint, TextureAtlasSprite sprite,
        Rotation rotation, boolean shade, boolean ao, boolean geometricNormal, ModelRotation model, Matrix4f matrix) {
        Vector3f[] pos = new Vector3f[4];
        float[] u = new float[4], v = new float[4];
        for (int i = 0; i < 4; i++) {
            int[] c = CORNERS[face.ordinal()][i];
            Vector3f p = new Vector3f(c[0] == 1 ? to.x : from.x, c[1] == 1 ? to.y : from.y, c[2] == 1 ? to.z : from.z)
                .div(16);
            if (rotation != null) rotateElement(p, rotation);
            pos[i] = matrix.transformPosition(p);

            int k = Math.floorMod(i + uv.rotation / 90, 4);
            u[i] = uv.rect[k == 0 || k == 1 ? 0 : 2];
            v[i] = uv.rect[k == 0 || k == 3 ? 1 : 3];
            if (model.uvLock() && !model.isIdentity()) {
                Vector2f locked = lockUv(u[i], v[i], face, model, matrix);
                u[i] = locked.x;
                v[i] = locked.y;
            }
        }
        Vector3f normal = normalOf(pos);
        Direction direction = Direction.getNearest(normal.x, normal.y, normal.z);
        if (rotation == null || rotation.angle == 0) snapWinding(pos, u, v, direction);
        int packed = geometricNormal ? BakedQuad.packNormal(normal.x, normal.y, normal.z) : 0;
        return new BakedQuad(pack(pos, u, v, sprite, 0, packed), tint, direction, sprite, shade, ao);
    }

    private static void rotateElement(Vector3f p, Rotation r) {
        float angle = (float) Math.toRadians(r.angle);
        p.sub(r.origin);
        // O reescalonamento faz a face girada alcançar de novo as bordas da caixa.
        float s = r.rescale ? 1 / (float) Math.cos(angle) : 1;
        switch (r.axis) {
            case X -> p.rotateX(angle)
                .mul(1, s, s);
            case Y -> p.rotateY(angle)
                .mul(s, 1, s);
            case Z -> p.rotateZ(angle)
                .mul(s, s, 1);
        }
        p.add(r.origin);
    }

    /** Com uvlock a textura não gira com o modelo: o ponto da textura é levado à face nova e projetado nela. */
    private static Vector2f lockUv(float u, float v, Direction face, ModelRotation model, Matrix4f matrix) {
        Vector3f p = switch (face) {
            case DOWN -> new Vector3f(u, 0, 16 - v);
            case UP -> new Vector3f(u, 16, v);
            case NORTH -> new Vector3f(16 - u, 16 - v, 0);
            case SOUTH -> new Vector3f(u, 16 - v, 16);
            case WEST -> new Vector3f(0, 16 - v, u);
            case EAST -> new Vector3f(16, 16 - v, 16 - u);
        };
        matrix.transformPosition(p.div(16))
            .mul(16);
        float[] uv = defaultUv(p, p, model.rotate(face));
        return new Vector2f(uv[0], uv[1]);
    }

    /**
     * Reordena os vértices para começar no canto que o jogo espera na face final. A luz suave é calculada por posição
     * no quad, e sem isto ela sairia trocada nos modelos girados.
     */
    private static void snapWinding(Vector3f[] pos, float[] u, float[] v, Direction face) {
        Vector3f min = new Vector3f(pos[0]), max = new Vector3f(pos[0]);
        for (Vector3f p : pos) {
            min.min(p);
            max.max(p);
        }
        int[] c = CORNERS[face.ordinal()][0];
        Vector3f first = new Vector3f(c[0] == 1 ? max.x : min.x, c[1] == 1 ? max.y : min.y, c[2] == 1 ? max.z : min.z);
        int start = 0;
        for (int i = 1; i < 4; i++) if (pos[i].distanceSquared(first) < pos[start].distanceSquared(first)) start = i;
        if (start == 0) return;
        Vector3f[] p0 = pos.clone();
        float[] u0 = u.clone(), v0 = v.clone();
        for (int i = 0; i < 4; i++) {
            pos[i] = p0[(i + start) % 4];
            u[i] = u0[(i + start) % 4];
            v[i] = v0[(i + start) % 4];
        }
    }

    static Vector3f normalOf(Vector3f[] pos) {
        // Pelas diagonais, para funcionar também com triângulos de vértice repetido.
        Vector3f normal = new Vector3f(pos[2]).sub(pos[0])
            .cross(new Vector3f(pos[3]).sub(pos[1]));
        return normal.lengthSquared() < 1e-12F ? new Vector3f(0, 1, 0) : normal.normalize();
    }

    /** @param u,v em pixels de 0 a 16 */
    static int[] pack(Vector3f[] pos, float[] u, float[] v, TextureAtlasSprite sprite, int light, int normal) {
        // Encolhe um fio a textura em direção ao centro, como o jogo moderno, para o mipmap não puxar a vizinha.
        float shrink = shrinkRatio(sprite);
        float cu = (u[0] + u[1] + u[2] + u[3]) / 4, cv = (v[0] + v[1] + v[2] + v[3]) / 4;
        int[] data = new int[4 * BakedQuad.STRIDE];
        for (int i = 0; i < 4; i++) {
            int o = i * BakedQuad.STRIDE;
            data[o] = Float.floatToRawIntBits(pos[i].x);
            data[o + 1] = Float.floatToRawIntBits(pos[i].y);
            data[o + 2] = Float.floatToRawIntBits(pos[i].z);
            data[o + BakedQuad.COLOR] = -1;
            data[o + BakedQuad.UV] = Float
                .floatToRawIntBits(sprite.getInterpolatedU(u[i] + (cu - u[i]) * shrink));
            data[o + BakedQuad.UV + 1] = Float
                .floatToRawIntBits(sprite.getInterpolatedV(v[i] + (cv - v[i]) * shrink));
            data[o + BakedQuad.LIGHT] = light;
            data[o + BakedQuad.NORMAL] = normal;
        }
        return data;
    }

    private static float shrinkRatio(TextureAtlasSprite sprite) {
        float atlasWidth = sprite.getIconWidth() / (sprite.getMaxU() - sprite.getMinU());
        float atlasHeight = sprite.getIconHeight() / (sprite.getMaxV() - sprite.getMinV());
        float size = Math.max(atlasWidth, atlasHeight);
        return size > 0 && size < 1 << 16 ? 4 / size : 0;
    }
}
