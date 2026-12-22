package com.akashic.modern.commands.arguments;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.network.chat.Component;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class UuidArgument implements ArgumentType<UUID> {

    public static final SimpleCommandExceptionType ERROR_INVALID_UUID = new SimpleCommandExceptionType(
        Component.translatableWithFallback("argument.uuid.invalid", "Invalid UUID"));

    private static final Pattern ALLOWED = Pattern.compile("^([-A-Fa-f0-9]+)");

    public static UuidArgument uuid() {
        return new UuidArgument();
    }

    public static UUID getUuid(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, UUID.class);
    }

    @Override
    public UUID parse(StringReader reader) throws CommandSyntaxException {
        Matcher matcher = ALLOWED.matcher(reader.getRemaining());
        if (matcher.find()) try {
            UUID id = UUID.fromString(matcher.group(1));
            reader.setCursor(reader.getCursor() + matcher.end());
            return id;
        } catch (IllegalArgumentException e) {
            // Cai no erro abaixo.
        }
        throw ERROR_INVALID_UUID.createWithContext(reader);
    }
}
