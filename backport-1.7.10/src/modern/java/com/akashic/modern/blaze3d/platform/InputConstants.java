package com.akashic.modern.blaze3d.platform;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.settings.GameSettings;

import org.lwjgl.input.Keyboard;

import com.akashic.modern.network.chat.Component;

/**
 * Teclas e botões do mouse. O port inteiro usa os códigos do GLFW; {@link #toLegacy} e {@link #fromLegacy} convertem na
 * fronteira com o 1.7.10, que usa os do LWJGL 2 e, para o mouse, o número do botão menos 100.
 */
public final class InputConstants {

    public static final int PRESS = 1;
    public static final int RELEASE = 0;
    public static final int REPEAT = 2;
    public static final int MOUSE_BUTTON_LEFT = 0;
    public static final int MOUSE_BUTTON_RIGHT = 1;
    public static final int MOUSE_BUTTON_MIDDLE = 2;
    public static final int MOD_CONTROL = GLFW.GLFW_MOD_CONTROL;

    public static final int KEY_SPACE = GLFW.GLFW_KEY_SPACE;
    public static final int KEY_0 = GLFW.GLFW_KEY_0;
    public static final int KEY_1 = GLFW.GLFW_KEY_1;
    public static final int KEY_2 = GLFW.GLFW_KEY_2;
    public static final int KEY_3 = GLFW.GLFW_KEY_3;
    public static final int KEY_4 = GLFW.GLFW_KEY_4;
    public static final int KEY_5 = GLFW.GLFW_KEY_5;
    public static final int KEY_6 = GLFW.GLFW_KEY_6;
    public static final int KEY_7 = GLFW.GLFW_KEY_7;
    public static final int KEY_8 = GLFW.GLFW_KEY_8;
    public static final int KEY_9 = GLFW.GLFW_KEY_9;
    public static final int KEY_EQUALS = GLFW.GLFW_KEY_EQUAL;
    public static final int KEY_A = GLFW.GLFW_KEY_A;
    public static final int KEY_B = GLFW.GLFW_KEY_B;
    public static final int KEY_C = GLFW.GLFW_KEY_C;
    public static final int KEY_D = GLFW.GLFW_KEY_D;
    public static final int KEY_E = GLFW.GLFW_KEY_E;
    public static final int KEY_F = GLFW.GLFW_KEY_F;
    public static final int KEY_G = GLFW.GLFW_KEY_G;
    public static final int KEY_H = GLFW.GLFW_KEY_H;
    public static final int KEY_I = GLFW.GLFW_KEY_I;
    public static final int KEY_J = GLFW.GLFW_KEY_J;
    public static final int KEY_K = GLFW.GLFW_KEY_K;
    public static final int KEY_L = GLFW.GLFW_KEY_L;
    public static final int KEY_M = GLFW.GLFW_KEY_M;
    public static final int KEY_N = GLFW.GLFW_KEY_N;
    public static final int KEY_O = GLFW.GLFW_KEY_O;
    public static final int KEY_P = GLFW.GLFW_KEY_P;
    public static final int KEY_Q = GLFW.GLFW_KEY_Q;
    public static final int KEY_R = GLFW.GLFW_KEY_R;
    public static final int KEY_S = GLFW.GLFW_KEY_S;
    public static final int KEY_T = GLFW.GLFW_KEY_T;
    public static final int KEY_U = GLFW.GLFW_KEY_U;
    public static final int KEY_V = GLFW.GLFW_KEY_V;
    public static final int KEY_W = GLFW.GLFW_KEY_W;
    public static final int KEY_X = GLFW.GLFW_KEY_X;
    public static final int KEY_Y = GLFW.GLFW_KEY_Y;
    public static final int KEY_Z = GLFW.GLFW_KEY_Z;
    public static final int KEY_ESCAPE = GLFW.GLFW_KEY_ESCAPE;
    public static final int KEY_RETURN = GLFW.GLFW_KEY_ENTER;
    public static final int KEY_TAB = GLFW.GLFW_KEY_TAB;
    public static final int KEY_BACKSPACE = GLFW.GLFW_KEY_BACKSPACE;
    public static final int KEY_INSERT = GLFW.GLFW_KEY_INSERT;
    public static final int KEY_DELETE = GLFW.GLFW_KEY_DELETE;
    public static final int KEY_RIGHT = GLFW.GLFW_KEY_RIGHT;
    public static final int KEY_LEFT = GLFW.GLFW_KEY_LEFT;
    public static final int KEY_DOWN = GLFW.GLFW_KEY_DOWN;
    public static final int KEY_UP = GLFW.GLFW_KEY_UP;
    public static final int KEY_PAGEUP = GLFW.GLFW_KEY_PAGE_UP;
    public static final int KEY_PAGEDOWN = GLFW.GLFW_KEY_PAGE_DOWN;
    public static final int KEY_HOME = GLFW.GLFW_KEY_HOME;
    public static final int KEY_END = GLFW.GLFW_KEY_END;
    public static final int KEY_CAPSLOCK = GLFW.GLFW_KEY_CAPS_LOCK;
    public static final int KEY_NUMPADENTER = GLFW.GLFW_KEY_KP_ENTER;
    public static final int KEY_LSHIFT = GLFW.GLFW_KEY_LEFT_SHIFT;
    public static final int KEY_LCONTROL = GLFW.GLFW_KEY_LEFT_CONTROL;
    public static final int KEY_LALT = GLFW.GLFW_KEY_LEFT_ALT;
    public static final int KEY_RSHIFT = GLFW.GLFW_KEY_RIGHT_SHIFT;
    public static final int KEY_RCONTROL = GLFW.GLFW_KEY_RIGHT_CONTROL;
    public static final int KEY_RALT = GLFW.GLFW_KEY_RIGHT_ALT;

