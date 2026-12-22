package com.akashic.modern.neoforged.fml.loading;

import com.akashic.modern.neoforged.fml.ModList;
import com.akashic.modern.neoforged.neoforgespi.language.IModInfo;

/** Mods encontrados, para quem pergunta antes de eles terem carregado. */
public final class LoadingModList {

    private static final LoadingModList INSTANCE = new LoadingModList();

    private LoadingModList() {}

    public static LoadingModList get() {
        return INSTANCE;
    }

    /** @return o mod, ou {@code null} se ele não estiver instalado */
    public IModInfo getModFileById(String modId) {
        return ModList.get()
            .getModContainerById(modId)
            .map(mod -> mod.getModInfo())
            .orElse(null);
    }
}
