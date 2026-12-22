package com.akashic.modern.client.gui.font;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.function.Function;

import net.minecraft.client.gui.FontRenderer;

import com.akashic.modern.blaze3d.font.GlyphInfo;
import com.akashic.modern.client.gui.font.glyphs.BakedGlyph;
import com.akashic.modern.client.gui.font.glyphs.EmptyGlyph;

/** As letras de uma fonte, com medidas e modelos. */
public final class FontSet {

    private static final Map<FontRenderer, FontSet> SETS = new WeakHashMap<>();
    private static Function<FontRenderer, GlyphSource> sources = VanillaGlyphSource::new;

    private final GlyphSource source;
    private final Random random = new Random();
    private final BakedGlyph white = BakedGlyph.white();
    private final Map<Integer, Letter> letters = new HashMap<>();
    private final Map<Integer, BakedGlyph.Types> types = new HashMap<>();
    private int version;

    private FontSet(GlyphSource source) {
        this.source = source;
        version = source.version();
    }

    /** Troca de onde vêm as letras. Chamado uma vez, na partida, quando o Angelica está presente. */
    public static void setSources(Function<FontRenderer, GlyphSource> v) {
        sources = v;
        SETS.clear();
    }

    public static FontSet of(FontRenderer font) {
        return SETS.computeIfAbsent(font, f -> new FontSet(sources.apply(f)));
    }

    /** Esquece o que foi lido. Chamado quando os recursos recarregam. */
    public static void clear() {
        SETS.clear();
    }

    private Letter letter(int codePoint) {
        if (version != source.version()) {
            version = source.version();
            letters.clear();
        }
        return letters.computeIfAbsent(codePoint, c -> {
            // O 1.7.10 desenha letra por letra de 16 bits; as que não cabem viram o quadrado de "não existe".
            GlyphSource.Glyph glyph = source.glyph(c > 0xFFFF ? '\uFFFD' : (char) (int) c);
            return new Letter(c, glyph, glyph.width() <= 0 ? EmptyGlyph.INSTANCE : new BakedGlyph(typesOf(glyph.texture()), glyph));
        });
    }

    private BakedGlyph.Types typesOf(int texture) {
        return types.computeIfAbsent(texture, t -> new BakedGlyph.Types(() -> source.bind(t)));
    }

    public GlyphInfo getGlyphInfo(int codePoint, boolean filterFishy) {
        return letter(codePoint);
    }

    public BakedGlyph getGlyph(int codePoint) {
        return letter(codePoint).baked;
    }

    public BakedGlyph getRandomGlyph(GlyphInfo info) {
        if (!(info instanceof Letter letter) || letter.codePoint > 0xFFFF) return white;
        return getGlyph(source.randomLike((char) letter.codePoint, random));
    }

    /** Retângulo liso, para sublinhado, riscado e fundo. */
    public BakedGlyph whiteGlyph() {
        return white;
    }

    private record Letter(int codePoint, GlyphSource.Glyph glyph, BakedGlyph baked) implements GlyphInfo {

        @Override
        public float getAdvance() {
            return glyph.advance();
        }

        @Override
        public float getShadowOffset() {
            return glyph.shadowOffset();
        }
    }
}
