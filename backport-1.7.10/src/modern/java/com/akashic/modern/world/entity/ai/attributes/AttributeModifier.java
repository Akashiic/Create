package com.akashic.modern.world.entity.ai.attributes;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.network.FriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.util.StringRepresentable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

/** Mudança no valor de um atributo. O 1.7.10 as reconhece por UUID, que aqui sai sempre do nome. */
public record AttributeModifier(ResourceLocation id, double amount, Operation operation) {

    public static final MapCodec<AttributeModifier> MAP_CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            ResourceLocation.CODEC.fieldOf("id")
                .forGetter(AttributeModifier::id),
            Codec.DOUBLE.fieldOf("amount")
                .forGetter(AttributeModifier::amount),
            Operation.CODEC.fieldOf("operation")
                .forGetter(AttributeModifier::operation))
            .apply(i, AttributeModifier::new));
    public static final Codec<AttributeModifier> CODEC = MAP_CODEC.codec();
    public static final StreamCodec<ByteBuf, AttributeModifier> STREAM_CODEC = StreamCodec.of((buffer, m) -> {
        FriendlyByteBuf.writeUtf(buffer, m.id.toString(), Short.MAX_VALUE);
        buffer.writeDouble(m.amount);
        buffer.writeByte(m.operation.id());
    }, buffer -> new AttributeModifier(
        new ResourceLocation(FriendlyByteBuf.readUtf(buffer, Short.MAX_VALUE)),
        buffer.readDouble(),
        Operation.byId(buffer.readByte())));

    public boolean is(ResourceLocation name) {
        return id.equals(name);
    }

    public net.minecraft.entity.ai.attributes.AttributeModifier toLegacy() {
        return new net.minecraft.entity.ai.attributes.AttributeModifier(
            legacyId(id),
            id.toString(),
            amount,
            operation.id());
    }

    public static UUID legacyId(ResourceLocation id) {
        return UUID.nameUUIDFromBytes(
            id.toString()
                .getBytes(StandardCharsets.UTF_8));
    }

    /** Lê uma mudança feita pelo jogo ou por outro mod, cujo nome pode não servir de {@link ResourceLocation}. */
    public static AttributeModifier of(net.minecraft.entity.ai.attributes.AttributeModifier legacy) {
        ResourceLocation id = new ResourceLocation(legacy.getName());
        if (!legacyId(id).equals(legacy.getID())) id = new ResourceLocation(
            "minecraft",
            legacy.getID()
                .toString());
        return new AttributeModifier(id, legacy.getAmount(), Operation.byId(legacy.getOperation()));
    }

    /** Como a mudança entra na conta. Os números são os mesmos do 1.7.10. */
    public enum Operation implements StringRepresentable {

        ADD_VALUE("add_value"),
        ADD_MULTIPLIED_BASE("add_multiplied_base"),
        ADD_MULTIPLIED_TOTAL("add_multiplied_total");

        public static final Codec<Operation> CODEC = StringRepresentable.fromEnum(Operation::values);

        private final String name;

        Operation(String name) {
            this.name = name;
        }

        public int id() {
            return ordinal();
        }

        public static Operation byId(int id) {
            return values()[id];
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
