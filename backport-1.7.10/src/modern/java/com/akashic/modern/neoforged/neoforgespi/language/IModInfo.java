package com.akashic.modern.neoforged.neoforgespi.language;

/** O que um mod diz sobre si mesmo. */
public interface IModInfo {

    /** Versão de um mod. {@link #toString()} devolve o texto que ele declarou. */
    record Version(String text) {

        @Override
        public String toString() {
            return text;
        }
    }

    String getModId();

    String getDisplayName();

    String getDescription();

    Version getVersion();

    default String getNamespace() {
        return getModId();
    }
}
