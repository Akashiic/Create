package com.akashic.modern.neoforged.bus.api;

/** Ordem em que os ouvintes são chamados, da primeira para a última. */
public enum EventPriority {
    HIGHEST,
    HIGH,
    NORMAL,
    LOW,
    LOWEST
}
