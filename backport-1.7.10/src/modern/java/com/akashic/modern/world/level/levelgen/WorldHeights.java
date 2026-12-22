package com.akashic.modern.world.level.levelgen;

import com.akashic.modern.util.Mth;

/**
 * Leva alturas do subsolo moderno, de -64 a 63, ao do 1.7.10, de 0 a 63. O nível do mar é o mesmo nos dois, então dali
 * para cima nada muda; abaixo dele a escala cai pela metade. Assim um minério continua com a mesma quantidade por chunk
 * e na mesma ordem de profundidade.
 */
public final class WorldHeights {

    private static final int SEA_LEVEL = 63;
    private static final int MODERN_BOTTOM = -64;

    private WorldHeights() {}

    /** @param compressed falso para dimensões que têm a mesma altura nos dois jogos, como o Nether */
    public static int toLegacy(int modernY, boolean compressed) {
        if (!compressed || modernY >= SEA_LEVEL) return modernY;
        return Mth.floor((modernY - MODERN_BOTTOM) * (double) SEA_LEVEL / (SEA_LEVEL - MODERN_BOTTOM));
    }
}
