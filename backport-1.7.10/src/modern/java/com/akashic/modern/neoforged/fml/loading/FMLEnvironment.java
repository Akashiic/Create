package com.akashic.modern.neoforged.fml.loading;

import cpw.mods.fml.relauncher.Side;

/** O mesmo que {@link FMLLoader}, em constantes. */
public final class FMLEnvironment {

    public static final Side dist = FMLLoader.getDist();
    public static final boolean production = FMLLoader.isProduction();

    private FMLEnvironment() {}
}
