package com.akashic.modern.network.chat;

/** O que acontece ao clicar em um texto do chat. */
public record ClickEvent(ClickEvent.Action action, String value) {

    public ClickEvent.Action getAction() {
        return action;
    }

    public String getValue() {
        return value;
    }

    net.minecraft.event.ClickEvent toLegacy() {
        return new net.minecraft.event.ClickEvent(action.legacy, value);
    }

    static ClickEvent of(net.minecraft.event.ClickEvent event) {
        if (event == null) return null;
        for (Action a : Action.values())
            if (a.legacy == event.getAction()) return new ClickEvent(a, event.getValue());
        return null;
    }

    public enum Action {

        OPEN_URL("open_url", net.minecraft.event.ClickEvent.Action.OPEN_URL),
        OPEN_FILE("open_file", net.minecraft.event.ClickEvent.Action.OPEN_FILE),
        RUN_COMMAND("run_command", net.minecraft.event.ClickEvent.Action.RUN_COMMAND),
        SUGGEST_COMMAND("suggest_command", net.minecraft.event.ClickEvent.Action.SUGGEST_COMMAND),
        /** O 1.7.10 não copia para a área de transferência; o texto vai para a linha do chat, de onde se copia. */
        COPY_TO_CLIPBOARD("copy_to_clipboard", net.minecraft.event.ClickEvent.Action.SUGGEST_COMMAND);

        private final String name;
        private final net.minecraft.event.ClickEvent.Action legacy;

        Action(String name, net.minecraft.event.ClickEvent.Action legacy) {
            this.name = name;
            this.legacy = legacy;
        }

        public String getSerializedName() {
            return name;
        }

        static Action byName(String name) {
            for (Action a : values()) if (a.name.equals(name)) return a;
            return null;
        }
    }
}
