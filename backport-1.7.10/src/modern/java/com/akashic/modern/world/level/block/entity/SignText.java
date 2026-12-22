package com.akashic.modern.world.level.block.entity;

import java.util.List;
import java.util.stream.IntStream;

import com.akashic.modern.network.chat.Component;

/** As quatro linhas de um lado da placa. Imutável. */
public record SignText(List<Component> lines) {

    public static final int LINES = 4;

    public SignText() {
        this(
            IntStream.range(0, LINES)
                .mapToObj(i -> Component.empty())
                .map(Component.class::cast)
                .toList());
    }

    public SignText {
        lines = List.copyOf(lines);
        if (lines.size() != LINES) throw new IllegalArgumentException("Uma placa tem " + LINES + " linhas");
    }

    public Component getMessage(int line, boolean filtered) {
        return lines.get(line);
    }

    public Component[] getMessages(boolean filtered) {
        return lines.toArray(Component[]::new);
    }

    public SignText setMessage(int line, Component text) {
        Component[] changed = getMessages(false);
        changed[line] = text;
        return new SignText(List.of(changed));
    }
}