    /** As teclas que só um dos dois conhece passam com o código do LWJGL somado a isto, para não se confundirem. */
    private static final int UNMAPPED = 1000;
    private static final int[] TO_LEGACY = new int[GLFW.GLFW_KEY_MENU + 1];
    private static final int[] FROM_LEGACY = new int[Keyboard.KEYBOARD_SIZE];

    static {
        Arrays.fill(FROM_LEGACY, GLFW.GLFW_KEY_UNKNOWN);
        pair(GLFW.GLFW_KEY_SPACE, Keyboard.KEY_SPACE);
        pair(GLFW.GLFW_KEY_APOSTROPHE, Keyboard.KEY_APOSTROPHE);
        pair(GLFW.GLFW_KEY_COMMA, Keyboard.KEY_COMMA);
        pair(GLFW.GLFW_KEY_MINUS, Keyboard.KEY_MINUS);
        pair(GLFW.GLFW_KEY_PERIOD, Keyboard.KEY_PERIOD);
        pair(GLFW.GLFW_KEY_SLASH, Keyboard.KEY_SLASH);
        pair(GLFW.GLFW_KEY_0, Keyboard.KEY_0);
        pair(GLFW.GLFW_KEY_1, Keyboard.KEY_1);
        pair(GLFW.GLFW_KEY_2, Keyboard.KEY_2);
        pair(GLFW.GLFW_KEY_3, Keyboard.KEY_3);
        pair(GLFW.GLFW_KEY_4, Keyboard.KEY_4);
        pair(GLFW.GLFW_KEY_5, Keyboard.KEY_5);
        pair(GLFW.GLFW_KEY_6, Keyboard.KEY_6);
        pair(GLFW.GLFW_KEY_7, Keyboard.KEY_7);
        pair(GLFW.GLFW_KEY_8, Keyboard.KEY_8);
        pair(GLFW.GLFW_KEY_9, Keyboard.KEY_9);
        pair(GLFW.GLFW_KEY_SEMICOLON, Keyboard.KEY_SEMICOLON);
        pair(GLFW.GLFW_KEY_EQUAL, Keyboard.KEY_EQUALS);
        pair(GLFW.GLFW_KEY_A, Keyboard.KEY_A);
        pair(GLFW.GLFW_KEY_B, Keyboard.KEY_B);
        pair(GLFW.GLFW_KEY_C, Keyboard.KEY_C);
        pair(GLFW.GLFW_KEY_D, Keyboard.KEY_D);
        pair(GLFW.GLFW_KEY_E, Keyboard.KEY_E);
        pair(GLFW.GLFW_KEY_F, Keyboard.KEY_F);
        pair(GLFW.GLFW_KEY_G, Keyboard.KEY_G);
        pair(GLFW.GLFW_KEY_H, Keyboard.KEY_H);
        pair(GLFW.GLFW_KEY_I, Keyboard.KEY_I);
        pair(GLFW.GLFW_KEY_J, Keyboard.KEY_J);
        pair(GLFW.GLFW_KEY_K, Keyboard.KEY_K);
        pair(GLFW.GLFW_KEY_L, Keyboard.KEY_L);
        pair(GLFW.GLFW_KEY_M, Keyboard.KEY_M);
        pair(GLFW.GLFW_KEY_N, Keyboard.KEY_N);
        pair(GLFW.GLFW_KEY_O, Keyboard.KEY_O);
        pair(GLFW.GLFW_KEY_P, Keyboard.KEY_P);
        pair(GLFW.GLFW_KEY_Q, Keyboard.KEY_Q);
        pair(GLFW.GLFW_KEY_R, Keyboard.KEY_R);
        pair(GLFW.GLFW_KEY_S, Keyboard.KEY_S);
        pair(GLFW.GLFW_KEY_T, Keyboard.KEY_T);
        pair(GLFW.GLFW_KEY_U, Keyboard.KEY_U);
        pair(GLFW.GLFW_KEY_V, Keyboard.KEY_V);
        pair(GLFW.GLFW_KEY_W, Keyboard.KEY_W);
        pair(GLFW.GLFW_KEY_X, Keyboard.KEY_X);
        pair(GLFW.GLFW_KEY_Y, Keyboard.KEY_Y);
        pair(GLFW.GLFW_KEY_Z, Keyboard.KEY_Z);
        pair(GLFW.GLFW_KEY_LEFT_BRACKET, Keyboard.KEY_LBRACKET);
        pair(GLFW.GLFW_KEY_BACKSLASH, Keyboard.KEY_BACKSLASH);
        pair(GLFW.GLFW_KEY_RIGHT_BRACKET, Keyboard.KEY_RBRACKET);
        pair(GLFW.GLFW_KEY_GRAVE_ACCENT, Keyboard.KEY_GRAVE);
        pair(GLFW.GLFW_KEY_ESCAPE, Keyboard.KEY_ESCAPE);
        pair(GLFW.GLFW_KEY_ENTER, Keyboard.KEY_RETURN);
        pair(GLFW.GLFW_KEY_TAB, Keyboard.KEY_TAB);
        pair(GLFW.GLFW_KEY_BACKSPACE, Keyboard.KEY_BACK);
        pair(GLFW.GLFW_KEY_INSERT, Keyboard.KEY_INSERT);
        pair(GLFW.GLFW_KEY_DELETE, Keyboard.KEY_DELETE);
        pair(GLFW.GLFW_KEY_RIGHT, Keyboard.KEY_RIGHT);
        pair(GLFW.GLFW_KEY_LEFT, Keyboard.KEY_LEFT);
        pair(GLFW.GLFW_KEY_DOWN, Keyboard.KEY_DOWN);
        pair(GLFW.GLFW_KEY_UP, Keyboard.KEY_UP);
        pair(GLFW.GLFW_KEY_PAGE_UP, Keyboard.KEY_PRIOR);
        pair(GLFW.GLFW_KEY_PAGE_DOWN, Keyboard.KEY_NEXT);
        pair(GLFW.GLFW_KEY_HOME, Keyboard.KEY_HOME);
        pair(GLFW.GLFW_KEY_END, Keyboard.KEY_END);
        pair(GLFW.GLFW_KEY_CAPS_LOCK, Keyboard.KEY_CAPITAL);
        pair(GLFW.GLFW_KEY_SCROLL_LOCK, Keyboard.KEY_SCROLL);
        pair(GLFW.GLFW_KEY_NUM_LOCK, Keyboard.KEY_NUMLOCK);
        pair(GLFW.GLFW_KEY_PRINT_SCREEN, Keyboard.KEY_SYSRQ);
        pair(GLFW.GLFW_KEY_PAUSE, Keyboard.KEY_PAUSE);
        pair(GLFW.GLFW_KEY_F1, Keyboard.KEY_F1);
        pair(GLFW.GLFW_KEY_F2, Keyboard.KEY_F2);
        pair(GLFW.GLFW_KEY_F3, Keyboard.KEY_F3);
        pair(GLFW.GLFW_KEY_F4, Keyboard.KEY_F4);
        pair(GLFW.GLFW_KEY_F5, Keyboard.KEY_F5);
        pair(GLFW.GLFW_KEY_F6, Keyboard.KEY_F6);
        pair(GLFW.GLFW_KEY_F7, Keyboard.KEY_F7);
        pair(GLFW.GLFW_KEY_F8, Keyboard.KEY_F8);
        pair(GLFW.GLFW_KEY_F9, Keyboard.KEY_F9);
        pair(GLFW.GLFW_KEY_F10, Keyboard.KEY_F10);
        pair(GLFW.GLFW_KEY_F11, Keyboard.KEY_F11);
        pair(GLFW.GLFW_KEY_F12, Keyboard.KEY_F12);
        pair(GLFW.GLFW_KEY_F13, Keyboard.KEY_F13);
        pair(GLFW.GLFW_KEY_F14, Keyboard.KEY_F14);
        pair(GLFW.GLFW_KEY_F15, Keyboard.KEY_F15);
        pair(GLFW.GLFW_KEY_F16, Keyboard.KEY_F16);
        pair(GLFW.GLFW_KEY_F17, Keyboard.KEY_F17);
        pair(GLFW.GLFW_KEY_F18, Keyboard.KEY_F18);
        pair(GLFW.GLFW_KEY_F19, Keyboard.KEY_F19);
        pair(GLFW.GLFW_KEY_KP_0, Keyboard.KEY_NUMPAD0);
        pair(GLFW.GLFW_KEY_KP_1, Keyboard.KEY_NUMPAD1);
        pair(GLFW.GLFW_KEY_KP_2, Keyboard.KEY_NUMPAD2);
        pair(GLFW.GLFW_KEY_KP_3, Keyboard.KEY_NUMPAD3);
        pair(GLFW.GLFW_KEY_KP_4, Keyboard.KEY_NUMPAD4);
        pair(GLFW.GLFW_KEY_KP_5, Keyboard.KEY_NUMPAD5);
        pair(GLFW.GLFW_KEY_KP_6, Keyboard.KEY_NUMPAD6);
        pair(GLFW.GLFW_KEY_KP_7, Keyboard.KEY_NUMPAD7);
        pair(GLFW.GLFW_KEY_KP_8, Keyboard.KEY_NUMPAD8);
        pair(GLFW.GLFW_KEY_KP_9, Keyboard.KEY_NUMPAD9);
        pair(GLFW.GLFW_KEY_KP_DECIMAL, Keyboard.KEY_DECIMAL);
        pair(GLFW.GLFW_KEY_KP_DIVIDE, Keyboard.KEY_DIVIDE);
        pair(GLFW.GLFW_KEY_KP_MULTIPLY, Keyboard.KEY_MULTIPLY);
        pair(GLFW.GLFW_KEY_KP_SUBTRACT, Keyboard.KEY_SUBTRACT);
        pair(GLFW.GLFW_KEY_KP_ADD, Keyboard.KEY_ADD);
        pair(GLFW.GLFW_KEY_KP_ENTER, Keyboard.KEY_NUMPADENTER);
        pair(GLFW.GLFW_KEY_KP_EQUAL, Keyboard.KEY_NUMPADEQUALS);
        pair(GLFW.GLFW_KEY_LEFT_SHIFT, Keyboard.KEY_LSHIFT);
        pair(GLFW.GLFW_KEY_LEFT_CONTROL, Keyboard.KEY_LCONTROL);
        pair(GLFW.GLFW_KEY_LEFT_ALT, Keyboard.KEY_LMENU);
        pair(GLFW.GLFW_KEY_LEFT_SUPER, Keyboard.KEY_LMETA);
        pair(GLFW.GLFW_KEY_RIGHT_SHIFT, Keyboard.KEY_RSHIFT);
        pair(GLFW.GLFW_KEY_RIGHT_CONTROL, Keyboard.KEY_RCONTROL);
        pair(GLFW.GLFW_KEY_RIGHT_ALT, Keyboard.KEY_RMENU);
        pair(GLFW.GLFW_KEY_RIGHT_SUPER, Keyboard.KEY_RMETA);
        pair(GLFW.GLFW_KEY_MENU, Keyboard.KEY_APPS);
    }

