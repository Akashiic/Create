package com.akashic.modern.world.item.component;

import java.util.List;
import java.util.stream.Stream;

import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.server.network.Filterable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

/** Páginas de um livro ainda não assinado. */
public record WritableBookContent(List<Filterable<String>> pages) {

    public static final WritableBookContent EMPTY = new WritableBookContent(List.of());

    public static final Codec<WritableBookContent> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            Filterable.codec(Codec.STRING)
                .listOf()
                .optionalFieldOf("pages", List.of())
                .forGetter(WritableBookContent::pages))
            .apply(i, WritableBookContent::new));
    public static final StreamCodec<ByteBuf, WritableBookContent> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public Stream<String> getPages(boolean filter) {
        return pages.stream()
            .map(p -> p.get(filter));
    }

    public WritableBookContent withReplacedPages(List<Filterable<String>> pages) {
        return new WritableBookContent(pages);
    }
}
