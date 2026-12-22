package com.akashic.modern.client.particle;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

/**
 * Os desenhos das partículas. O jogo moderno tem uma imagem só para elas; aqui vão junto com os blocos, que é a única
 * imagem que o 1.7.10 monta e que aceita qualquer tamanho.
 *
 * <p>
 * Os nomes são os modernos. Cada desenho vem de um arquivo {@code textures/particle/<nome>.png}, se algum pacote de
 * recursos ou mod o tiver; senão, do pedaço da folha de partículas do 1.7.10 onde o mesmo desenho está; e os poucos que
 * o 1.7.10 não tem são pintados aqui.
 */
final class ParticleSprites {

    static final ResourceLocation ATLAS = TextureMap.locationBlocksTexture;

    private static final ResourceLocation SHEET = new ResourceLocation("textures/particle/particles.png");
    private static final ResourceLocation EXPLOSION = new ResourceLocation("textures/entity/explosion.png");
    /** Um desenho menor que isto faria o jogo diminuir os mipmaps da imagem inteira. */
    private static final int MIN_SIZE = 16;
    /** Mais níveis de mipmap do que o jogo deixa escolher. */
    private static final int MIPMAPS = 16;
    /** Primeiro quadrado de cada série na folha do 1.7.10, que tem 16 por 16. */
    private static final Map<String, Integer> CELLS = Map.ofEntries(
        Map.entry("generic", 0),
        Map.entry("splash", 19),
        Map.entry("bubble", 32),
        Map.entry("flame", 48),
        Map.entry("lava", 49),
        Map.entry("note", 64),
        Map.entry("critical_hit", 65),
        Map.entry("enchanted_hit", 66),
        Map.entry("heart", 80),
        Map.entry("angry", 81),
        Map.entry("glint", 82),
        Map.entry("drip_hang", 112),
        Map.entry("drip_fall", 113),
        Map.entry("drip_land", 114),
        Map.entry("effect", 128),
        Map.entry("spell", 144),
        Map.entry("spark", 160),
        Map.entry("glitter", 160));

    private final Map<ResourceLocation, TextureAtlasSprite> stitched = new HashMap<>();

    /** Põe os desenhos na imagem que está sendo montada. */
    void stitch(TextureMap atlas, Iterable<ResourceLocation> names) {
        stitched.clear();
        for (ResourceLocation name : names) {
            String key = "particle/" + name.getResourceDomain() + "/" + name.getResourcePath();
            ParticleSprite sprite = new ParticleSprite(key, name);
            atlas.setTextureEntry(key, sprite);
            stitched.put(name, sprite);
        }
    }

    TextureAtlasSprite get(ResourceLocation name) {
        return stitched.get(name);
    }

    private static final class ParticleSprite extends TextureAtlasSprite {

        private final ResourceLocation name;

        ParticleSprite(String key, ResourceLocation name) {
            super(key);
            this.name = name;
        }

        @Override
        public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
            return true;
        }

