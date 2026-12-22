package com.akashic.modern.neoforge.registries;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.common.conditions.ICondition;
import com.akashic.modern.neoforge.registries.datamaps.DataMapLoader;
import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.DataFiles.DataFile;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

/**
 * Lê os objetos dos registros de dados, de {@code data/<domínio>/<registro>/}. No jogo moderno eles mudam de um mundo
 * para outro; aqui são lidos uma vez, como as receitas.
 */
public final class DataPackRegistryLoader {

    private static final Logger LOGGER = LogManager.getLogger("Create");

    private DataPackRegistryLoader() {}

    public static void load() {
        for (DataPackRegistryEvent.DataPackRegistryData<?> data : DataPackRegistries.declared()) read(data);
    }

    private static <T> void read(DataPackRegistryEvent.DataPackRegistryData<T> data) {
        Registry<T> registry = BuiltInRegistries.get(data.key());
        int count = 0;
        for (DataFile file : DataFiles.top(DataMapLoader.folder(data.key()))) {
            DataResult<Boolean> wanted = ICondition.matches(file.json(), ICondition.IContext.EMPTY);
            if (wanted.result()
                .isPresent() && !wanted.result()
                    .get()) continue;
            DataResult<T> read = wanted.flatMap(
                yes -> data.codec()
                    .parse(JsonOps.INSTANCE, file.json()));
            read.error()
                .ifPresent(
                    e -> LOGGER.info(
                        "{} de {} fica de fora: {}",
                        file.name(),
                        data.key()
                            .location(),
                        e.message()));
            if (read.result()
                .isEmpty()) continue;
            Registry.register(
                registry,
                file.name(),
                read.result()
                    .get());
            count++;
        }
        LOGGER.info(
            "{} objetos lidos para o registro {}",
            count,
            data.key()
                .location());
    }
}
