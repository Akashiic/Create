package com.akashic.modern.client.model;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.akashic.modern.client.renderer.ChunkLayer;
import com.akashic.modern.client.resources.model.SimpleBakedModel;
import com.akashic.modern.core.Direction;

/** Dá volume aos itens planos ("item/generated"): cada camada vira uma placa de um pixel de espessura, recortada. */
final class FlatItemBaker {

    private static final float BACK = 7.5F, FRONT = 8.5F;

    private FlatItemBaker() {}

    static void bake(SimpleBakedModel.Builder out, List<TextureAtlasSprite> layers, ModelRotation rotation) {
        Matrix4f matrix = rotation.matrix();
        for (int tint = 0; tint < layers.size(); tint++) {
            TextureAtlasSprite sprite = layers.get(tint);
            Plate plate = new Plate(out, sprite, tint, rotation, matrix);
            plate.quad(0, 0, 16, 16, Direction.SOUTH, 0, 0, 16, 16);
            plate.quad(0, 0, 16, 16, Direction.NORTH, 16, 0, 0, 16);
            boolean[][] opaque = opaquePixels(sprite);
            if (opaque.length > 0) borders(plate, opaque);
        }
    }

    /** Uma face lateral para cada trecho de pixels opacos com vizinho transparente daquele lado. */
    private static void borders(Plate plate, boolean[][] opaque) {
        int height = opaque.length, width = opaque[0].length;
        float w = 16F / width, h = 16F / height;
        for (int y = 0; y < height; y++) for (int step = -1; step <= 1; step += 2) {
            Direction face = step < 0 ? Direction.UP : Direction.DOWN;
            // As faces laterais mostram o meio do pixel, para o arredondamento nunca pegar o vizinho.
            float v = (y + 0.5F) * h;
            for (int x = 0; x < width; x++) {
                int start = x;
                while (x < width && opaque[y][x] && !at(opaque, x, y + step)) x++;
                if (x > start)
                    plate.quad(start * w, 16 - (y + 1) * h, x * w, 16 - y * h, face, start * w, v, x * w, v);
            }
        }
        for (int x = 0; x < width; x++) for (int step = -1; step <= 1; step += 2) {
            Direction face = step < 0 ? Direction.WEST : Direction.EAST;
            float u = (x + 0.5F) * w;
            for (int y = 0; y < height; y++) {
                int start = y;
                while (y < height && opaque[y][x] && !at(opaque, x + step, y)) y++;
                if (y > start)
                    plate.quad(x * w, 16 - y * h, (x + 1) * w, 16 - start * h, face, u, start * h, u, y * h);
            }
        }
    }

    private static boolean at(boolean[][] opaque, int x, int y) {
        return y >= 0 && y < opaque.length && x >= 0 && x < opaque[y].length && opaque[y][x];
    }

    /** Lê do arquivo, porque o atlas joga fora os pixels das texturas paradas depois de enviá-las à placa de vídeo. */
    private static boolean[][] opaquePixels(TextureAtlasSprite sprite) {
        ResourceLocation name = new ResourceLocation(sprite.getIconName());
        ResourceLocation file = new ResourceLocation(
            name.getResourceDomain(),
            "textures/blocks/" + name.getResourcePath() + ".png");
        BufferedImage image;
        try (InputStream in = Minecraft.getMinecraft()
            .getResourceManager()
            .getResource(file)
            .getInputStream()) {
            image = ImageIO.read(in);
        } catch (IOException e) {
            // Sem a textura o atlas mostra o xadrez roxo, que não precisa de bordas.
            return new boolean[0][];
        }
        if (image == null) return new boolean[0][];
        // Uma textura animada empilha os quadros; o contorno sai do primeiro.
        int width = image.getWidth(), height = Math.min(width, image.getHeight());
        boolean[][] opaque = new boolean[height][width];
        for (int y = 0; y < height; y++)
            for (int x = 0; x < width; x++) opaque[y][x] = image.getRGB(x, y) >>> 24 != 0;
        return opaque;
    }

    private record Plate(SimpleBakedModel.Builder out, TextureAtlasSprite sprite, int tint, ModelRotation rotation,
        Matrix4f matrix) {

        void quad(float x0, float y0, float x1, float y1, Direction face, float u0, float v0, float u1, float v1) {
            out.add(
                ChunkLayer.DEFAULT,
                null,
                QuadBaker.bake(
                    new Vector3f(x0, y0, BACK),
                    new Vector3f(x1, y1, FRONT),
                    face,
                    new QuadBaker.FaceUv(new float[] { u0, v0, u1, v1 }, 0),
                    tint,
                    sprite,
                    null,
                    true,
                    false,
                    false,
                    rotation,
                    matrix));
        }
    }
}
