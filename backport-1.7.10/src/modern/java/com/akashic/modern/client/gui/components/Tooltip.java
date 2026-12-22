package com.akashic.modern.client.gui.components;

import java.util.List;

import net.minecraft.client.Minecraft;

import com.akashic.modern.network.chat.Component;
import com.akashic.modern.util.FormattedCharSequence;

/** Dica de um componente, quebrada em linhas de no máximo 170 pontos. */
public final class Tooltip {

    private static final int MAX_WIDTH = 170;

    private final Component message;
    private List<FormattedCharSequence> lines;

    private Tooltip(Component message) {
        this.message = message;
    }

    public static Tooltip create(Component message) {
        return new Tooltip(message);
    }

    public static Tooltip create(Component message, Component narration) {
        return new Tooltip(message);
    }

    public Component getMessage() {
        return message;
    }

    public List<FormattedCharSequence> toCharSequence(Minecraft minecraft) {
        if (lines == null) lines = minecraft.fontRenderer.split(message, MAX_WIDTH);
        return lines;
    }
}
