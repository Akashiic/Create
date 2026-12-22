package com.akashic.modern.neoforged.fml.loading;

import net.minecraft.launchwrapper.Launch;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;

/** Em que jogo o mod está rodando. */
public final class FMLLoader {

    private FMLLoader() {}

    /** Lado físico: o cliente, mesmo quando ele hospeda um mundo, ou o servidor dedicado. */
    public static Side getDist() {
        return FMLCommonHandler.instance()
            .getSide();
    }

    /** @return {@code false} só no ambiente de desenvolvimento */
    public static boolean isProduction() {
        return !Boolean.TRUE.equals(Launch.blackboard.get("fml.deobfuscatedEnvironment"));
    }
}
