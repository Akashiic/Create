package com.akashic.modern.util;

/** Contas com cores guardadas em um inteiro. */
public final class FastColor {

    private FastColor() {}

    public static int as8BitChannel(float value) {
        return Mth.floor(value * 255);
    }

    public static final class ARGB32 {

        private ARGB32() {}

        public static int alpha(int color) {
            return color >>> 24;
        }

        public static int red(int color) {
            return color >> 16 & 255;
        }

        public static int green(int color) {
            return color >> 8 & 255;
        }

        public static int blue(int color) {
            return color & 255;
        }

        public static int color(int alpha, int red, int green, int blue) {
            return alpha << 24 | red << 16 | green << 8 | blue;
        }

        public static int color(int red, int green, int blue) {
            return color(255, red, green, blue);
        }

        public static int color(int alpha, int rgb) {
            return alpha << 24 | rgb & 0xFFFFFF;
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

        public static int lerp(float t, int a, int b) {
            return color(
                Mth.lerpInt(t, alpha(a), alpha(b)),
                Mth.lerpInt(t, red(a), red(b)),
                Mth.lerpInt(t, green(a), green(b)),
                Mth.lerpInt(t, blue(a), blue(b)));
        }
    }
}
