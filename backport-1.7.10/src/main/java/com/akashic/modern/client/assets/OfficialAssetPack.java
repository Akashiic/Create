package com.akashic.modern.client.assets;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.server.packs.resources.ListsFiles;
import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Mostra o {@link OfficialJar} ao 1.7.10 como um pacote de recursos, traduzindo os caminhos e formatos que mudaram:
 * a pasta das texturas, os arquivos de idioma e o sounds.json. Fica abaixo dos pacotes do jogador, que por isso podem
 * trocar qualquer arquivo usando o caminho do 1.7.10.
 */
public class OfficialAssetPack implements IResourcePack, ListsFiles {

    /** O 1.7.10 separa as linhas do arquivo de idioma; isto guarda o lugar de uma quebra dentro do texto. */
    public static final char NEWLINE = MutableComponent.NEWLINE;

    private final OfficialJar jar;
    private final Set<String> domains;

    public OfficialAssetPack(OfficialJar jar) {
        this.jar = jar;
        ImmutableSet.Builder<String> found = ImmutableSet.builder();
        for (String name : jar.list("assets/")) {
            String domain = name.split("/", 3)[1];
            if (!domain.equals("minecraft")) found.add(domain);
        }
        domains = found.build();
    }

    static String translate(ResourceLocation location) {
        String path = location.getResourcePath();
        // O atlas do 1.7.10 procura "textures/blocks/<nome>", e os nomes modernos já trazem a pasta ("block/shaft").
        if (path.startsWith("textures/blocks/")) path = "textures/" + path.substring("textures/blocks/".length());
        else if (path.startsWith("textures/items/")) path = "textures/" + path.substring("textures/items/".length());
        else if (path.startsWith("lang/") && path.endsWith(".lang"))
            path = path.substring(0, path.length() - 5).toLowerCase(Locale.ROOT) + ".json";
        return "assets/" + location.getResourceDomain() + "/" + path;
    }

    @Override
    public boolean resourceExists(ResourceLocation location) {
        return domains.contains(location.getResourceDomain()) && jar.has(translate(location));
    }

    @Override
    public InputStream getInputStream(ResourceLocation location) throws IOException {
        String path = translate(location);
        InputStream in = jar.open(path);
        if (in == null) throw new FileNotFoundException(path);
        if (path.contains("/lang/")) return convert(in, OfficialAssetPack::lang);
        if (path.endsWith("/sounds.json")) return convert(in, LegacySounds::convert);
        return in;
    }

    private interface Converter {

        String apply(JsonObject json);
    }

    private static InputStream convert(InputStream in, Converter converter) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            String text = converter.apply(new JsonParser().parse(reader)
                .getAsJsonObject());
            return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static String lang(JsonObject json) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, JsonElement> e : json.entrySet()) {
            if (!e.getValue()
                .isJsonPrimitive()) continue;
            String key = e.getKey();
            String value = e.getValue()
                .getAsString()
                .replace("\r", "")
                .replace('\n', NEWLINE);
            out.append(key)
                .append('=')
                .append(value)
                .append('\n');
            // O 1.7.10 acrescenta ".name" ao procurar o nome de blocos, itens e entidades.
            if (key.startsWith("block.") || key.startsWith("item.") || key.startsWith("entity.")) out.append(key)
                .append(".name=")
                .append(value)
                .append('\n');
        }
        return out.toString();
    }

    @Override
    public List<String> listFiles(String prefix) {
        return jar.list(prefix);
    }

    @Override
    public Set<String> getResourceDomains() {
        return domains;
    }

    @Override
    public IMetadataSection getPackMetadata(IMetadataSerializer serializer, String section) {
        return null;
    }

    @Override
    public BufferedImage getPackImage() throws IOException {
        throw new FileNotFoundException("pack.png");
    }

    @Override
    public String getPackName() {
        return "Create (jar oficial)";
    }
}
