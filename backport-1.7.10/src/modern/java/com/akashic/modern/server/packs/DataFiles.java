package com.akashic.modern.server.packs;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.server.packs.repository.Pack;
import com.akashic.modern.server.packs.repository.Pack.Position;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.versioning.ArtifactVersion;

/**
 * Arquivos de {@code data/<domínio>/}, onde o jogo moderno guarda receitas, tags e tabelas. São lidos do jar do Create
 * e dos mods que dependem dele.
 */
public final class DataFiles {

    private static final Logger LOGGER = LogManager.getLogger("Create");
    private static final String OWNER = "create";
    private static final String EXTENSION = ".json";

    /**
     * Um arquivo lido.
     *
     * @param name domínio e caminho dentro da pasta pedida, sem a extensão
     * @param mod  mod de onde veio
     */
    public record DataFile(ResourceLocation name, String mod, JsonElement json) {}

    /** Mod e o jar ou pasta onde ele está. */
    private record Jar(String mod, Path path) {}

    private static final List<Pack> EXTRA = new ArrayList<>();
    private static List<Jar> jars;

    private DataFiles() {}

    /**
     * Lê {@code data/<domínio>/<folder>/**.json} de todos os domínios. Um arquivo pode aparecer uma vez por mod, na
     * ordem de carregamento deles; nas pastas em que só um vale, é o último, como em {@link #top}.
     */
    public static List<DataFile> json(String folder) {
        List<DataFile> found = new ArrayList<>();
        extra(Position.BOTTOM, folder, found);
        for (Jar jar : jars()) json(jar.mod, jar.path, folder, found::add);
        extra(Position.TOP, folder, found);
        return found;
    }

    /** Como {@link #json}, só com o arquivo que vale para cada nome. */
    public static Collection<DataFile> top(String folder) {
        Map<ResourceLocation, DataFile> found = new LinkedHashMap<>();
        for (DataFile file : json(folder)) found.put(file.name, file);
        return found.values();
    }

    /** Acrescenta arquivos que não estão em jar nenhum. */
    public static synchronized void add(Pack pack) {
        EXTRA.add(pack);
    }

    private static synchronized void extra(Position position, String folder, List<DataFile> found) {
        for (Pack pack : EXTRA) if (pack.position() == position) pack.resources()
            .listJson(
                folder,
                (name, json) -> found.add(
                    new DataFile(
                        name,
                        pack.resources()
                            .packId(),
                        json)));
    }

    /** Lê de um jar ou pasta só. Um arquivo com erro é avisado no log e fica de fora, como no jogo moderno. */
    static void json(String mod, Path jar, String folder, Consumer<DataFile> found) {
        if (Files.isDirectory(jar)) {
            read(mod, jar, folder, found);
            return;
        }
        try (FileSystem zip = FileSystems.newFileSystem(jar, (ClassLoader) null)) {
            read(mod, zip.getPath("/"), folder, found);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível abrir " + jar, e);
        }
    }

    private static void read(String mod, Path root, String folder, Consumer<DataFile> found) {
        Path data = root.resolve("data");
        if (!Files.isDirectory(data)) return;
        for (Path namespace : sorted(data, 1)) {
            Path base = namespace.resolve(folder);
            if (!Files.isDirectory(base)) continue;
            String domain = plain(namespace.getFileName());
            for (Path file : sorted(base, Integer.MAX_VALUE)) {
                String path = plain(base.relativize(file));
                if (!path.endsWith(EXTENSION) || !Files.isRegularFile(file)) continue;
                ResourceLocation name = new ResourceLocation(
                    domain,
                    path.substring(0, path.length() - EXTENSION.length()));
                JsonElement json;
                try (Reader in = new InputStreamReader(Files.newInputStream(file), StandardCharsets.UTF_8)) {
                    json = new JsonParser().parse(in);
                } catch (IOException | JsonParseException e) {
                    LOGGER.error("Não foi possível ler {} de {}: {}", folder + "/" + name, mod, e.toString());
                    continue;
                }
                found.accept(new DataFile(name, mod, json));
            }
        }
    }

    /** A ordem dentro de um jar não é garantida, e a das receitas aparece para o jogador. */
    private static List<Path> sorted(Path folder, int depth) {
        try (Stream<Path> files = Files.walk(folder, depth)) {
            return files.filter(p -> !p.equals(folder))
                .sorted((a, b) -> plain(a).compareTo(plain(b)))
                .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String plain(Path path) {
        String text = path.toString()
            .replace('\\', '/');
        return text.endsWith("/") ? text.substring(0, text.length() - 1) : text;
    }

    private static synchronized List<Jar> jars() {
        if (jars != null) return jars;
        List<Jar> found = new ArrayList<>();
        Set<Path> seen = new LinkedHashSet<>();
        for (ModContainer mod : Loader.instance()
            .getActiveModList()) {
            if (!usesData(mod) || mod.getSource() == null) continue;
            Path path = mod.getSource()
                .toPath();
            if (Files.exists(path) && seen.add(path)) found.add(new Jar(mod.getModId(), path));
        }
        return jars = found;
    }

    private static boolean usesData(ModContainer mod) {
        if (mod.getModId()
            .equals(OWNER)) return true;
        for (ArtifactVersion needed : mod.getDependencies()) if (needed.getLabel()
            .equals(OWNER)) return true;
        return false;
    }
}
