package com.akashic.modern.neoforged.fml.config;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.neoforged.fml.ModContainer;
import com.akashic.modern.neoforged.fml.event.config.ModConfigEvent;
import com.akashic.modern.neoforged.fml.loading.FMLPaths;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.concurrent.SynchronizedConfig;
import com.electronwill.nightconfig.core.file.FileNotFoundAction;
import com.electronwill.nightconfig.core.file.FileWatcher;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.electronwill.nightconfig.core.io.ParsingMode;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.electronwill.nightconfig.toml.TomlFormat;

/** Lê, corrige, grava e vigia os arquivos de configuração. Os nomes e o formato são os do NeoForge. */
public final class ConfigTracker {

    public static final ConfigTracker INSTANCE = new ConfigTracker();

    private static final Logger LOGGER = LogManager.getLogger("Create/Config");
    private static final int BACKUPS = 5;

    private final Map<ModConfig.Type, List<ModConfig>> byType = new EnumMap<>(ModConfig.Type.class);
    private final Map<String, List<ModConfig>> byMod = new LinkedHashMap<>();
    private final Map<String, ModConfig> byFile = new LinkedHashMap<>();
    private final Map<String, ReentrantLock> locks = new LinkedHashMap<>();

    private ConfigTracker() {
        for (ModConfig.Type type : ModConfig.Type.values()) byType.put(type, new ArrayList<>());
    }

    // Registro

    public ModConfig registerConfig(ModConfig.Type type, IConfigSpec spec, ModContainer container) {
        return registerConfig(type, spec, container, container.getModId() + "-" + type.extension() + ".toml");
    }

    public ModConfig registerConfig(ModConfig.Type type, IConfigSpec spec, ModContainer container, String fileName) {
        ModConfig config;
        synchronized (this) {
            if (byFile.containsKey(fileName)) throw new IllegalStateException(
                "Dois mods usam o arquivo de configuração " + fileName + ": " + byFile.get(fileName).getModId()
                    + " e "
                    + container.getModId());
            config = new ModConfig(
                type,
                spec,
                container,
                fileName,
                locks.computeIfAbsent(container.getModId(), id -> new ReentrantLock()));
            byFile.put(fileName, config);
            byType.get(type)
                .add(config);
            byMod.computeIfAbsent(container.getModId(), id -> new ArrayList<>())
                .add(config);
        }
        spec.validateSpec(config);
        if (type == ModConfig.Type.STARTUP) open(config, FMLPaths.CONFIGDIR.get(), null);
        return config;
    }

    synchronized List<ModConfig> ofMod(String modId) {
        return List.copyOf(byMod.getOrDefault(modId, List.of()));
    }

    public synchronized Collection<ModConfig> ofType(ModConfig.Type type) {
        return List.copyOf(byType.get(type));
    }

    public synchronized ModConfig byFileName(String fileName) {
        return byFile.get(fileName);
    }

    // Leitura

    public void loadConfigs(ModConfig.Type type, Path folder) {
        loadConfigs(type, folder, null);
    }

    /** @param override pasta cujos arquivos, quando existem, valem no lugar dos de {@code folder}; pode ser null */
    public void loadConfigs(ModConfig.Type type, Path folder, Path override) {
        for (ModConfig config : ofType(type)) open(config, folder, override);
    }

    public void unloadConfigs(ModConfig.Type type) {
        for (ModConfig config : ofType(type)) close(config);
    }

    private static void open(ModConfig config, Path folder, Path override) {
        if (config.loaded != null) {
            LOGGER.warn("{} já estava aberta e vai ser lida de novo", config.getFileName());
            close(config);
        }
        Path file = folder.resolve(config.getFileName());
        if (override != null && Files.exists(override.resolve(config.getFileName())))
            file = override.resolve(config.getFileName());
        load(config, file, ModConfigEvent.Loading::new);
        Path watched = file;
        ClassLoader loader = Thread.currentThread()
            .getContextClassLoader();
        FileWatcher.defaultInstance()
            .addWatch(watched, () -> reload(config, watched, loader));
    }

    private static void close(ModConfig config) {
        LoadedConfig loaded = config.loaded;
        if (loaded == null) return;
        if (loaded.path() != null) FileWatcher.defaultInstance()
            .removeWatch(loaded.path());
        config.setConfig(null, ModConfigEvent.Unloading::new);
    }

    /** Chamado pela biblioteca, em outra thread, quando alguém mexe no arquivo. */
    private static void reload(ModConfig config, Path file, ClassLoader loader) {
        Thread thread = Thread.currentThread();
        ClassLoader before = thread.getContextClassLoader();
        thread.setContextClassLoader(loader);
        config.lock.lock();
        try {
            // O arquivo pode ter sido fechado enquanto o aviso esperava.
            if (config.loaded == null || !file.equals(config.loaded.path()) || !Files.exists(file)) return;
            LOGGER.debug("{} mudou, lendo de novo", config.getFileName());
            load(config, file, ModConfigEvent.Reloading::new);
        } catch (Throwable e) {
            LOGGER.error("Não foi possível ler {} de novo: {}", config.getFileName(), e.toString());
        } finally {
            config.lock.unlock();
            thread.setContextClassLoader(before);
        }
    }

