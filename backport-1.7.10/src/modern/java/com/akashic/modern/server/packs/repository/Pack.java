package com.akashic.modern.server.packs.repository;

import com.akashic.modern.server.packs.PackResources;

/** Um {@link PackResources} e o lugar dele em relação aos arquivos dos mods. */
public record Pack(PackResources resources, Position position) {

    public enum Position {

        /** Vence os arquivos dos mods. */
        TOP,
        /** Só vale onde os mods não têm um arquivo com o mesmo nome. */
        BOTTOM
    }
}
