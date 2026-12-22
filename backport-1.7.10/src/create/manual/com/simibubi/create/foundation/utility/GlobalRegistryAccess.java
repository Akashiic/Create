package com.simibubi.create.foundation.utility;

import com.akashic.modern.core.RegistryAccess;

/** No 1.7.10 os registros são os mesmos para o jogo inteiro, sem depender do mundo nem do servidor. */
public final class GlobalRegistryAccess {

    private GlobalRegistryAccess() {}

    public static RegistryAccess get() {
        return RegistryAccess.GLOBAL;
    }

    public static RegistryAccess getOrThrow() {
        return RegistryAccess.GLOBAL;
    }
}
