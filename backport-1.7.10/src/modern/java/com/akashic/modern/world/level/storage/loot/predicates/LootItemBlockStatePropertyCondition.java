package com.akashic.modern.world.level.storage.loot.predicates;

import java.util.Optional;

import net.minecraft.block.Block;

import com.akashic.modern.advancements.critereon.StatePropertiesPredicate;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** O bloco quebrado é este e estava neste estado. */
public record LootItemBlockStatePropertyCondition(Block block, Optional<StatePropertiesPredicate> properties)
    implements LootItemCondition {

    static final MapCodec<LootItemBlockStatePropertyCondition> CODEC = RecordCodecBuilder
        .<LootItemBlockStatePropertyCondition>mapCodec(
            i -> i.group(
                BuiltInRegistries.BLOCK.byNameCodec()
                    .fieldOf("block")
                    .forGetter(LootItemBlockStatePropertyCondition::block),
                StatePropertiesPredicate.CODEC.optionalFieldOf("properties")
                    .forGetter(LootItemBlockStatePropertyCondition::properties))
                .apply(i, LootItemBlockStatePropertyCondition::new))
        .validate(
            c -> c.properties.flatMap(p -> p.missing(c.block))
                .map(name -> DataResult.<LootItemBlockStatePropertyCondition>error(() -> "O bloco não tem " + name))
                .orElseGet(() -> DataResult.success(c)));

    public static Builder hasBlockStateProperties(Block block) {
        return new Builder(block);
    }

    @Override
    public boolean test(LootContext context) {
        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        return state != null && state.is(block)
            && (properties.isEmpty() || properties.get()
                .matches(state));
    }

    public static final class Builder implements LootItemCondition.Builder {

        private final Block block;
        private Optional<StatePropertiesPredicate> properties = Optional.empty();

        private Builder(Block block) {
            this.block = block;
        }

        public Builder setProperties(StatePropertiesPredicate.Builder properties) {
            this.properties = properties.build();
            return this;
        }

        @Override
        public LootItemCondition build() {
            return new LootItemBlockStatePropertyCondition(block, properties);
        }
    }
}
