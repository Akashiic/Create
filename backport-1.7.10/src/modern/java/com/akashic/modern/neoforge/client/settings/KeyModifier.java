package com.akashic.modern.neoforge.client.settings;

import java.util.ArrayList;
import java.util.List;

import com.akashic.modern.blaze3d.platform.GLFW;
import com.akashic.modern.blaze3d.platform.InputConstants;

/** Tecla que se segura junto com outra. */
public enum KeyModifier {

    CONTROL(GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL),
    SHIFT(GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT),
    ALT(GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT),
    NONE;

    private final int[] keys;

    KeyModifier(int... keys) {
        this.keys = keys;
    }

    public boolean matches(InputConstants.Key key) {
        for (int k : keys) if (key.type() == InputConstants.Type.KEYSYM && key.value() == k) return true;
        return false;
    }

    public boolean isActive() {
        for (int k : keys) if (InputConstants.isKeyDown(0, k)) return true;
        return this == NONE;
    }

    /** As que estão seguradas agora, sem contar {@link #NONE}. */
    public static List<KeyModifier> getActiveModifiers() {
        List<KeyModifier> active = new ArrayList<>();
        for (KeyModifier m : values()) if (m != NONE && m.isActive()) active.add(m);
        return active;
    }
}
