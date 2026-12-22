package com.akashic.modern.client.resources.language;

import net.minecraft.util.StatCollector;

/** Tradução pela língua em uso. */
public final class I18n {

    private I18n() {}

    public static String get(String key, Object... args) {
        return args.length == 0 ? StatCollector.translateToLocal(key) : StatCollector.translateToLocalFormatted(key, args);
    }

    public static boolean exists(String key) {
        return StatCollector.canTranslate(key);
    }
}
