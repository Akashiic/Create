package com.akashic.modern.util;

/** Cores em um inteiro só. */
public final class FastColor {

    private FastColor() {}

    public static int as8BitChannel(float value) {
        return Mth.floor(value * 255);
    }

    /** Alfa, vermelho, verde e azul, do byte mais alto ao mais baixo. */
    public static final class ARGB32 {

        private ARGB32() {}

        public static int alpha(int color) {
            return color >>> 24;
        }

        public static int red(int color) {
            return color >> 16 & 0xFF;
        }

        public static int green(int color) {
            return color >> 8 & 0xFF;
        }

        public static int blue(int color) {
            return color & 0xFF;
        }

        public static int color(int alpha, int red, int green, int blue) {
            return alpha << 24 | red << 16 | green << 8 | blue;
        }

        public static int color(int red, int green, int blue) {
            return color(255, red, green, blue);
        }

        public static int color(int alpha, int color) {
            return alpha << 24 | color & 0xFFFFFF;
        }

        public static int colorFromFloat(float alpha, float red, float green, float blue) {
            return color(as8BitChannel(alpha), as8BitChannel(red), as8BitChannel(green), as8BitChannel(blue));
        }

        public static int opaque(int color) {
            return color | 0xFF000000;
        }

        public static int multiply(int a, int b) {
            return color(
                alpha(a) * alpha(b) / 255,
                red(a) * red(b) / 255,
                green(a) * green(b) / 255,
                blue(a) * blue(b) / 255);
        }

        public static int lerp(float delta, int from, int to) {
            return color(
                Mth.lerpInt(delta, alpha(from), alpha(to)),
                Mth.lerpInt(delta, red(from), red(to)),
                Mth.lerpInt(delta, green(from), green(to)),
                Mth.lerpInt(delta, blue(from), blue(to)));
        }

        public static int average(int a, int b) {
            return color(
                (alpha(a) + alpha(b)) / 2,
                (red(a) + red(b)) / 2,
                (green(a) + green(b)) / 2,
                (blue(a) + blue(b)) / 2);
        }
    }

    /** Alfa, azul, verde e vermelho, a ordem das imagens na memória. */
    public static final class ABGR32 {

        private ABGR32() {}

        public static int alpha(int color) {
            return color >>> 24;
        }

        public static int red(int color) {
            return color & 0xFF;
        }

        public static int green(int color) {
            return color >> 8 & 0xFF;
        }

        public static int blue(int color) {
            return color >> 16 & 0xFF;
        }

        public static int transparent(int color) {
            return color & 0xFFFFFF;
        }

        public static int opaque(int color) {
            return color | 0xFF000000;
        }

        public static int color(int alpha, int blue, int green, int red) {
            return alpha << 24 | blue << 16 | green << 8 | red;
        }

        public static int color(int alpha, int color) {
            return alpha << 24 | color & 0xFFFFFF;
        }

        public static int fromArgb32(int color) {
            return color & 0xFF00FF00 | (color & 0xFF0000) >> 16 | (color & 0xFF) << 16;
        }
    }
}
