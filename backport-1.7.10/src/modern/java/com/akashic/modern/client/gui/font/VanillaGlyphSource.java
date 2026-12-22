package com.akashic.modern.client.gui.font;

import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

/** Lê as letras das imagens de fonte do 1.7.10. */
public final class VanillaGlyphSource implements GlyphSource {

    private static final ResourceLocation ASCII = new ResourceLocation("textures/font/ascii.png");
    /** Letras das duas primeiras linhas da imagem, que não seguem a página de código 437 como o resto. */
    private static final String FIRST_ROWS = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ";
    private static final char[] CELLS = cells();
    private static final int UNICODE = 1;

    private final FontRenderer font;

    public VanillaGlyphSource(FontRenderer font) {
        this.font = font;
    }

    private static char[] cells() {
        char[] cells = new char[256];
        for (int i = 0; i < FIRST_ROWS.length(); i++) cells[i] = FIRST_ROWS.charAt(i);
        byte[] codes = new byte[256 - 32];
        for (int i = 0; i < codes.length; i++) codes[i] = (byte) (i + 32);
        String rest = new String(codes, Charset.forName("IBM437"));
        for (int i = 0; i < codes.length; i++) cells[i + 32] = rest.charAt(i);
        // A imagem não tem a letra 127 e troca duas das gregas.
        cells[127] = 0;
        cells[255] = 0;
        return cells;
    }

    private static int cell(char c) {
        if (c >= 32 && c < 127) return c;
        for (int i = 0; i < CELLS.length; i++) if (CELLS[i] == c && c != 0) return i;
        return -1;
    }

    @Override
    public Glyph glyph(char c) {
        int advance = Math.max(0, font.getCharWidth(c));
        if (c == ' ' || c == '\u00A0' || advance == 0) return new Glyph(0, 0, 0, 0, 0, 0, 0, 0, c == '\u00A0' ? 4 : advance, 1);
        int cell = font.getUnicodeFlag() ? -1 : cell(c);
        float width = advance - 1.01F;
        if (cell >= 0) {
            float u = cell % 16 * 8 / 128F, v = cell / 16 * 8 / 128F;
            return new Glyph(0, u, v, u + width / 128, v + 7.99F / 128, 0, width, 7.99F, advance, 1);
        }
        // Nas páginas Unicode cada letra tem o dobro do tamanho e começa onde o arquivo de larguras diz.
        byte bounds = font.modern$getUnicodeWidth(c);
        int start = bounds >>> 4 & 15;
        int end = (bounds & 15) + 1;
        float drawn = end - start - 0.02F;
        float u = (c % 16 * 16 + start) / 256F, v = (c & 255) / 16 * 16 / 256F;
        return new Glyph(
            UNICODE + (c >> 8),
            u,
            v,
            u + drawn / 256,
            v + 15.98F / 256,
            0,
            drawn / 2,
            7.99F,
            (end - start) / 2F + 1,
            0.5F);
    }

    @Override
    public void bind(int texture) {
        ResourceLocation location = texture == 0 ? ASCII
            : new ResourceLocation(String.format("textures/font/unicode_page_%02x.png", texture - UNICODE));
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(location);
    }

    @Override
    public char randomLike(char c, Random random) {
        int cell = cell(c);
        if (cell < 0) return c;
        int width = font.getCharWidth(c);
        char[] same = new char[CELLS.length];
        int n = 0;
        for (char other : CELLS) if (other > 32 && font.getCharWidth(other) == width) same[n++] = other;
        return n == 0 ? c : Arrays.copyOf(same, n)[random.nextInt(n)];
    }

    @Override
    public int version() {
        return font.getUnicodeFlag() ? 1 : 0;
    }
}
