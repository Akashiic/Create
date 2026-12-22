package com.akashic.modern.world.level.storage.loot;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;

/**
 * Tipos de uma peça de tabela, pelo nome que ela tem no arquivo.
 *
 * @param <T> peça: item, condição, função ou número
 */
public final class LootTypes<T> {

    private final String field;
    private final Map<String, MapCodec<? extends T>> byName = new HashMap<>();
    private final Map<Class<?>, String> byClass = new HashMap<>();

    /** @param field campo do arquivo que diz o tipo */
    public LootTypes(String field) {
        this.field = field;
    }

    public <V extends T> LootTypes<T> add(String name, Class<V> type, MapCodec<V> codec) {
        byName.put("minecraft:" + name, codec);
        byClass.put(type, "minecraft:" + name);
        return this;
    }

    public Codec<T> codec() {
        return Codec.STRING.xmap(name -> name.indexOf(':') < 0 ? "minecraft:" + name : name, Function.identity())
            .validate(
                name -> byName.containsKey(name) ? DataResult.success(name)
                    : DataResult.error(() -> "O port não conhece " + field + " " + name))
            .dispatch(field, value -> byClass.get(value.getClass()), byName::get);
    }
}
