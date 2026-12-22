package com.akashic.modern.core.component;

public record TypedDataComponent<T>(DataComponentType<T> type, T value) {}
