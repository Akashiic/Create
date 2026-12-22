package com.akashic.modern.ext;

import net.minecraft.entity.ai.attributes.IAttribute;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

/** Métodos do jogo moderno acrescentados a {@link IAttribute}. */
public interface AttributeExt {

    /** Só procura o registro no primeiro uso: esta interface inicializa junto com o primeiro atributo do jogo. */
    Codec<Holder<IAttribute>> CODEC = Codec.lazyInitialized(() -> BuiltInRegistries.ATTRIBUTE.holderByNameCodec());
    StreamCodec<RegistryFriendlyByteBuf, Holder<IAttribute>> STREAM_CODEC = ByteBufCodecs
        .holderRegistry(Registries.ATTRIBUTE);

    private IAttribute self() {
        return (IAttribute) this;
    }

    default String getDescriptionId() {
        return "attribute.name." + self().getAttributeUnlocalizedName();
    }

    default double sanitizeValue(double value) {
        return self().clampValue(value);
    }

    default boolean isClientSyncable() {
        return self().getShouldWatch();
    }
}
