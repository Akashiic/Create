package com.akashic.modern.sounds;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.util.ResourceLocation;

/** Do nome moderno de um som do jogo para o que o 1.7.10 toca. */
public final class LegacySoundNames {

    private static final Map<String, String> TABLE = read();

    private LegacySoundNames() {}

    private static Map<String, String> read() {
        Map<String, String> table = new HashMap<>();
        try (BufferedReader in = new BufferedReader(
            new InputStreamReader(
                LegacySoundNames.class.getResourceAsStream("/flattening/sounds.txt"),
                StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null;) {
                String[] words = line.split(" ");
                if (words.length == 2) table.put(words[0], words[1]);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return table;
    }

    public static String get(ResourceLocation sound) {
        if (!sound.getResourceDomain()
            .equals("minecraft")) return sound.toString();
        String path = sound.getResourcePath();
        return TABLE.getOrDefault(path, path);
    }
}
