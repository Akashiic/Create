package com.akashic.modern.server.packs.resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Um arquivo de recursos ou de dados. */
@FunctionalInterface
public interface Resource {

    InputStream open() throws IOException;

    default BufferedReader openAsReader() throws IOException {
        return new BufferedReader(new InputStreamReader(open(), StandardCharsets.UTF_8));
    }
}
