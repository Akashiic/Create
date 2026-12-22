package com.akashic.modern.world.ticks;

/** Ordem entre atualizações agendadas para o mesmo tick. */
public enum TickPriority {

    EXTREMELY_HIGH(-3),
    VERY_HIGH(-2),
    HIGH(-1),
    NORMAL(0),
    LOW(1),
    VERY_LOW(2),
    EXTREMELY_LOW(3);

    private final int value;

    TickPriority(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    /** O nível mais próximo de {@code value}. */
    public static TickPriority byValue(int value) {
        for (TickPriority priority : values()) if (priority.value >= value) return priority;
        return EXTREMELY_LOW;
    }
}
