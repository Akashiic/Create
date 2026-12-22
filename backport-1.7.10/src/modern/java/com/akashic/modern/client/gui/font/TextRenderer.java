package com.akashic.modern.client.gui.font;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.font.GlyphInfo;
import com.akashic.modern.client.gui.font.glyphs.BakedGlyph;
import com.akashic.modern.client.gui.font.glyphs.EmptyGlyph;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.ext.FontExt.DisplayMode;
import com.akashic.modern.network.chat.Style;
import com.akashic.modern.network.chat.TextColor;
import com.akashic.modern.util.FormattedCharSequence;
import com.akashic.modern.util.FormattedCharSink;

/** Transforma textos em vértices, com as cores e os enfeites do estilo de cada letra. */
public final class TextRenderer {

    /** As letras ficam um pouco à frente da própria sombra. */
    private static final float ABOVE_SHADOW = 0.03F;

    private TextRenderer() {}

    /** Cores sem transparência informada são opacas. */
    public static int opaque(int color) {
        return (color & 0xFC000000) == 0 ? color | 0xFF000000 : color;
    }

    /** @return onde o texto terminou */
    public static int draw(FontSet font, FormattedCharSequence text, float x, float y, int color, boolean shadow,
        Matrix4f pose, MultiBufferSource buffer, DisplayMode mode, int background, int light) {
        color = opaque(color);
        Matrix4f front = new Matrix4f(pose);
        if (shadow) {
            new Pass(font, buffer, pose, mode, light, x, y, color, true, null).run(text, background);
            front.translate(0, 0, ABOVE_SHADOW);
        }
        float end = new Pass(font, buffer, front, mode, light, x, y, color, false, null).run(text, shadow ? 0 : background);
        return (int) end + (shadow ? 1 : 0);
    }

    /** Texto com contorno de um ponto nos oito lados. */
    public static void drawOutlined(FontSet font, FormattedCharSequence text, float x, float y, int color, int outline,
        Matrix4f pose, MultiBufferSource buffer, int light) {
        int border = opaque(outline);
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) {
            if (dx == 0 && dy == 0) continue;
            new Pass(font, buffer, pose, DisplayMode.NORMAL, light, x, y, border, false, new float[] { dx, dy }).run(text, 0);
        }
        new Pass(font, buffer, pose, DisplayMode.POLYGON_OFFSET, light, x, y, opaque(color), false, null).run(text, 0);
    }

    private static final class Pass implements FormattedCharSink {

        private final FontSet font;
        private final MultiBufferSource buffer;
        private final Matrix4f pose;
        private final DisplayMode mode;
        private final int light;
        private final float startX;
        private final float y;
        private final boolean shadow;
        /** Deslocamento do contorno. Com ele a cor do estilo é ignorada. */
        private final float[] outline;
        private final float dim;
        private final int color;
        private float x;

        Pass(FontSet font, MultiBufferSource buffer, Matrix4f pose, DisplayMode mode, int light, float x, float y,
            int color, boolean shadow, float[] outline) {
            this.font = font;
            this.buffer = buffer;
            this.pose = pose;
            this.mode = mode;
            this.light = light;
            this.startX = x;
            this.x = x;
            this.y = y;
            this.color = color;
            this.shadow = shadow;
            this.outline = outline;
            dim = shadow ? 0.25F : 1;
        }

        float run(FormattedCharSequence text, int background) {
            float end = startX;
            if ((background & 0xFF000000) != 0) {
                Measure measure = new Measure(font);
                text.accept(measure);
                effect(startX - 1, y + 9, startX + measure.width + 1, y - 1, 0, background, 1);
            }
            text.accept(this);
            end = x;
            return end;
        }

        @Override
        public boolean accept(int index, Style style, int codePoint) {
            GlyphInfo info = font.getGlyphInfo(codePoint, false);
            BakedGlyph glyph = style.isObfuscated() && codePoint != ' ' ? font.getRandomGlyph(info)
                : font.getGlyph(codePoint);
            boolean bold = style.isBold();
            TextColor own = outline == null ? style.getColor() : null;
            int rgb = own == null ? color : color & 0xFF000000 | own.getValue();
            float advance = info.getAdvance(bold);
            float dx = shadow ? info.getShadowOffset() : outline != null ? outline[0] * info.getShadowOffset() : 0;
            float dy = shadow ? info.getShadowOffset() : outline != null ? outline[1] * info.getShadowOffset() : 0;

            if (!(glyph instanceof EmptyGlyph)) {
                letter(glyph, style.isItalic(), x + dx, y + dy, rgb);
                if (bold) letter(glyph, style.isItalic(), x + dx + info.getBoldOffset(), y + dy, rgb);
            }
            if (style.isStrikethrough()) effect(x + dx - 1, y + dy + 4.5F, x + dx + advance, y + dy + 3.5F, 0.01F, rgb, dim);
            if (style.isUnderlined()) effect(x + dx - 1, y + dy + 9, x + dx + advance, y + dy + 8, 0.01F, rgb, dim);
            x += advance;
            return true;
        }

        private void letter(BakedGlyph glyph, boolean italic, float x, float y, int rgb) {
            glyph.render(
                italic,
                x,
                y,
                pose,
                buffer.getBuffer(glyph.renderType(mode)),
                (rgb >> 16 & 255) / 255F * dim,
                (rgb >> 8 & 255) / 255F * dim,
                (rgb & 255) / 255F * dim,
                (rgb >>> 24) / 255F,
                light);
        }

        private void effect(float x0, float y0, float x1, float y1, float depth, int rgb, float dim) {
            BakedGlyph white = font.whiteGlyph();
            white.renderEffect(
                new BakedGlyph.Effect(
                    x0,
                    y0,
                    x1,
                    y1,
                    depth,
                    (rgb >> 16 & 255) / 255F * dim,
                    (rgb >> 8 & 255) / 255F * dim,
                    (rgb & 255) / 255F * dim,
                    (rgb >>> 24) / 255F),
                pose,
                buffer.getBuffer(white.renderType(mode)),
                light);
        }
    }

    private static final class Measure implements FormattedCharSink {

        private final FontSet font;
        private float width;

        Measure(FontSet font) {
            this.font = font;
        }

        @Override
        public boolean accept(int index, Style style, int codePoint) {
            width += font.getGlyphInfo(codePoint, false)
                .getAdvance(style.isBold());
            return true;
        }
    }
}
