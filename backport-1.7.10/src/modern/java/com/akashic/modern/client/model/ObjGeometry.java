package com.akashic.modern.client.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;

import com.akashic.modern.client.renderer.ChunkLayer;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.resources.model.SimpleBakedModel;
import com.akashic.modern.core.Direction;

/** Geometria de um arquivo .obj com o seu .mtl, do jeito que o carregador "neoforge:obj" a interpreta. */
final class ObjGeometry {

    private record Material(String texture, boolean emissive) {}

    private record Corner(int position, int uv, int normal) {}

    private record Face(Material material, Corner[] corners) {}

    private final List<Vector3f> positions = new ArrayList<>();
    private final List<Vector2f> uvs = new ArrayList<>();
    private final List<Vector3f> normals = new ArrayList<>();
    private final List<Face> faces = new ArrayList<>();
    private final Map<String, Material> materials = new HashMap<>();

    /** @param sibling lê um arquivo citado pelo .obj, pelo nome */
    ObjGeometry(List<String> lines, Function<String, List<String>> sibling) {
        Material current = null;
        for (String line : lines) {
            String[] w = line.trim()
                .split("\\s+");
            switch (w[0]) {
                case "mtllib" -> readMaterials(sibling.apply(rest(line)));
                case "usemtl" -> current = materials.get(rest(line));
                case "v" -> positions.add(new Vector3f(f(w[1]), f(w[2]), f(w[3])));
                case "vt" -> uvs.add(new Vector2f(f(w[1]), w.length > 2 ? f(w[2]) : 0));
                case "vn" -> normals.add(new Vector3f(f(w[1]), f(w[2]), f(w[3])));
                case "f" -> {
                    Corner[] corners = new Corner[4];
                    // Um triângulo vira um quad com o último vértice repetido.
                    for (int i = 0; i < 4; i++) corners[i] = corner(w[Math.min(i + 1, w.length - 1)]);
                    if (current != null) faces.add(new Face(current, corners));
                }
                default -> {}
            }
        }
    }

    private static float f(String s) {
        return Float.parseFloat(s);
    }

    private static String rest(String line) {
        return line.trim()
            .split("\\s+", 2)[1];
    }

    private Corner corner(String text) {
        String[] p = text.split("/");
        return new Corner(
            index(p, 0, positions.size()),
            index(p, 1, uvs.size()),
            index(p, 2, normals.size()));
    }

    private static int index(String[] parts, int i, int size) {
        if (i >= parts.length || parts[i].isEmpty()) return -1;
        int n = Integer.parseInt(parts[i]);
        return n < 0 ? size + n : n - 1;
    }

    private void readMaterials(List<String> lines) {
        String name = null, texture = null;
        boolean emissive = false;
        for (String line : lines) {
            String[] w = line.trim()
                .split("\\s+");
            switch (w[0]) {
                case "newmtl" -> {
                    if (name != null) materials.put(name, new Material(texture, emissive));
                    name = rest(line);
                    texture = null;
                    emissive = false;
                }
                case "map_Kd" -> texture = rest(line);
                // "Ka" é a cor ambiente. Nos modelos do Create só aparece como branco, que quer dizer luz máxima.
                case "Ka" -> emissive = f(w[1]) > 0;
                default -> {}
            }
        }
        if (name != null) materials.put(name, new Material(texture, emissive));
    }

    void bake(SimpleBakedModel.Builder out, ChunkLayer layer, Matrix4f matrix, boolean flipV, boolean autoCull,
        boolean shade, boolean ao, Function<String, TextureAtlasSprite> sprites) {
        for (Face face : faces) {
            TextureAtlasSprite sprite = sprites.apply(face.material.texture);
            Vector3f[] pos = new Vector3f[4];
            float[] u = new float[4], v = new float[4];
            for (int i = 0; i < 4; i++) {
                Corner c = face.corners[i];
                pos[i] = matrix.transformPosition(new Vector3f(positions.get(c.position)));
                Vector2f uv = c.uv < 0 ? new Vector2f(i == 0 || i == 1 ? 0 : 1, i == 0 || i == 3 ? 0 : 1)
                    : uvs.get(c.uv);
                u[i] = uv.x * 16;
                v[i] = (flipV ? 1 - uv.y : uv.y) * 16;
            }
            Vector3f flat = QuadBaker.normalOf(pos);
            int light = face.material.emissive ? 0xF000F0 : 0;
            int[] data = QuadBaker.pack(pos, u, v, sprite, light, 0);
            Vector3f sum = new Vector3f();
            for (int i = 0; i < 4; i++) {
                int n = face.corners[i].normal;
                Vector3f normal = n < 0 ? flat
                    : matrix.transformDirection(new Vector3f(normals.get(n)))
                        .normalize();
                sum.add(normal);
                data[i * BakedQuad.STRIDE + BakedQuad.NORMAL] = BakedQuad.packNormal(normal.x, normal.y, normal.z);
            }
            Direction direction = Direction.getNearest(sum.x, sum.y, sum.z);
            out.add(
                layer,
                autoCull ? cullFace(pos) : null,
                new BakedQuad(data, -1, direction, sprite, shade, ao));
        }
    }

    /** A face some junto com a do bloco se estiver inteira encostada em um dos lados. */
    private static Direction cullFace(Vector3f[] pos) {
        for (Direction d : Direction.values()) {
            boolean on = true;
            for (Vector3f p : pos) {
                float along = p.get(
                    d.getAxis()
                        .ordinal());
                on &= Math.abs(along - (d.getAxisDirection()
                    .getStep() > 0 ? 1 : 0)) < 1e-5F;
            }
            if (on) return d;
        }
        return null;
    }
}
