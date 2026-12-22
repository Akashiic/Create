package com.akashic.modern.ext;

import java.util.function.IntUnaryOperator;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.world.effect.MobEffectInstances;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Métodos do jogo moderno acrescentados a {@link PotionEffect}. */
public interface MobEffectInstanceExt {

    int INFINITE_DURATION = -1;

    /** Só procura o registro no primeiro uso: esta interface inicializa junto com a classe do jogo. */
    Codec<PotionEffect> CODEC = Codec.lazyInitialized(MobEffectInstanceExt::codec);
    StreamCodec<RegistryFriendlyByteBuf, PotionEffect> STREAM_CODEC = StreamCodec.of((buffer, e) -> {
        ByteBufCodecs.holderRegistry(Registries.MOB_EFFECT)
            .encode(buffer, e.getEffect());
        buffer.writeVarInt(e.getAmplifier());
        buffer.writeVarInt(e.getDuration());
        buffer.writeByte((e.isAmbient() ? 1 : 0) | (e.isVisible() ? 2 : 0) | (e.showIcon() ? 4 : 0));
    }, buffer -> {
        Holder<Potion> effect = ByteBufCodecs.holderRegistry(Registries.MOB_EFFECT)
            .decode(buffer);
        int amplifier = buffer.readVarInt();
        int duration = buffer.readVarInt();
        int flags = buffer.readByte();
        return MobEffectInstances
            .of(effect, duration, amplifier, (flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0);
    });

    private static Codec<PotionEffect> codec() {
        return RecordCodecBuilder.create(
            i -> i.group(
                BuiltInRegistries.MOB_EFFECT.holderByNameCodec()
                    .fieldOf("id")
                    .forGetter(PotionEffect::getEffect),
                Codec.INT.optionalFieldOf("amplifier", 0)
                    .forGetter(PotionEffect::getAmplifier),
                Codec.INT.optionalFieldOf("duration", 0)
                    .forGetter(PotionEffect::getDuration),
                Codec.BOOL.optionalFieldOf("ambient", false)
                    .forGetter(PotionEffect::isAmbient),
                Codec.BOOL.optionalFieldOf("show_particles", true)
                    .forGetter(PotionEffect::isVisible),
                Codec.BOOL.optionalFieldOf("show_icon")
                    .forGetter(e -> java.util.Optional.of(e.showIcon())))
                .apply(
                    i,
                    (effect, amplifier, duration, ambient, visible, icon) -> MobEffectInstances
                        .of(effect, duration, amplifier & 255, ambient, visible, icon.orElse(visible))));
    }

    private PotionEffect self() {
        return (PotionEffect) this;
    }

    default Holder<Potion> getEffect() {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(Potion.potionTypes[self().getPotionID()]);
    }

    default boolean is(Holder<Potion> effect) {
        return self().getPotionID() == effect.value().id;
    }

    default boolean isAmbient() {
        return self().getIsAmbient();
    }

    /** Se solta partículas em volta de quem o tem. Guardado no mixin. */
    default boolean isVisible() {
        throw new AssertionError();
    }

    /** Se aparece no canto da tela durante o jogo, o que o 1.7.10 nunca mostra. Guardado no mixin. */
    default boolean showIcon() {
        throw new AssertionError();
    }

    default void setVisibility(boolean visible, boolean showIcon) {
        throw new AssertionError();
    }

    default boolean isInfiniteDuration() {
        return self().getDuration() == INFINITE_DURATION;
    }

    default boolean endsWithin(int ticks) {
        return !isInfiniteDuration() && self().getDuration() <= ticks;
    }

    default int mapDuration(IntUnaryOperator change) {
        int duration = self().getDuration();
        return isInfiniteDuration() || duration == 0 ? duration : change.applyAsInt(duration);
    }

    default String getDescriptionId() {
        return self().getEffectName();
    }
}
