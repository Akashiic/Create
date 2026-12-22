package com.akashic.modern.world.food;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;

import com.akashic.modern.ext.ItemStackExt;
import com.akashic.modern.ext.MobEffectInstanceExt;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.ItemLike;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** O que um item faz quando é comido. {@code saturation} é o valor final, já multiplicado pela nutrição. */
public record FoodProperties(int nutrition, float saturation, boolean canAlwaysEat, float eatSeconds,
    Optional<ItemStack> usingConvertsTo, List<PossibleEffect> effects) {

    private static final float DEFAULT_EAT_SECONDS = 1.6F;

    public static final Codec<FoodProperties> DIRECT_CODEC = RecordCodecBuilder.create(
        i -> i.group(
            Codec.intRange(0, Integer.MAX_VALUE)
                .fieldOf("nutrition")
                .forGetter(FoodProperties::nutrition),
            Codec.FLOAT.fieldOf("saturation")
                .forGetter(FoodProperties::saturation),
            Codec.BOOL.optionalFieldOf("can_always_eat", false)
                .forGetter(FoodProperties::canAlwaysEat),
            Codec.FLOAT.optionalFieldOf("eat_seconds", DEFAULT_EAT_SECONDS)
                .forGetter(FoodProperties::eatSeconds),
            ItemStackExt.SINGLE_ITEM_CODEC.optionalFieldOf("using_converts_to")
                .forGetter(FoodProperties::usingConvertsTo),
            PossibleEffect.CODEC.listOf()
                .optionalFieldOf("effects", List.of())
                .forGetter(FoodProperties::effects))
            .apply(i, FoodProperties::new));

    public int eatDurationTicks() {
        return (int) (eatSeconds * 20);
    }

    /** Saturação no formato do 1.7.10, que ainda vai ser multiplicada por duas vezes a nutrição. */
    public float saturationModifier() {
        return nutrition == 0 ? 0 : saturation / (nutrition * 2);
    }

    /** Efeito que a comida pode dar. {@link #effect()} cria um novo a cada chamada. */
    public record PossibleEffect(Supplier<PotionEffect> effectSupplier, float probability) {

        public static final Codec<PossibleEffect> CODEC = RecordCodecBuilder.create(
            i -> i.group(
                MobEffectInstanceExt.CODEC.fieldOf("effect")
                    .forGetter(PossibleEffect::effect),
                Codec.floatRange(0, 1)
                    .optionalFieldOf("probability", 1F)
                    .forGetter(PossibleEffect::probability))
                .apply(i, (effect, probability) -> new PossibleEffect(() -> effect, probability)));

        public PotionEffect effect() {
            return new PotionEffect(effectSupplier.get());
        }
    }

    public static final class Builder {

        private int nutrition;
        private float saturationModifier;
        private boolean canAlwaysEat;
        private float eatSeconds = DEFAULT_EAT_SECONDS;
        private Supplier<ItemStack> convertsTo;
        private final List<PossibleEffect> effects = new ArrayList<>();

        public Builder nutrition(int v) {
            nutrition = v;
            return this;
        }

        public Builder saturationModifier(float v) {
            saturationModifier = v;
            return this;
        }

        public Builder alwaysEdible() {
            canAlwaysEat = true;
            return this;
        }

        public Builder fast() {
            eatSeconds = 0.8F;
            return this;
        }

        public Builder effect(Supplier<PotionEffect> effect, float probability) {
            effects.add(new PossibleEffect(effect, probability));
            return this;
        }

        public Builder effect(PotionEffect effect, float probability) {
            return effect(() -> effect, probability);
        }

        public Builder usingConvertsTo(ItemLike item) {
            convertsTo = () -> ItemStacks.of(item);
            return this;
        }

        public FoodProperties build() {
            return new FoodProperties(
                nutrition,
                nutrition * saturationModifier * 2,
                canAlwaysEat,
                eatSeconds,
                Optional.ofNullable(convertsTo)
                    .map(Supplier::get),
                List.copyOf(effects));
        }
    }
}
