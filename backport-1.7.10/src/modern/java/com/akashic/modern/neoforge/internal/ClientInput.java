package com.akashic.modern.neoforge.internal;

import net.minecraft.client.Minecraft;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.client.gui.screens.ScreenInput;
import com.akashic.modern.neoforge.client.event.InputEvent;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforged.bus.api.Event;

/** Conta aos mods o que o teclado e o mouse fizeram, lendo o evento atual do LWJGL. */
public final class ClientInput {

    /** Quanto a roda do mouse anda por clique. */
    private static final double WHEEL_STEP = 120;

    private ClientInput() {}

    /** @return {@code null} se o mouse só andou */
    static Event mouseBefore() {
        int button = Mouse.getEventButton();
        if (button >= 0) return new InputEvent.MouseButton.Pre(button, mouseAction(), ScreenInput.modifiers());
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0 || Minecraft.getMinecraft().currentScreen != null) return null;
        return new InputEvent.MouseScrollingEvent(
            0,
            wheel / WHEEL_STEP,
            Mouse.isButtonDown(InputConstants.MOUSE_BUTTON_LEFT),
            Mouse.isButtonDown(InputConstants.MOUSE_BUTTON_MIDDLE),
            Mouse.isButtonDown(InputConstants.MOUSE_BUTTON_RIGHT),
            Mouse.getEventX(),
            Minecraft.getMinecraft().displayHeight - 1 - Mouse.getEventY());
    }

    /** @return se a tela aberta deve receber o evento do mouse */
    public static boolean mouseReachesScreen() {
        return Mouse.getEventButton() < 0 || !((InputEvent.MouseButton.Pre) NeoForge.EVENT_BUS.post(mouseBefore()))
            .isCanceled();
    }

    public static void mouseAfter() {
        int button = Mouse.getEventButton();
        if (button >= 0) NeoForge.EVENT_BUS
            .post(new InputEvent.MouseButton.Post(button, mouseAction(), ScreenInput.modifiers()));
    }

    private static int mouseAction() {
        return Mouse.getEventButtonState() ? InputConstants.PRESS : InputConstants.RELEASE;
    }

    public static void key() {
        int key = Keyboard.getEventKey();
        // Letras montadas fora do teclado chegam sem tecla, e o jogo moderno não avisa delas aqui.
        if (key == Keyboard.KEY_NONE) return;
        int action = !Keyboard.getEventKeyState() ? InputConstants.RELEASE
            : Keyboard.isRepeatEvent() ? InputConstants.REPEAT : InputConstants.PRESS;
        NeoForge.EVENT_BUS
            .post(new InputEvent.Key(InputConstants.fromLegacy(key), key, action, ScreenInput.modifiers()));
    }
}
