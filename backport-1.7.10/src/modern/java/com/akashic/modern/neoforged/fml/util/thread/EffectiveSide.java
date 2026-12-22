package com.akashic.modern.neoforged.fml.util.thread;

import com.akashic.modern.neoforged.fml.LogicalSide;

import cpw.mods.fml.common.FMLCommonHandler;

/** Descobre o lado pela thread em que o código está rodando. */
public final class EffectiveSide {

    private EffectiveSide() {}

    public static LogicalSide get() {
        return FMLCommonHandler.instance()
            .getEffectiveSide()
            .isServer() ? LogicalSide.SERVER : LogicalSide.CLIENT;
    }
}
