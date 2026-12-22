package com.akashic.modern.server.packs.resources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Um arquivo dos recursos ou dos dados. */
public final class Resource {

    @FunctionalInterface
    public interface Source {

        InputStream open() throws IOException;
    }

    private final Source source;

    public Resource(Source source) {
        this.source = source;
    }

    public InputStream open() throws IOException {
        return source.open();
    }

    public BufferedReader openAsReader() throws IOException {
        return new BufferedReader(new InputStreamReader(open(), StandardCharsets.UTF_8));
    }
}
