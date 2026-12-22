package com.akashic.modern.server;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.WritableRegistry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.common.conditions.ICondition;
import com.akashic.modern.neoforge.registries.DataPackRegistries;
import com.akashic.modern.neoforge.registries.DataPackRegistryEvent.DataPackRegistryData;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.DataFiles.DataFile;
import com.akashic.modern.world.damagesource.DamageType;
import com.akashic.modern.world.item.enchantment.EnchantmentDefinition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

/** Lê os objetos dos registros que vêm de {@code data/<domínio>/<registro>/<nome>.json}. */
final class RegistryLoader {

    private static final Logger LOGGER = LogManager.getLogger("Create");

    private RegistryLoader() {}

    static void load() {
        load(BuiltInRegistries.DAMAGE_TYPE, DamageType.DIRECT_CODEC);
        for (DataPackRegistryData<?> data : DataPackRegistries.declared()) load(data);
        for (DataFile file : DataFiles.top(folder(Registries.ENCHANTMENT)))
            read(EnchantmentDefinition.CODEC, file).ifSuccess(definition -> definition.create(file.name()))
                .ifError(e -> fail(Registries.ENCHANTMENT, file, e));
    }

    private static <T> void load(DataPackRegistryData<T> data) {
        load(BuiltInRegistries.get(data.key()), data.codec());
    }

    private static <T> void load(Registry<T> registry, Codec<T> codec) {
        List<String> found = new ArrayList<>();
        for (DataFile file : DataFiles.top(folder(registry.key())))
            read(codec, file).ifSuccess(value -> {
                ((WritableRegistry<T>) registry).add(file.name(), value);
                found.add(
                    file.name()
                        .toString());
            })
                .ifError(e -> fail(registry.key(), file, e));
        LOGGER.debug(
            "Lidos em {}: {}",
            registry.key()
                .location(),
            found);
    }

    /** Lê o arquivo. Um que as condições dele deixam de fora não conta como erro nem como sucesso com valor. */
    private static <T> Read<T> read(Codec<T> codec, DataFile file) {
        DataResult<Boolean> wanted = ICondition.matches(file.json(), ICondition.IContext.EMPTY);
        if (wanted.result()
            .isPresent() && !wanted.result()
                .get()) return new Read<>(null);
        return new Read<>(wanted.flatMap(yes -> codec.parse(JsonOps.INSTANCE, file.json())));
    }

    private static void fail(ResourceKey<?> registry, DataFile file, String problem) {
        // O mais comum é citar um item que nem o 1.7.10 nem o Et Futurum têm.
        LOGGER.info("{} de {} ficou de fora: {}", file.name(), registry.location(), problem);
    }

    /** @param result {@code null} se o arquivo não vale nesta instalação */
    private record Read<T>(DataResult<T> result) {

        Read<T> ifSuccess(java.util.function.Consumer<T> use) {
            if (result != null) result.result()
                .ifPresent(use);
            return this;
        }

        void ifError(java.util.function.Consumer<String> use) {
            if (result != null) result.error()
                .ifPresent(e -> use.accept(e.message()));
        }
    }

    /** Pasta de um registro. Os dos mods levam o domínio na frente. */
    static String folder(ResourceKey<?> registry) {
        String domain = registry.location()
            .getResourceDomain();
        String path = registry.location()
            .getResourcePath();
        return domain.equals("minecraft") ? path : domain + "/" + path;
    }
}
