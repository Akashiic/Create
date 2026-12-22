package com.akashic.modern.client.assets;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * O jar oficial do Create, de onde saem texturas, modelos e sons. Eles não podem ser redistribuídos, então cada
 * jogador baixa o jar e o deixa em {@code .minecraft/create/}. Não pode ser em {@code mods/}, porque ali as classes do
 * Create moderno entrariam no classpath e esconderiam as do port.
 */
public final class OfficialJar {

    public static final String FOLDER = "create";
    public static final String OVERRIDE = "create.officialJar";
    public static final String DOWNLOAD = "https://modrinth.com/mod/create/version/1.21.1-6.0.10";
    /** Arquivo que só existe no jar do Create 6, usado para reconhecer o jar certo. */
    private static final String MARKER = "assets/create/models/block/shaft.json";
    private static final Logger LOG = LogManager.getLogger("Create");

    private final File file;
    private final ZipFile zip;
    /** Conteúdo dos jars embutidos que têm assets (Ponder e Flywheel). */
    private final Map<String, byte[]> nested = new HashMap<>();

    private OfficialJar(File file, ZipFile zip) throws IOException {
        this.file = file;
        this.zip = zip;
        List<ZipEntry> jars = new ArrayList<>();
        zip.stream()
            .filter(
                e -> e.getName()
                    .startsWith("META-INF/jarjar/")
                    && e.getName()
                        .endsWith(".jar"))
            .forEach(jars::add);
        for (ZipEntry jar : jars) try (ZipInputStream in = new ZipInputStream(zip.getInputStream(jar))) {
            for (ZipEntry e; (e = in.getNextEntry()) != null;)
                if (!e.isDirectory() && e.getName()
                    .startsWith("assets/")) nested.put(e.getName(), in.readAllBytes());
        }
    }

    /** @return o jar, ou {@code null} se não houver um válido na pasta */
    public static OfficialJar find(File gameDir) {
        String override = System.getProperty(OVERRIDE);
        File[] candidates = override != null ? new File[] { new File(override) }
            : new File(gameDir, FOLDER).listFiles((dir, name) -> name.endsWith(".jar"));
        if (candidates == null) return null;
        for (File candidate : candidates) {
            ZipFile zip = null;
            try {
                zip = new ZipFile(candidate);
                if (zip.getEntry(MARKER) != null) {
                    LOG.info("Lendo os assets do Create de {}", candidate);
                    return new OfficialJar(candidate, zip);
                }
                LOG.warn("{} não é o jar do Create 6 para o Minecraft moderno", candidate);
                zip.close();
            } catch (IOException e) {
                LOG.error("Não deu para ler {}", candidate, e);
            }
        }
        return null;
    }

    public File getFile() {
        return file;
    }

    public boolean has(String path) {
        return zip.getEntry(path) != null || nested.containsKey(path);
    }

    /** @return o conteúdo, ou {@code null} se o arquivo não existir */
    public InputStream open(String path) throws IOException {
        ZipEntry entry = zip.getEntry(path);
        if (entry != null) return zip.getInputStream(entry);
        byte[] data = nested.get(path);
        return data == null ? null : new ByteArrayInputStream(data);
    }

    /** Nomes de todos os arquivos que começam com {@code prefix}. */
    public List<String> list(String prefix) {
        List<String> names = new ArrayList<>();
        zip.stream()
            .map(ZipEntry::getName)
            .filter(n -> n.startsWith(prefix) && !n.endsWith("/"))
            .forEach(names::add);
        for (String n : nested.keySet()) if (n.startsWith(prefix)) names.add(n);
        return names;
    }
}
