package com.akashic.modern.world.level.storage.loot;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.world.WorldServer;

import com.akashic.modern.world.level.storage.loot.parameters.LootContextParam;

/** Dados que uma tabela de saque pode consultar. */
public final class LootParams {

    private final WorldServer level;
    private final Map<LootContextParam<?>, Object> values;
    private final float luck;

    private LootParams(WorldServer level, Map<LootContextParam<?>, Object> values, float luck) {
        this.level = level;
        this.values = values;
        this.luck = luck;
    }

    public WorldServer getLevel() {
        return level;
    }

    public float getLuck() {
        return luck;
    }

    @SuppressWarnings("unchecked")
    public <T> T getOptionalParameter(LootContextParam<T> param) {
        return (T) values.get(param);
    }

    public static class Builder {

        private final WorldServer level;
        private final Map<LootContextParam<?>, Object> values = new IdentityHashMap<>();
        private float luck;

        public Builder(WorldServer level) {
            this.level = level;
        }

        public WorldServer getLevel() {
            return level;
        }

        public <T> Builder withParameter(LootContextParam<T> param, T value) {
            values.put(param, value);
            return this;
        }

        public <T> Builder withOptionalParameter(LootContextParam<T> param, T value) {
            if (value == null) values.remove(param);
            else values.put(param, value);
            return this;
        }

        public <T> T getParameter(LootContextParam<T> param) {
            T value = getOptionalParameter(param);
            if (value == null) throw new IllegalArgumentException("Falta " + param.name());
            return value;
        }

        @SuppressWarnings("unchecked")
        public <T> T getOptionalParameter(LootContextParam<T> param) {
            return (T) values.get(param);
        }

        public Builder withLuck(float luck) {
            this.luck = luck;
            return this;
        }

        public LootParams create() {
            return new LootParams(level, new IdentityHashMap<>(values), luck);
        }
    }
}
