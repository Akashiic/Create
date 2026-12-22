package com.akashic.modern.client.assets;

import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Converte o sounds.json moderno para o que o 1.7.10 entende. */
final class LegacySounds {

    private LegacySounds() {}

    static String convert(JsonObject modern) {
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> e : modern.entrySet()) {
            JsonArray kept = new JsonArray();
            for (JsonElement sound : e.getValue()
                .getAsJsonObject()
                .getAsJsonArray("sounds")) {
                // Referências a eventos do jogo moderno são resolvidas em código, onde há nome equivalente no 1.7.10.
                boolean event = sound.isJsonObject() && sound.getAsJsonObject()
                    .has("type")
                    && "event".equals(
                        sound.getAsJsonObject()
                            .get("type")
                            .getAsString());
                if (!event) kept.add(sound);
            }
            JsonObject entry = new JsonObject();
            entry.addProperty("category", "block");
            entry.add("sounds", kept);
            if (kept.size() > 0) out.add(e.getKey(), entry);
        }
        return out.toString();
    }
}
