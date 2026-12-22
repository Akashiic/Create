package com.akashic.modern.world.level;

import java.util.Locale;

import net.minecraft.world.WorldSettings;

public enum GameType {

    SURVIVAL,
    CREATIVE,
    ADVENTURE,
    SPECTATOR;

    /** O modo do 1.7.10 com o mesmo nome. O espectador só aparece se outro mod o acrescentar. */
    public static GameType of(WorldSettings.GameType legacy) {
        for (GameType type : values()) if (type.getName()
            .equals(
                legacy.getName()
                    .toLowerCase(Locale.ROOT))) return type;
        return SURVIVAL;
    }

    public String getName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
