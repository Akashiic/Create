package com.akashic.modern.neoforged.fml.config;

import java.util.Collection;
import java.util.List;

/** Consulta as configurações registradas. */
public final class ModConfigs {

    private ModConfigs() {}

    public static List<ModConfig> getModConfigs(String modId) {
        return ConfigTracker.INSTANCE.ofMod(modId);
    }

    public static Collection<ModConfig> getConfigSet(ModConfig.Type type) {
        return ConfigTracker.INSTANCE.ofType(type);
    }
}
