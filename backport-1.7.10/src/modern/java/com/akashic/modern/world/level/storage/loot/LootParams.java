package com.akashic.modern.world.level.storage.loot;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;

import com.akashic.modern.world.level.storage.loot.parameters.LootContextParam;

/** Dados que uma tabela de saque pode consultar. */
public final class LootParams {

    private final WorldServer level;
    private final Map<LootContextParam<?>, Object> values;
    private final Map<ResourceLocation, DynamicDrop> dynamicDrops;
    private final float luck;

    private LootParams(WorldServer level, Map<LootContextParam<?>, Object> values,
        Map<ResourceLocation, DynamicDrop> dynamicDrops, float luck) {
        this.level = level;
        this.values = values;
        this.dynamicDrops = dynamicDrops;
        this.luck = luck;
    }

    /** Coisas que o bloco solta e a tabela só sabe pelo nome. */
    @FunctionalInterface
    public interface DynamicDrop {

        void add(Consumer<ItemStack> output);
    }

    public void addDynamicDrops(ResourceLocation name, Consumer<ItemStack> output) {
        DynamicDrop drop = dynamicDrops.get(name);
        if (drop != null) drop.add(output);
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
        private final Map<ResourceLocation, DynamicDrop> dynamicDrops = new HashMap<>();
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

        public Builder withDynamicDrop(ResourceLocation name, DynamicDrop drop) {
            if (dynamicDrops.put(name, drop) != null) throw new IllegalStateException("Repetido: " + name);
            return this;
        }

        public Builder withLuck(float luck) {
            this.luck = luck;
            return this;
        }

        public LootParams create() {
            return new LootParams(level, new IdentityHashMap<>(values), Map.copyOf(dynamicDrops), luck);
        }
    }
}
