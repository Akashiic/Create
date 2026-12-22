package com.akashic.modern.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

import com.akashic.modern.network.chat.FormattedText;
import com.akashic.modern.network.chat.Style;
import com.akashic.modern.util.FormattedCharSequence;
import com.akashic.modern.util.FormattedCharSink;
import com.akashic.modern.util.StringDecomposer;

/** Mede textos e os quebra em linhas. */
public final class StringSplitter {

    private final WidthProvider widths;

    public StringSplitter(WidthProvider widths) {
        this.widths = widths;
    }

    public float stringWidth(String text) {
        if (text == null) return 0;
        float[] total = new float[1];
        StringDecomposer.iterateFormatted(text, Style.EMPTY, (i, style, c) -> {
            total[0] += widths.getWidth(c, style);
            return true;
        });
        return total[0];
    }

    public float stringWidth(FormattedText text) {
        float[] total = new float[1];
        StringDecomposer.iterateFormatted(text, Style.EMPTY, (i, style, c) -> {
            total[0] += widths.getWidth(c, style);
            return true;
        });
        return total[0];
    }

    public float stringWidth(FormattedCharSequence text) {
        float[] total = new float[1];
        text.accept((i, style, c) -> {
            total[0] += widths.getWidth(c, style);
            return true;
        });
        return total[0];
    }

    /** Quantas unidades de {@code text}, sem interpretar códigos §, cabem na largura. */
    public int plainIndexAtWidth(String text, int width, Style style) {
        float[] left = { width };
        int[] end = { text.length() };
        StringDecomposer.iterate(text, style, (i, s, c) -> {
            left[0] -= widths.getWidth(c, s);
            if (left[0] >= 0) return true;
            end[0] = i;
            return false;
        });
        return end[0];
    }

    public String plainHeadByWidth(String text, int width, Style style) {
        return text.substring(0, plainIndexAtWidth(text, width, style));
    }

    public String plainTailByWidth(String text, int width, Style style) {
        float left = width;
        int start = text.length();
        while (start > 0) {
            int c = text.codePointBefore(start);
            left -= widths.getWidth(c, style);
            if (left < 0) break;
            start -= Character.charCount(c);
        }
        return text.substring(start);
    }

    /** O mesmo que {@link #plainIndexAtWidth}, mas os códigos § contam como estilo e não ocupam lugar. */
    public int formattedIndexByWidth(String text, int width, Style style) {
        float[] left = { width };
        int[] end = { text.length() };
        StringDecomposer.iterateFormatted(text, style, (i, s, c) -> {
            left[0] -= widths.getWidth(c, s);
            if (left[0] >= 0) return true;
            end[0] = i;
            return false;
        });
        return end[0];
    }

    /** Estilo da letra que está a {@code x} pontos do começo, ou {@code null} depois do fim. */
    public Style componentStyleAtWidth(FormattedText text, int x) {
        return styleAt(sink -> StringDecomposer.iterateFormatted(text, Style.EMPTY, sink), x);
    }

    public Style componentStyleAtWidth(FormattedCharSequence text, int x) {
        return styleAt(text, x);
    }

    private Style styleAt(FormattedCharSequence text, int x) {
        float[] left = { x };
        Style[] found = new Style[1];
        text.accept((i, style, c) -> {
            left[0] -= widths.getWidth(c, style);
            if (left[0] > 0) return true;
            found[0] = style;
            return false;
        });
        return found[0];
    }

    /** O começo de {@code text} que cabe na largura, com os estilos. */
    public FormattedText headByWidth(FormattedText text, int width, Style style) {
        float[] left = { width };
        List<FormattedText> parts = new ArrayList<>();
        text.visit((s, part) -> {
            int[] end = { part.length() };
            boolean all = StringDecomposer.iterateFormatted(part, s, (i, s2, c) -> {
                left[0] -= widths.getWidth(c, s2);
                if (left[0] >= 0) return true;
                end[0] = i;
                return false;
            });
            String head = part.substring(0, end[0]);
            if (!head.isEmpty()) parts.add(FormattedText.of(head, s));
            return all ? Optional.empty() : FormattedText.STOP_ITERATION;
        }, style);
        return parts.size() == 1 ? parts.get(0) : FormattedText.composite(parts);
    }

    /**
     * Anda {@code count} palavras para a frente, ou para trás se for negativo.
     *
     * @param skipSpaces ao andar para trás, passa antes pelos espaços encostados na posição
     */
    public static int getWordPosition(String text, int count, int position, boolean skipSpaces) {
        int p = position;
        for (int n = Math.abs(count); n > 0; n--) {
            if (count < 0) {
                while (skipSpaces && p > 0 && isBreak(text.charAt(p - 1))) p--;
                while (p > 0 && !isBreak(text.charAt(p - 1))) p--;
            } else {
                int space = nextBreak(text, p);
                if (space < 0) return text.length();
                p = space;
                while (skipSpaces && p < text.length() && isBreak(text.charAt(p))) p++;
            }
        }
        return p;
    }

    private static boolean isBreak(char c) {
        return c == ' ' || c == '\n';
    }

    private static int nextBreak(String text, int from) {
        for (int i = from; i < text.length(); i++) if (isBreak(text.charAt(i))) return i;
        return -1;
    }

