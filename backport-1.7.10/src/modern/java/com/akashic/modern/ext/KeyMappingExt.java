package com.akashic.modern.ext;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.neoforge.client.settings.KeyModifier;
import com.akashic.modern.network.chat.Component;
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

    /** A tecla ou o botão escolhido pelo jogador, com o código do GLFW. */
    default InputConstants.Key getKey() {
        return InputConstants.ofLegacyBinding(self().getKeyCode());
    }

    default InputConstants.Key getDefaultKey() {
        return InputConstants.ofLegacyBinding(self().getKeyCodeDefault());
    }

    /** O 1.7.10 não tem combinações com Shift, Ctrl e Alt. */
    default KeyModifier getKeyModifier() {
        return KeyModifier.NONE;
    }

    /** Compara com a tecla de um evento de tela, que vem com o código do GLFW. */
    default boolean matches(int key, int scanCode) {
        int legacy = InputConstants.toLegacy(key);
        return legacy != 0 && self().getKeyCode() == legacy;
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

    /** Sem contextos nem combinações no 1.7.10, toda tecla vale em qualquer lugar. */
    default boolean isConflictContextAndModifierActive() {
        return true;
    }

    default boolean isActiveAndMatches(InputConstants.Key key) {
        return key != InputConstants.UNKNOWN && getKey() == key;
    }
}
