package com.akashic.modern.world.level.storage.loot.functions;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;
import com.akashic.modern.world.level.storage.loot.predicates.LootItemCondition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Passa para o item dados que estavam na entidade do bloco. */
public record CopyComponentsFunction(List<LootItemCondition> conditions, Source source,
    Optional<List<DataComponentType<?>>> include, Optional<List<DataComponentType<?>>> exclude)
    implements LootItemFunction {

    public enum Source {

        BLOCK_ENTITY;

        static final Codec<Source> CODEC = Codec.STRING.comapFlatMap(
            name -> name.equals("block_entity") ? DataResult.success(BLOCK_ENTITY)
                : DataResult.error(() -> "O port não copia dados de " + name),
            s -> "block_entity");
    }

    private static final Codec<DataComponentType<?>> TYPE = BuiltInRegistries.DATA_COMPONENT_TYPE.byNameCodec();

    static final MapCodec<CopyComponentsFunction> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            LootItemCondition.CODEC.listOf()
                .optionalFieldOf("conditions", List.of())
                .forGetter(CopyComponentsFunction::conditions),
            Source.CODEC.fieldOf("source")
                .forGetter(CopyComponentsFunction::source),
            TYPE.listOf()
                .optionalFieldOf("include")
                .forGetter(CopyComponentsFunction::include),
            TYPE.listOf()
                .optionalFieldOf("exclude")
                .forGetter(CopyComponentsFunction::exclude))
            .apply(i, CopyComponentsFunction::new));

    public static Builder copyComponents(Source source) {
        return new Builder(source);
    }

    private boolean copies(DataComponentType<?> type) {
        return include.map(list -> list.contains(type))
            .orElse(true)
            && !exclude.map(list -> list.contains(type))
                .orElse(false);
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        TileEntity be = context.getParamOrNull(LootContextParams.BLOCK_ENTITY);
        if (be != null) stack.applyComponents(
            be.collectComponents()
                .filter(this::copies));
        return stack;
    }

    public static final class Builder implements LootItemFunction.Builder {

        private final Source source;
        private final List<DataComponentType<?>> include = new ArrayList<>();
        private final List<DataComponentType<?>> exclude = new ArrayList<>();

        private Builder(Source source) {
            this.source = source;
        }

        public Builder include(DataComponentType<?> type) {
            include.add(type);
            return this;
        }

        public Builder exclude(DataComponentType<?> type) {
            exclude.add(type);
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new CopyComponentsFunction(
                List.of(),
                source,
                include.isEmpty() ? Optional.empty() : Optional.of(List.copyOf(include)),
                exclude.isEmpty() ? Optional.empty() : Optional.of(List.copyOf(exclude)));
        }
    }
}
