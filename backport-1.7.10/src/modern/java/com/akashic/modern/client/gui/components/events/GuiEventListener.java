package com.akashic.modern.client.gui.components.events;

/** Recebe mouse e teclado. Cada método devolve se consumiu o que recebeu. */
public interface GuiEventListener {

    default void mouseMoved(double mouseX, double mouseY) {}

    default boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    default boolean mouseReleased(double mouseX, double mouseY, int button) {
        return false;
    }

    default boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return false;
    }

    default boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return false;
    }

    default boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    default boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    default boolean charTyped(char codePoint, int modifiers) {
        return false;
    }

    default boolean isMouseOver(double mouseX, double mouseY) {
        return false;
    }

    void setFocused(boolean focused);

    boolean isFocused();

    /** Se Tab pode parar aqui. */
    default boolean canTakeFocus() {
        return false;
    }

    /** Ordem de Tab; empate fica na ordem em que foram postos. */
    default int getTabOrderGroup() {
        return 0;
    }
}
