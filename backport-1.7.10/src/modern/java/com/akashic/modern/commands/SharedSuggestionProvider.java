package com.akashic.modern.commands;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import net.minecraft.util.ResourceLocation;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

/** Filtra o que completar com Tab pelo que já foi digitado. */
public final class SharedSuggestionProvider {

    private SharedSuggestionProvider() {}

    /** O digitado pode começar em qualquer parte do nome, depois de "." ou "_". */
    public static boolean matchesSubStr(String typed, String name) {
        int at = 0;
        while (!name.startsWith(typed, at)) {
            int next = -1;
            for (int i = at; i < name.length() && next < 0; i++)
                if (name.charAt(i) == '.' || name.charAt(i) == '_') next = i;
            if (next < 0) return false;
            at = next + 1;
        }
        return true;
    }

    public static CompletableFuture<Suggestions> suggest(Stream<String> values, SuggestionsBuilder builder) {
        String typed = builder.getRemaining()
            .toLowerCase(Locale.ROOT);
        values.filter(v -> matchesSubStr(typed, v.toLowerCase(Locale.ROOT)))
            .forEach(builder::suggest);
        return builder.buildFuture();
    }

    public static CompletableFuture<Suggestions> suggest(Iterable<String> values, SuggestionsBuilder builder) {
        return suggest(StreamSupport.stream(values.spliterator(), false), builder);
    }

    public static CompletableFuture<Suggestions> suggest(String[] values, SuggestionsBuilder builder) {
        return suggest(Stream.of(values), builder);
    }

    public static CompletableFuture<Suggestions> suggestResource(Stream<ResourceLocation> values,
        SuggestionsBuilder builder) {
        String typed = builder.getRemaining()
            .toLowerCase(Locale.ROOT);
        boolean qualified = typed.indexOf(':') >= 0;
        values.filter(
            v -> qualified ? matchesSubStr(typed, v.toString())
                : matchesSubStr(typed, v.getResourceDomain()) || matchesSubStr(typed, v.getResourcePath()))
            .forEach(v -> builder.suggest(v.toString()));
        return builder.buildFuture();
    }

    public static CompletableFuture<Suggestions> suggestResource(Iterable<ResourceLocation> values,
        SuggestionsBuilder builder) {
        return suggestResource(StreamSupport.stream(values.spliterator(), false), builder);
    }
}
