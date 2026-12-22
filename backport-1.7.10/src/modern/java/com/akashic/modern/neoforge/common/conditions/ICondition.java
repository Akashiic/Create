package com.akashic.modern.neoforge.common.conditions;

import java.util.List;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;

/** O que precisa ser verdade para um arquivo de dados valer, no campo {@value #FIELD} dele. */
public interface ICondition {

    String FIELD = "neoforge:conditions";

    Codec<ICondition> CODEC = Conditions.codec();
    Codec<List<ICondition>> LIST_CODEC = CODEC.listOf();

    boolean test(IContext context);

    MapCodec<? extends ICondition> codec();

    /**
     * Diz se o arquivo vale. Um que não tem condições vale sempre.
     *
     * @return erro se as condições não estão no formato certo
     */
    static DataResult<Boolean> matches(JsonElement file, IContext context) {
        if (!(file instanceof JsonObject o) || !o.has(FIELD)) return DataResult.success(true);
        return LIST_CODEC.parse(JsonOps.INSTANCE, o.get(FIELD))
            .map(
                list -> list.stream()
                    .allMatch(c -> c.test(context)));
    }

    static Registry<MapCodec<? extends ICondition>> registry() {
        return BuiltInRegistries.get(Conditions.REGISTRY);
    }

    /** O que as condições podem consultar. */
    interface IContext {

        /** As tags que estão valendo. */
        IContext EMPTY = new IContext() {};

        default boolean isEmpty(TagKey<?> tag) {
            return TagManager.isEmpty(tag);
        }
    }
}
