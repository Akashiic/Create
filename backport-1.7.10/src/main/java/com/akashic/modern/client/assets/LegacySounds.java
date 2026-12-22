package com.akashic.modern.client.assets;

import java.util.Map;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.sounds.SoundAliases;
import com.akashic.modern.client.sounds.SoundDistances;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Converte o sounds.json moderno para o que o 1.7.10 entende. O alcance de cada arquivo e as referências a outros sons
 * não cabem no formato dele e vão para {@link SoundDistances} e {@link SoundAliases}.
 */
final class LegacySounds {

    private static final String DOMAIN = "create";

    private LegacySounds() {}

    static String convert(JsonObject modern) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> e : modern.entrySet()) {
            JsonArray kept = new JsonArray();
            for (JsonElement sound : e.getValue()
                .getAsJsonObject()
                .getAsJsonArray("sounds"))
                if (!sound.isJsonObject() || !keepAside(e.getKey(), sound.getAsJsonObject())) kept.add(sound);
            JsonObject entry = new JsonObject();
            entry.addProperty("category", "block");
            entry.add("sounds", kept);
            // Fica mesmo vazio, para as referências terem onde entrar depois.
            out.add(e.getKey(), entry);
        }
        return out.toString();
    }

    /** Guarda o que o 1.7.10 não sabe ler. Devolve se o som é só uma referência a outro. */
    private static boolean keepAside(String event, JsonObject sound) {
        ResourceLocation name = new ResourceLocation(
            sound.get("name")
                .getAsString());
        if (sound.has("type") && "event".equals(
            sound.get("type")
                .getAsString())) {
            SoundAliases.refer(new ResourceLocation(DOMAIN, event), name);
            return true;
        }
        if (sound.has("attenuation_distance")) SoundDistances.set(
            name,
            sound.get("attenuation_distance")
                .getAsInt());
        return false;
    }
}
