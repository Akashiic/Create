package com.akashic.modern.world.item.component;

import java.util.List;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.resources.ResourceKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

/** Efeitos de um ensopado suspeito. */
public record SuspiciousStewEffects(List<Entry> effects) {

    private static final ResourceKey<Registry<Potion>> MOB_EFFECT = ResourceKey
        .createRegistryKey(new ResourceLocation("mob_effect"));
    public static final int DEFAULT_DURATION = 160;
    public static final SuspiciousStewEffects EMPTY = new SuspiciousStewEffects(List.of());

    public static final Codec<SuspiciousStewEffects> CODEC = Entry.CODEC.listOf()
        .xmap(SuspiciousStewEffects::new, SuspiciousStewEffects::effects);
    public static final StreamCodec<ByteBuf, SuspiciousStewEffects> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public record Entry(Holder<Potion> effect, int duration) {

        private static final Codec<Holder<Potion>> EFFECT = Codec
            .lazyInitialized(() -> BuiltInRegistries.get(MOB_EFFECT)
                .holderByNameCodec());
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(
            i -> i.group(
                EFFECT
                    .fieldOf("id")
                    .forGetter(Entry::effect),
                Codec.INT.optionalFieldOf("duration", DEFAULT_DURATION)
                    .forGetter(Entry::duration))
                .apply(i, Entry::new));

        public PotionEffect createEffectInstance() {
            return new PotionEffect(effect.value().id, duration, 0);
        }
    }
}