    /** Entrega o começo e o fim de cada linha, para textos com códigos §. */
    public void splitLines(String text, int width, Style style, boolean keepSpaces, LinePosConsumer consumer) {
        int start = 0;
        Style current = style;
        while (start < text.length()) {
            LineEnd end = new LineEnd(width);
            boolean fits = StringDecomposer.iterateFormatted(text, start, current, style, end);
            if (fits) {
                consumer.accept(current, start, text.length());
                return;
            }
            int at = end.position();
            char c = text.charAt(at);
            int next = isBreak(c) ? at + 1 : at;
            consumer.accept(current, start, keepSpaces ? next : at);
            start = next;
            current = end.style();
        }
    }

    public List<FormattedText> splitLines(String text, int width, Style style) {
        List<FormattedText> lines = new ArrayList<>();
        splitLines(
            text,
            width,
            style,
            false,
            (s, start, end) -> lines.add(FormattedText.of(text.substring(start, end), s)));
        return lines;
    }

    public List<FormattedText> splitLines(FormattedText text, int width, Style style) {
        List<FormattedText> lines = new ArrayList<>();
        splitLines(text, width, style, (line, continuation) -> lines.add(line));
        return lines;
    }

    /** O segundo valor diz se a linha continua a anterior, em vez de vir depois de uma quebra escrita no texto. */
    public void splitLines(FormattedText text, int width, Style style,
        BiConsumer<FormattedText, Boolean> consumer) {
        List<Part> parts = new ArrayList<>();
        text.visit((s, part) -> {
            if (!part.isEmpty()) parts.add(new Part(part, s));
            return Optional.empty();
        }, style);

        boolean continuation = false, endedInNewline = false;
        while (!parts.isEmpty()) {
            LineEnd end = new LineEnd(width);
            int before = 0;
            boolean broke = false;
            for (int i = 0; i < parts.size() && !broke; i++) {
                Part part = parts.get(i);
                end.offset = before;
                broke = !StringDecomposer.iterateFormatted(part.text, 0, part.style, part.style, end);
                before += part.text.length();
            }
            if (!broke) break;
            int at = end.position();
            char c = charAt(parts, at);
            boolean newline = c == '\n';
            consumer.accept(take(parts, at, isBreak(c) ? 1 : 0, end.style()), continuation);
            continuation = !newline;
            endedInNewline = newline;
        }
        if (!parts.isEmpty()) consumer.accept(join(parts), continuation);
        else if (endedInNewline) consumer.accept(FormattedText.EMPTY, false);
    }

    private static char charAt(List<Part> parts, int index) {
        for (Part part : parts) {
            if (index < part.text.length()) return part.text.charAt(index);
            index -= part.text.length();
        }
        return 0;
    }

    /** Tira de {@code parts} os primeiros {@code length} caracteres e mais {@code skip}, que não voltam. */
    private static FormattedText take(List<Part> parts, int length, int skip, Style next) {
        List<Part> line = new ArrayList<>();
        int left = length;
        while (!parts.isEmpty()) {
            Part part = parts.remove(0);
            if (part.text.length() <= left) {
                line.add(part);
                left -= part.text.length();
                continue;
            }
            if (left > 0) line.add(new Part(part.text.substring(0, left), part.style));
            // O que sobra começa com o estilo que os códigos § já tinham dado.
            String rest = part.text.substring(left);
            if (skip > 0 && rest.length() <= skip) break;
            parts.add(0, new Part(rest.substring(skip), next));
            break;
        }
        return join(line);
    }

    private static FormattedText join(List<Part> parts) {
        List<FormattedText> out = new ArrayList<>(parts.size());
        for (Part part : parts) out.add(FormattedText.of(part.text, part.style));
        return out.size() == 1 ? out.get(0) : FormattedText.composite(out);
    }

    private record Part(String text, Style style) {}

    @FunctionalInterface
    public interface WidthProvider {

        float getWidth(int codePoint, Style style);
    }

    @FunctionalInterface
    public interface LinePosConsumer {

        void accept(Style style, int start, int end);
    }

    /**
     * Acha onde a linha acaba: na quebra escrita no texto, no último espaço antes de passar da largura, ou, se a
     * primeira palavra não couber, na letra que passou. Uma linha leva sempre pelo menos uma letra.
     */
    private final class LineEnd implements FormattedCharSink {

        private final float limit;
        private float width;
        private boolean any;
        private int space = -1;
        private Style spaceStyle = Style.EMPTY;
        private int end = -1;
        private Style endStyle = Style.EMPTY;
        /** Onde começa, na linha inteira, o trecho que está sendo lido. */
        private int offset;

        LineEnd(int limit) {
            this.limit = Math.max(limit, 1);
        }

        @Override
        public boolean accept(int index, Style style, int c) {
            int at = index + offset;
            if (c == '\n') return stop(at, style);
            if (c == ' ') {
                space = at;
                spaceStyle = style;
            }
            float w = widths.getWidth(c, style);
            width += w;
            if (any && width > limit) return space >= 0 ? stop(space, spaceStyle) : stop(at, style);
            any |= w != 0;
            return true;
        }

        private boolean stop(int at, Style style) {
            end = at;
            endStyle = style;
            return false;
        }

        int position() {
            return end;
        }

        Style style() {
            return endStyle;
        }
    }
}
