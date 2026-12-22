package com.akashic.modern.neoforge.registries;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;

/** O que o carregador faz com os registros criados pelos mods. */
public final class RegistryHooks {

    private RegistryHooks() {}

    /** Avisa os registros de que ninguém mais vai registrar nada. */
    public static void bake() {
        for (Registry<?> registry : BuiltInRegistries.REGISTRY)
            if (registry instanceof RegistryBuilder.Built<?> built) built.bake();
    }
}