        /** @return falso para o desenho entrar na imagem */
        @Override
        public boolean load(IResourceManager manager, ResourceLocation location) {
            BufferedImage[] levels = new BufferedImage[1 + MIPMAPS];
            levels[0] = enlarge(find(manager, name));
            loadSprite(levels, null, Minecraft.getMinecraft().gameSettings.anisotropicFiltering > 1);
            return false;
        }
    }

    private static BufferedImage enlarge(BufferedImage image) {
        int size = Math.max(image.getWidth(), image.getHeight());
        int scaled = Math.max(MIN_SIZE, Integer.highestOneBit(size * 2 - 1));
        if (scaled == image.getWidth() && scaled == image.getHeight()) return image;
        BufferedImage result = new BufferedImage(scaled, scaled, BufferedImage.TYPE_INT_ARGB);
        // Sem suavizar: cada ponto vira um quadrado de pontos iguais.
        for (int y = 0; y < scaled; y++) for (int x = 0; x < scaled; x++)
            result.setRGB(x, y, image.getRGB(x * image.getWidth() / scaled, y * image.getHeight() / scaled));
        return result;
    }

    private static BufferedImage find(IResourceManager manager, ResourceLocation name) {
        BufferedImage file = read(
            manager,
            new ResourceLocation(name.getResourceDomain(), "textures/particle/" + name.getResourcePath() + ".png"));
        if (file != null) return file;
        if (name.getResourceDomain()
            .equals("minecraft")) {
            BufferedImage own = fromLegacy(manager, name.getResourcePath());
            if (own != null) return own;
        }
        ParticleEngine.LOG.warn("Falta o desenho da partícula {}", name);
        BufferedImage missing = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < 4; i++) missing.setRGB(i & 1, i >> 1, (i == 0 || i == 3) ? 0xFFF800F8 : 0xFF000000);
        return missing;
    }

    private static BufferedImage read(IResourceManager manager, ResourceLocation file) {
        try (InputStream in = manager.getResource(file)
            .getInputStream()) {
            return ImageIO.read(in);
        } catch (IOException e) {
            return null;
        }
    }

    private static BufferedImage fromLegacy(IResourceManager manager, String name) {
        int split = name.lastIndexOf('_');
        boolean numbered = split > 0 && Character.isDigit(name.charAt(split + 1));
        String series = numbered ? name.substring(0, split) : name;
        int index = numbered ? Integer.parseInt(name.substring(split + 1)) : 0;
        switch (series) {
            case "big_smoke" -> {
                return puff(index);
            }
            case "bubble_pop" -> {
                return pop(index);
            }
            case "explosion" -> {
                BufferedImage all = read(manager, EXPLOSION);
                return all == null ? null : cut(all, 4, index % 4, index / 4, 1);
            }
            case "soul_fire_flame" -> {
                BufferedImage flame = fromLegacy(manager, "flame");
                return flame == null ? null : recolor(flame, 0x1A7FB0, 0xC8FFFF);
            }
            case "soul" -> {
                BufferedImage cloud = fromLegacy(manager, "generic_" + Math.max(0, 7 - index));
                return cloud == null ? null : recolor(cloud, 0x4A3A30, 0x8A7060);
            }
            case "glow" -> {
                return fromLegacy(manager, "spark_5");
            }
            default -> {}
        }
        BufferedImage sheet = read(manager, SHEET);
        if (sheet == null) return null;
        if (series.equals("flash")) return cut(sheet, 16, 4, 2, 4);
        int cell;
        if (name.startsWith("sga_")) cell = 225 + name.charAt(4) - 'a';
        else if (CELLS.containsKey(series)) cell = CELLS.get(series) + index;
        else return null;
        return cut(sheet, 16, cell % 16, cell / 16, 1);
    }

    /** Recorta {@code size} por {@code size} quadrados de uma imagem dividida em {@code grid} por {@code grid}. */
    private static BufferedImage cut(BufferedImage image, int grid, int column, int row, int size) {
        int width = image.getWidth() / grid, height = image.getHeight() / grid;
        BufferedImage result = new BufferedImage(width * size, height * size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.drawImage(image, -column * width, -row * height, null);
        g.dispose();
        return result;
    }

    /** Refaz as cores pelo brilho de cada ponto, entre uma cor escura e uma clara. */
    private static BufferedImage recolor(BufferedImage image, int dark, int light) {
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
            int c = image.getRGB(x, y);
            float bright = ((c >> 16 & 255) * 0.3F + (c >> 8 & 255) * 0.59F + (c & 255) * 0.11F) / 255;
            int out = c & 0xFF000000;
            for (int shift = 0; shift <= 16; shift += 8) {
                int from = dark >> shift & 255, to = light >> shift & 255;
                out |= Math.round(from + (to - from) * bright) << shift;
            }
            result.setRGB(x, y, out);
        }
        return result;
    }

    /** Uma nuvem de fumaça de fogueira, feita de bolas de cinza que se juntam. Cada número dá uma diferente. */
    private static BufferedImage puff(int index) {
        Random random = new Random(index * 7919L + 17);
        BufferedImage result = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        double[][] balls = new double[7][];
        for (int i = 0; i < balls.length; i++) {
            double angle = random.nextDouble() * Math.PI * 2, away = i == 0 ? 0 : 2 + random.nextDouble() * 2;
            balls[i] = new double[] { 8 + Math.cos(angle) * away, 8 + Math.sin(angle) * away,
                2.5 + random.nextDouble() * 1.7 };
        }
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            double depth = 0;
            for (double[] ball : balls)
                depth = Math.max(depth, ball[2] - Math.hypot(x + 0.5 - ball[0], y + 0.5 - ball[1]));
            if (depth <= 0) continue;
            // Mais claro em cima, onde bate a luz.
            int shade = depth < 1 ? 0x6E : y < 7 ? 0xA6 : 0x8C;
            shade += random.nextInt(3) * 6;
            result.setRGB(x, y, 0xFF000000 | shade << 16 | shade << 8 | shade);
        }
        return result;
    }

    /** Uma bolha estourando: um anel de gotas que se abre. */
    private static BufferedImage pop(int index) {
        BufferedImage result = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        double radius = 3 + index;
        int drops = 12 - index * 2;
        for (int i = 0; i < drops; i++) {
            double angle = (i + index * 0.5) * Math.PI * 2 / drops;
            int x = (int) (8 + Math.cos(angle) * radius), y = (int) (8 + Math.sin(angle) * radius);
            result.setRGB(Math.min(x, 15), Math.min(y, 15), i % 3 == 0 ? 0xFFE6F6FF : 0xFF58B8F8);
        }
        return result;
    }

    /** Sorteia ou escolhe pela idade entre os desenhos de uma partícula. */
    static final class Set implements SpriteSet {

        private List<TextureAtlasSprite> sprites = List.of();

        void bind(List<TextureAtlasSprite> sprites) {
            this.sprites = sprites;
        }

        @Override
        public TextureAtlasSprite get(int age, int lifetime) {
            int last = sprites.size() - 1;
            // A vida de algumas partículas diminui enquanto elas existem.
            return sprites.get(lifetime <= 0 ? last : Math.min(age * last / lifetime, last));
        }

        @Override
        public TextureAtlasSprite get(Random random) {
            return sprites.get(random.nextInt(sprites.size()));
        }
    }
}
