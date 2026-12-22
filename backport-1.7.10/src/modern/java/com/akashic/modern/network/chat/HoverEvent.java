package com.akashic.modern.network.chat;

import java.util.Objects;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;

/** O que aparece ao passar o mouse sobre um texto do chat. */
public final class HoverEvent {

    private final Action<?> action;
    private final Object value;

    public <T> HoverEvent(Action<T> action, T value) {
        this.action = action;
        this.value = value;
    }

    public Action<?> getAction() {
        return action;
    }

    /** @return o conteúdo, ou {@code null} se este evento for de outro tipo */
    @SuppressWarnings("unchecked")
    public <T> T getValue(Action<T> wanted) {
        return action == wanted ? (T) value : null;
    }

    net.minecraft.event.HoverEvent toLegacy() {
        if (value instanceof ItemStackInfo info) {
            NBTTagCompound tag = new NBTTagCompound();
            info.stack.writeToNBT(tag);
            return new net.minecraft.event.HoverEvent(
                net.minecraft.event.HoverEvent.Action.SHOW_ITEM,
                new ChatComponentText(tag.toString()));
        }
        return new net.minecraft.event.HoverEvent(
            net.minecraft.event.HoverEvent.Action.SHOW_TEXT,
            ((Component) value).toChat());
    }

    /** Só os de texto voltam; os de item e de conquista ficam com o chat do 1.7.10, que sabe mostrá-los. */
    static HoverEvent of(net.minecraft.event.HoverEvent event) {
        if (event == null || event.getAction() != net.minecraft.event.HoverEvent.Action.SHOW_TEXT) return null;
        return new HoverEvent(Action.SHOW_TEXT, Component.of(event.getValue()));
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof HoverEvent e && e.action == action && e.value.equals(value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(action, value);
    }

    public static final class Action<T> {

        public static final Action<Component> SHOW_TEXT = new Action<>("show_text");
        public static final Action<ItemStackInfo> SHOW_ITEM = new Action<>("show_item");

        private final String name;

        private Action(String name) {
            this.name = name;
        }

        public String getSerializedName() {
            return name;
        }

        @Override
        public String toString() {
            return "<action " + name + ">";
        }
    }

    public static final class ItemStackInfo {

        private final ItemStack stack;

        public ItemStackInfo(ItemStack stack) {
            this.stack = stack.copy();
        }

        public ItemStack getItemStack() {
            return stack;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ItemStackInfo i && ItemStack.areItemStacksEqual(i.stack, stack);
        }

        @Override
        public int hashCode() {
            return stack.isEmpty() ? 0 : stack.getItem()
                .hashCode() * 31 + stack.getItemDamage();
        }
    }
}
