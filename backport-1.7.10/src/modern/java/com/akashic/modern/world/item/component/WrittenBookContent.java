package com.akashic.modern.world.item.component;

import java.util.List;

import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentSerialization;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.server.network.Filterable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

/** Conteúdo de um livro assinado. No 1.7.10 as páginas são texto puro, com os códigos § de cor. */
public record WrittenBookContent(Filterable<String> title, String author, int generation,
    List<Filterable<Component>> pages, boolean resolved) {

    public static final WrittenBookContent EMPTY = new WrittenBookContent(
        Filterable.passThrough(""),
        "",
        0,
        List.of(),
        true);

    public static final int TITLE_MAX_LENGTH = 32;

    /** As páginas aceitam tanto o texto quanto o texto escrito como JSON, que é o formato do jogo moderno. */
    private static final Codec<Component> PAGE = Codec.withAlternative(ComponentSerialization.FLAT_CODEC, ComponentSerialization.CODEC);

    public static final Codec<WrittenBookContent> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            Filterable.codec(Codec.string(0, TITLE_MAX_LENGTH))
                .fieldOf("title")
                .forGetter(WrittenBookContent::title),
            Codec.STRING.fieldOf("author")
                .forGetter(WrittenBookContent::author),
            Codec.intRange(0, 3)
                .optionalFieldOf("generation", 0)
                .forGetter(WrittenBookContent::generation),
            Filterable.codec(PAGE)
                .listOf()
                .optionalFieldOf("pages", List.of())
                .forGetter(WrittenBookContent::pages),
            Codec.BOOL.optionalFieldOf("resolved", false)
                .forGetter(WrittenBookContent::resolved))
            .apply(i, WrittenBookContent::new));
    public static final StreamCodec<ByteBuf, WrittenBookContent> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public List<Component> getPages(boolean filter) {
        return pages.stream()
            .map(p -> p.get(filter))
            .toList();
    }

    public WrittenBookContent withReplacedPages(List<Filterable<Component>> pages) {
        return new WrittenBookContent(title, author, generation, pages, false);
    }

    public WrittenBookContent tryCraftCopy() {
        return generation >= 2 ? null : new WrittenBookContent(title, author, generation + 1, pages, resolved);
    }
}
