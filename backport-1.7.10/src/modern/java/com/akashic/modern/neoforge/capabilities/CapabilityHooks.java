package com.akashic.modern.neoforge.capabilities;

import com.akashic.modern.neoforged.fml.ModLoader;

/** Liga as capacidades quando o carregamento chega nelas. */
public final class CapabilityHooks {

    private static boolean initialized;

    private CapabilityHooks() {}

    public static void init() {
        if (initialized) throw new IllegalStateException("As capacidades já foram registradas");
        initialized = true;
        ModLoader.postEvent(new RegisterCapabilitiesEvent());
        LegacyCapabilities.register();
    }
}
