package com.akashic.modern.world.level.levelgen.synth;

import java.util.Random;

/**
 * Ruído simplex em três dimensões, pelo algoritmo público de Ken Perlin e Stefan Gustavson. Gasta os sorteios na mesma
 * ordem que o jogo moderno (três deslocamentos e a permutação), para que o que vem depois no gerador não mude.
 */
public class SimplexNoise {

    /** Direções do centro de um cubo ao meio de cada aresta. */
    private static final byte[][] EDGES = { { 1, 1, 0 }, { -1, 1, 0 }, { 1, -1, 0 }, { -1, -1, 0 }, { 1, 0, 1 },
        { -1, 0, 1 }, { 1, 0, -1 }, { -1, 0, -1 }, { 0, 1, 1 }, { 0, -1, 1 }, { 0, 1, -1 }, { 0, -1, -1 } };

    private static final double SKEW = 1 / 3.0;
    private static final double UNSKEW = 1 / 6.0;

    /** Deslocamentos sorteados. O ruído de três dimensões não os usa, como no original. */
    public final double xo, yo, zo;

    private final int[] permutation = new int[256];

    public SimplexNoise(Random random) {
        xo = random.nextDouble() * 256;
        yo = random.nextDouble() * 256;
        zo = random.nextDouble() * 256;
        for (int i = 0; i < 256; i++) permutation[i] = i;
        for (int i = 0; i < 256; i++) {
            int other = i + random.nextInt(256 - i);
            int kept = permutation[i];
            permutation[i] = permutation[other];
            permutation[other] = kept;
        }
    }

    private int hash(int v) {
        return permutation[v & 255];
    }

    private double corner(int i, int j, int k, double x, double y, double z) {
        double reach = 0.6 - x * x - y * y - z * z;
        if (reach < 0) return 0;
        byte[] edge = EDGES[hash(i + hash(j + hash(k))) % 12];
        reach *= reach;
        return reach * reach * (edge[0] * x + edge[1] * y + edge[2] * z);
    }

    /** Valor entre -1 e 1. */
    public double getValue(double x, double y, double z) {
        double skew = (x + y + z) * SKEW;
        int i = (int) Math.floor(x + skew);
        int j = (int) Math.floor(y + skew);
        int k = (int) Math.floor(z + skew);
        double back = (i + j + k) * UNSKEW;
        double x0 = x - (i - back);
        double y0 = y - (j - back);
        double z0 = z - (k - back);

        // O tetraedro é percorrido do eixo de maior para o de menor deslocamento.
        int i1 = 0, j1 = 0, k1 = 0, i2 = 1, j2 = 1, k2 = 1;
        if (x0 >= y0) {
            if (y0 >= z0) {
                i1 = 1;
                k2 = 0;
            } else if (x0 >= z0) {
                i1 = 1;
                j2 = 0;
            } else {
                k1 = 1;
                j2 = 0;
            }
        } else if (y0 < z0) {
            k1 = 1;
            i2 = 0;
        } else if (x0 < z0) {
            j1 = 1;
            i2 = 0;
        } else {
            j1 = 1;
            k2 = 0;
        }

        double sum = corner(i, j, k, x0, y0, z0);
        sum += corner(i + i1, j + j1, k + k1, x0 - i1 + UNSKEW, y0 - j1 + UNSKEW, z0 - k1 + UNSKEW);
        sum += corner(i + i2, j + j2, k + k2, x0 - i2 + SKEW, y0 - j2 + SKEW, z0 - k2 + SKEW);
        sum += corner(i + 1, j + 1, k + 1, x0 - 0.5, y0 - 0.5, z0 - 0.5);
        return 32 * sum;
    }
}
