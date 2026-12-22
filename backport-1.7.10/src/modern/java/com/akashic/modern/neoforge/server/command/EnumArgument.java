package com.akashic.modern.neoforge.server.command;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.akashic.modern.commands.SharedSuggestionProvider;
import com.akashic.modern.network.chat.Component;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

/** Uma das constantes de um enum, pelo nome dela no código. */
public class EnumArgument<T extends Enum<T>> implements ArgumentType<T> {

    private static final Dynamic2CommandExceptionType INVALID = new Dynamic2CommandExceptionType(
        (found, constants) -> Component.translatableWithFallback(
            "commands.neoforge.arguments.enum.invalid",
            "Enum constant must be one of %s, found %s",
            constants,
            found));

    private final Class<T> type;

    private EnumArgument(Class<T> type) {
        this.type = type;
    }

    public static <R extends Enum<R>> EnumArgument<R> enumArgument(Class<R> type) {
        return new EnumArgument<>(type);
    }

    private List<String> names() {
        return Arrays.stream(type.getEnumConstants())
            .map(Enum::name)
            .toList();
    }

    @Override
    public T parse(StringReader reader) throws CommandSyntaxException {
        String name = reader.readUnquotedString();
        for (T constant : type.getEnumConstants()) if (constant.name()
            .equals(name)) return constant;
        throw INVALID.createWithContext(reader, name, names().toString());
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(names(), builder);
    }

    @Override
    public Collection<String> getExamples() {
        return names();
    }
}
