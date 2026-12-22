package com.akashic.modern.util;

import java.io.Reader;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Leitura de JSON. */
public final class GsonHelper {

    private GsonHelper() {}

    public static JsonObject parse(Reader reader) {
        return new JsonParser().parse(reader)
            .getAsJsonObject();
    }
}
