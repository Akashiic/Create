package com.akashic.modern.client.gui.components.events;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Repassa mouse e teclado para os filhos. O teclado e o arraste vão para o filho em foco. */
public interface ContainerEventHandler extends GuiEventListener {

    List<? extends GuiEventListener> children();

    GuiEventListener getFocused();

    void setFocused(GuiEventListener child);

    boolean isDragging();

    void setDragging(boolean dragging);

    default Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
        for (GuiEventListener child : children()) if (child.isMouseOver(mouseX, mouseY)) return Optional.of(child);
        return Optional.empty();
    }

    @Override
    default boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Uma cópia, porque o clique pode trocar os filhos.
        for (GuiEventListener child : List.copyOf(children())) {
            if (!child.mouseClicked(mouseX, mouseY, button)) continue;
            setFocused(child);
            if (button == 0) setDragging(true);
            return true;
        }
        return false;
    }

    @Override
    default boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button != 0 || !isDragging()) return false;
        setDragging(false);
        return getFocused() != null && getFocused().mouseReleased(mouseX, mouseY, button);
    }

    @Override
    default boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return getFocused() != null && isDragging()
            && button == 0
            && getFocused().mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    default boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return getChildAt(mouseX, mouseY).filter(child -> child.mouseScrolled(mouseX, mouseY, scrollX, scrollY))
            .isPresent();
    }

    @Override
    default boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return getFocused() != null && getFocused().keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    default boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return getFocused() != null && getFocused().keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    default boolean charTyped(char codePoint, int modifiers) {
        return getFocused() != null && getFocused().charTyped(codePoint, modifiers);
    }

    @Override
    default void setFocused(boolean focused) {}

    @Override
    default boolean isFocused() {
        return getFocused() != null;
    }

    /** Passa o foco para o próximo filho que o aceite, ou o anterior. Dá a volta no fim. */
    default boolean moveFocus(boolean forward) {
        List<GuiEventListener> order = new ArrayList<>();
        for (GuiEventListener child : children()) if (child.canTakeFocus() || child == getFocused()) order.add(child);
        order.sort(Comparator.comparingInt(GuiEventListener::getTabOrderGroup));
        int n = order.size();
        int at = order.indexOf(getFocused());
        for (int i = 1; i <= n; i++) {
            int next = Math.floorMod(at < 0 ? forward ? i - 1 : -i : at + (forward ? i : -i), n);
            GuiEventListener child = order.get(next);
            if (child == getFocused() || !child.canTakeFocus()) continue;
            setFocused(child);
            return true;
        }
        return false;
    }
}
