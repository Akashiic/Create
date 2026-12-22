package com.akashic.modern.client.renderer;

import org.joml.Matrix4f;

/**
 * Um "shader" do jogo moderno. No 1.7.10 o formato dos vértices já diz como desenhar, então estes só existem para o
 * código do port ter o que passar adiante.
 */
public final class ShaderInstance {

    private final String name;

    public final Uniform MODEL_VIEW_MATRIX = new Uniform();
    public final Uniform PROJECTION_MATRIX = new Uniform();
    public final Uniform COLOR_MODULATOR = new Uniform();

    ShaderInstance(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setSampler(String name, Object texture) {}

    public Uniform getUniform(String name) {
        return null;
    }

    public Uniform safeGetUniform(String name) {
        return COLOR_MODULATOR;
    }

    public void apply() {}

    public void clear() {}

    public static final class Uniform {

        private Uniform() {}

        public void set(Matrix4f value) {}

        public void set(float... values) {}

        public void set(int value) {}
    }
}
