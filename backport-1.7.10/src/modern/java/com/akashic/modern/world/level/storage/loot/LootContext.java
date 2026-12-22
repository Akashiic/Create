package com.akashic.modern.world.level.storage.loot;

import java.util.Random;
import java.util.function.Consumer;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;

import com.akashic.modern.world.level.storage.loot.parameters.LootContextParam;

/** Um sorteio em andamento. */
public final class LootContext {

    private final LootParams params;
    private final Random random;

    public LootContext(LootParams params, Random random) {
        this.params = params;
        this.random = random;
    }

    public WorldServer getLevel() {
        return params.getLevel();
    }

    public Random getRandom() {
        return random;
    }

    public float getLuck() {
        return params.getLuck();
    }

    public boolean hasParam(LootContextParam<?> param) {
        return params.getOptionalParameter(param) != null;
    }

    public <T> T getParamOrNull(LootContextParam<T> param) {
        return params.getOptionalParameter(param);
    }

    /** O que o próprio bloco disse que solta, quando a tabela pede por {@code name}. */
    public void addDynamicDrops(ResourceLocation name,
        Consumer<ItemStack> output) {
        params.addDynamicDrops(name, output);
    }
}
