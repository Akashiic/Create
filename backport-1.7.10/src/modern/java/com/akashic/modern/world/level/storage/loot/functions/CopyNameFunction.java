package com.akashic.modern.world.level.storage.loot.functions;

import java.util.List;

import net.minecraft.item.ItemStack;

import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.world.Nameable;
import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParam;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;
import com.akashic.modern.world.level.storage.loot.predicates.LootItemCondition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Passa para o item o nome que alguém deu ao bloco. */
public record CopyNameFunction(List<LootItemCondition> conditions, NameSource source) implements LootItemFunction {

    public enum NameSource {

        THIS("this", LootContextParams.THIS_ENTITY),
        BLOCK_ENTITY("block_entity", LootContextParams.BLOCK_ENTITY);

        static final Codec<NameSource> CODEC = Codec.STRING.comapFlatMap(name -> {
            for (NameSource s : values()) if (s.name.equals(name)) return DataResult.success(s);
            return DataResult.error(() -> "O port não copia o nome de " + name);
        }, s -> s.name);

        private final String name;
        private final LootContextParam<?> param;

        NameSource(String name, LootContextParam<?> param) {
            this.name = name;
            this.param = param;
        }
    }

    static final MapCodec<CopyNameFunction> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            LootItemCondition.CODEC.listOf()
                .optionalFieldOf("conditions", List.of())
                .forGetter(CopyNameFunction::conditions),
            NameSource.CODEC.fieldOf("source")
                .forGetter(CopyNameFunction::source))
            .apply(i, CopyNameFunction::new));

    public static Builder copyName(NameSource source) {
        return () -> new CopyNameFunction(List.of(), source);
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (context.getParamOrNull(source.param) instanceof Nameable named)
            stack.set(DataComponents.CUSTOM_NAME, named.getCustomName());
        return stack;
    }
}