    public static final Key UNKNOWN = Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_UNKNOWN);

    private InputConstants() {}

    private static void pair(int glfw, int legacy) {
        TO_LEGACY[glfw] = legacy;
        FROM_LEGACY[legacy] = glfw;
    }

    /** Código do LWJGL 2, ou {@code Keyboard.KEY_NONE} se a tecla não existir nele. */
    public static int toLegacy(int glfw) {
        if (glfw >= UNMAPPED) return glfw - UNMAPPED;
        return glfw < 0 || glfw >= TO_LEGACY.length ? Keyboard.KEY_NONE : TO_LEGACY[glfw];
    }

    public static int fromLegacy(int legacy) {
        if (legacy <= Keyboard.KEY_NONE) return GLFW.GLFW_KEY_UNKNOWN;
        int glfw = legacy < FROM_LEGACY.length ? FROM_LEGACY[legacy] : GLFW.GLFW_KEY_UNKNOWN;
        return glfw != GLFW.GLFW_KEY_UNKNOWN ? glfw : legacy + UNMAPPED;
    }

    /** A tecla ou o botão guardado em uma ação do 1.7.10. */
    public static Key ofLegacyBinding(int code) {
        return code < 0 ? Type.MOUSE.getOrCreate(code + 100) : Type.KEYSYM.getOrCreate(fromLegacy(code));
    }

    public static Key getKey(int key, int scanCode) {
        return Type.KEYSYM.getOrCreate(key);
    }

    public static boolean isKeyDown(long window, int key) {
        int legacy = toLegacy(key);
        return legacy != Keyboard.KEY_NONE && Keyboard.isKeyDown(legacy);
    }

    public enum Type {

        KEYSYM,
        SCANCODE,
        MOUSE;

        private final Map<Integer, Key> keys = new ConcurrentHashMap<>();

        public Key getOrCreate(int value) {
            return keys.computeIfAbsent(value, v -> new Key(this, v));
        }
    }

    public record Key(Type type, int value) {

        public Type getType() {
            return type;
        }

        public int getValue() {
            return value;
        }

        /** Código que o {@code KeyBinding} do 1.7.10 guarda. */
        public int toLegacyBinding() {
            return type == Type.MOUSE ? value - 100 : toLegacy(value);
        }

        public String getName() {
            return "key." + (type == Type.MOUSE ? "mouse." : "keyboard.") + value;
        }

        public Component getDisplayName() {
            return Component.literal(GameSettings.getKeyDisplayString(toLegacyBinding()));
        }
    }
}
