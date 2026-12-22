package com.akashic.modern.neoforge.common;

/** O pouco da configuração do NeoForge que o Create toca. */
public final class NeoForgeConfig {

    public static final Client CLIENT = new Client();

    private NeoForgeConfig() {}

    public static final class Client {

        /** O 1.7.10 não tem outro desenho de luz para ligar, então isto só guarda o valor. */
        public final Flag experimentalForgeLightPipelineEnabled = new Flag();

        private Client() {}
    }

    public static final class Flag {

        private volatile boolean value;

        private Flag() {}

        public boolean get() {
            return value;
        }

        public void set(boolean value) {
            this.value = value;
        }
    }
}
