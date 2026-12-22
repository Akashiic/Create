package com.akashic.modern.client.assets;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import net.minecraft.util.StringTranslate;

import com.akashic.modern.network.chat.MutableComponent;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Os arquivos de idioma modernos no formato do 1.7.10. */
public final class LegacyLang {

    /** O 1.7.10 separa as linhas do arquivo de idioma; isto guarda o lugar de uma quebra dentro do texto. */
    private static final char NEWLINE = MutableComponent.NEWLINE;

    private LegacyLang() {}

    /**
     * Dá ao servidor dedicado os textos em inglês, como o NeoForge faz: eles aparecem no console e nos textos que o
     * servidor monta. Sem o jar oficial na pasta do servidor, o console mostra as chaves; quem joga não vê diferença.
     */
    public static void loadOnServer(File serverDir) throws IOException {
        OfficialJar jar = OfficialJar.find(serverDir);
        if (jar == null) return;
        for (String path : jar.list("assets/")) if (path.endsWith("/lang/en_us.json"))
            try (InputStream in = jar.open(path); InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                String text = convert(
                    new JsonParser().parse(reader)
                        .getAsJsonObject());
                StringTranslate.inject(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
            }
    }

    static String convert(JsonObject json) {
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
}