    private static CommentedConfig empty() {
        return new SynchronizedConfig(TomlFormat.instance(), LinkedHashMap::new);
    }

    private static void load(ModConfig config, Path file, Function<ModConfig, ModConfigEvent> event) {
        CommentedConfig values = empty();
        try {
            if (Files.notExists(file)) create(config, file);
            try {
                TomlFormat.instance()
                    .createParser()
                    .parse(file, values, ParsingMode.REPLACE, FileNotFoundAction.THROW_ERROR);
            } catch (ParsingException e) {
                LOGGER.warn("{} não pôde ser entendido ({}); uma cópia foi guardada", file, e.getMessage());
                backUp(file);
                Files.delete(file);
                create(config, file);
                values = empty();
                TomlFormat.instance()
                    .createParser()
                    .parse(file, values, ParsingMode.REPLACE, FileNotFoundAction.THROW_ERROR);
            }
            if (!config.getSpec()
                .isCorrect(values)) {
                // Um arquivo recém-criado também passa por aqui, e nele não há nada a guardar.
                if (Files.size(file) > 0) {
                    LOGGER.warn("{} tem valores errados, faltando ou sobrando e vai ser corrigido", file);
                    backUp(file);
                }
                config.getSpec()
                    .correct(values);
                write(file, values);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível ler a configuração " + file, e);
        }
        config.setConfig(new LoadedConfig(values, file, config), event);
    }

    /** Parte do arquivo que o pacote de mods pôs em {@code defaultconfigs}, se houver, ou de um vazio. */
    private static void create(ModConfig config, Path file) throws IOException {
        Files.createDirectories(file.getParent());
        Path fallback = FMLPaths.GAMEDIR.get()
            .resolve("defaultconfigs")
            .resolve(config.getFileName());
        if (Files.exists(fallback)) Files.copy(fallback, file);
        else Files.createFile(file);
    }

    /** Guarda até cinco cópias: {@code nome-1.toml.bak} é a mais nova. */
    private static void backUp(Path file) {
        String name = file.getFileName()
            .toString();
        String base = name.endsWith(".toml") ? name.substring(0, name.length() - 5) : name;
        String extension = name.substring(base.length());
        try {
            for (int i = BACKUPS; i > 0; i--) {
                Path from = i == 1 ? file : file.resolveSibling(base + "-" + (i - 1) + extension + ".bak");
                if (!Files.exists(from)) continue;
                Path to = file.resolveSibling(base + "-" + i + extension + ".bak");
                if (i == 1) Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING);
                else Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            LOGGER.warn("Não foi possível guardar uma cópia de {}: {}", file, e.toString());
        }
    }

    static void write(Path file, CommentedConfig values) {
        TomlFormat.instance()
            .createWriter()
            .write(values, file, WritingMode.REPLACE_ATOMIC);
    }

    // Sincronização

    /** @return os valores em uso, como ficariam no arquivo, ou {@code null} se a configuração está fechada */
    public static String contents(ModConfig config) {
        LoadedConfig loaded = config.loaded;
        return loaded == null ? null
            : TomlFormat.instance()
                .createWriter()
                .writeToString(loaded.config());
    }

    /** Troca os valores pelos que o servidor mandou, sem mexer no arquivo do cliente. */
    public static void acceptSyncedConfig(ModConfig config, byte[] toml) {
        CommentedConfig values = empty();
        TomlFormat.instance()
            .createParser()
            .parse(new ByteArrayInputStream(toml), values, ParsingMode.REPLACE);
        if (!config.getSpec()
            .isCorrect(values)) {
            LOGGER.warn("O servidor mandou valores que esta versão não conhece em {}", config.getFileName());
            config.getSpec()
                .correct(values);
        }
        config.setConfig(new LoadedConfig(values, null, config), ModConfigEvent.Reloading::new);
    }

    /** Se as configurações do servidor já têm valores, o que só acontece com um mundo aberto ou em conexão. */
    public boolean serverConfigsLoaded() {
        for (ModConfig config : ofType(ModConfig.Type.SERVER)) if (config.loaded == null) return false;
        return true;
    }

    /** Usa os valores padrão nas configurações do servidor que ele não mandou. */
    public void loadDefaultServerConfigs() {
        for (ModConfig config : ofType(ModConfig.Type.SERVER)) {
            if (config.loaded != null) continue;
            CommentedConfig values = empty();
            config.getSpec()
                .correct(values);
            config.setConfig(new LoadedConfig(values, null, config), ModConfigEvent.Loading::new);
        }
    }
}
