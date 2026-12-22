package com.akashic.modern.world.item.component;

import java.util.List;
import java.util.function.IntFunction;

import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.util.ByIdMap;
import com.akashic.modern.util.StringRepresentable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;

/** Uma explosão de fogo de artifício. As cores são RGB. */
public record FireworkExplosion(Shape shape, IntList colors, IntList fadeColors, boolean hasTrail, boolean hasTwinkle) {

    public static final FireworkExplosion DEFAULT = new FireworkExplosion(
        Shape.SMALL_BALL,
        IntList.of(),
        IntList.of(),
        false,
        false);

    private static final Codec<IntList> COLORS = Codec.INT.listOf()
        .xmap(IntArrayList::new, List::copyOf);

    public static final Codec<FireworkExplosion> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            Shape.CODEC.fieldOf("shape")
                .forGetter(FireworkExplosion::shape),
            COLORS.optionalFieldOf("colors", IntList.of())
                .forGetter(FireworkExplosion::colors),
            COLORS.optionalFieldOf("fade_colors", IntList.of())
                .forGetter(FireworkExplosion::fadeColors),
            Codec.BOOL.optionalFieldOf("has_trail", false)
                .forGetter(FireworkExplosion::hasTrail),
            Codec.BOOL.optionalFieldOf("has_twinkle", false)
                .forGetter(FireworkExplosion::hasTwinkle))
            .apply(i, FireworkExplosion::new));
    public static final StreamCodec<ByteBuf, FireworkExplosion> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    /** Formatos, na ordem do número que o 1.7.10 grava. */
    public enum Shape implements StringRepresentable {

        SMALL_BALL("small_ball"),
        LARGE_BALL("large_ball"),
        STAR("star"),
        CREEPER("creeper"),
        BURST("burst");

        private static final IntFunction<Shape> BY_ID = ByIdMap
            .continuous(Shape::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final Codec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);

        private final String name;

        Shape(String name) {
            this.name = name;
        }

        public int getId() {
            return ordinal();
        }

        public static Shape byId(int id) {
            return BY_ID.apply(id);
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
