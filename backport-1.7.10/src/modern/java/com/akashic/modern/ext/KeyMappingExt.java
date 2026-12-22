package com.akashic.modern.ext;

import com.akashic.modern.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Métodos do jogo moderno acrescentados a {@link KeyBinding}. */
public interface KeyMappingExt {

    private KeyBinding self() {
        return (KeyBinding) this;
    }

    /** Está sendo segurada, sem telas abertas. */
    default boolean isDown() {
        return self().getIsKeyPressed();
    }

    default void setDown(boolean down) {
        KeyBinding.setKeyBindState(self().getKeyCode(), down);
    }

    /** Lê o teclado ou o mouse na hora, mesmo com uma tela aberta. */
    default boolean isPhysicallyDown() {
        int code = self().getKeyCode();
        if (code == 0) return false;
        return code < 0 ? Mouse.isButtonDown(code + 100) : Keyboard.isKeyDown(code);
    }

    default boolean isUnbound() {
        return self().getKeyCode() == 0;
    }

    default boolean consumeClick() {
        return self().isPressed();
    }

    /** Compara com a tecla de um evento: {@code key} é o código do LWJGL 2, igual ao que o 1.7.10 guarda. */
    default boolean matches(int key, int scanCode) {
        return key != 0 && self().getKeyCode() == key;
    }

    default boolean matchesMouse(int button) {
        return self().getKeyCode() == button - 100;
    }

    default Component getTranslatedKeyMessage() {
        return Component.literal(GameSettings.getKeyDisplayString(self().getKeyCode()));
    }

    default String saveString() {
        return "key." + self().getKeyCode();
    }

    default boolean isActiveAndMatches(int key) {
        return Minecraft.getMinecraft().currentScreen == null && matches(key, 0);
    }
}
