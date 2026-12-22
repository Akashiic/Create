package com.akashic.modern.neoforged.fml.config;

import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;

import com.akashic.modern.neoforged.fml.ModContainer;
import com.akashic.modern.neoforged.fml.event.config.ModConfigEvent;

/** Um arquivo de configuração de um mod. */
public final class ModConfig {

    /** Para que serve a configuração, e portanto quem a lê e quando. */
    public enum Type {

        /** Igual nos dois lados mas não sincronizada. Lida antes da preparação dos mods. */
        COMMON,
        /** Só do cliente. */
        CLIENT,
        /**
         * Regras do servidor, que os clientes recebem ao entrar. Fica na pasta de configuração, e um mundo pode ter a
         * dele em {@code serverconfig}.
         */
        SERVER,
        /** Lida na hora em que é registrada. */
        STARTUP;

        public String extension() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private final Type type;
    private final IConfigSpec spec;
    private final ModContainer container;
    private final String fileName;
    final ReentrantLock lock;
    LoadedConfig loaded;

    ModConfig(Type type, IConfigSpec spec, ModContainer container, String fileName, ReentrantLock lock) {
        this.type = type;
        this.spec = spec;
        this.container = container;
        this.fileName = fileName;
        this.lock = lock;
    }

    public Type getType() {
        return type;
    }

    public String getFileName() {
        return fileName;
    }

    public IConfigSpec getSpec() {
        return spec;
    }

    public String getModId() {
        return container.getModId();
    }

    public ModContainer getContainer() {
        return container;
    }

    /** @return {@code null} se ainda não foi lida */
    public IConfigSpec.ILoadedConfig getLoadedConfig() {
        return loaded;
    }

    public Path getFullPath() {
        if (loaded == null || loaded.path() == null) throw new IllegalStateException(
            fileName + " não está em um arquivo: ainda não foi lida ou veio do servidor");
        return loaded.path();
    }

    void setConfig(LoadedConfig config, Function<ModConfig, ModConfigEvent> event) {
        lock.lock();
        try {
            loaded = config;
            spec.acceptConfig(config);
            postConfigEvent(event);
        } finally {
            lock.unlock();
        }
    }

    void postConfigEvent(Function<ModConfig, ModConfigEvent> event) {
        container.acceptEvent(event.apply(this));
    }

    @Override
    public String toString() {
        return "ModConfig[" + fileName + "]";
    }
}
