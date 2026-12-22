package com.akashic.modern.neoforge.registries;

import java.util.Collection;
import java.util.List;

import com.akashic.modern.neoforged.fml.ModLoader;

/** Registros cujos objetos vêm de arquivos de dados. */
public final class DataPackRegistries {

    private static Collection<DataPackRegistryEvent.DataPackRegistryData<?>> declared = List.of();

    private DataPackRegistries() {}

    /** Pergunta aos mods quais são. */
    public static void init() {
        declared = List.copyOf(
            ModLoader.postEventWithReturn(new DataPackRegistryEvent.NewRegistry())
                .declared());
    }

    public static Collection<DataPackRegistryEvent.DataPackRegistryData<?>> declared() {
        return declared;
    }
}
