package com.akashic.modern.client.gui.components;

import net.minecraft.client.Minecraft;

import com.akashic.modern.network.chat.Component;

/** Lista em que cada linha inteira é uma opção. */
public abstract class ObjectSelectionList<E extends ObjectSelectionList.Entry<E>> extends AbstractSelectionList<E> {

    public ObjectSelectionList(Minecraft minecraft, int width, int height, int y, int itemHeight) {
        super(minecraft, width, height, y, itemHeight);
    }

    public abstract static class Entry<E extends Entry<E>> extends AbstractSelectionList.Entry<E> {

        public abstract Component getNarration();

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return true;
        }
    }
}
