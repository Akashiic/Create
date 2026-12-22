package com.akashic.modern.neoforged.fml;

/** Lado que decide as regras (servidor) ou que só mostra (cliente). Um jogo local tem os dois. */
public enum LogicalSide {

    CLIENT,
    SERVER;

    public boolean isServer() {
        return this == SERVER;
    }

    public boolean isClient() {
        return this == CLIENT;
    }
}
