package com.akashic.modern.commands.arguments;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.network.chat.Component;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class ResourceLocationArgument implements ArgumentType<ResourceLocation> {

    private static final SimpleCommandExceptionType ERROR_INVALID = new SimpleCommandExceptionType(
        Component.translatableWithFallback("argument.id.invalid", "Invalid ID"));

    public static ResourceLocationArgument id() {
        return new ResourceLocationArgument();
    }

    public static ResourceLocation getId(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, ResourceLocation.class);
    }

    private static boolean allowed(char c) {
        return c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_' || c == '-' || c == '.' || c == '/' || c == ':';
    }

    @Override
    public ResourceLocation parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead() && allowed(reader.peek())) reader.skip();
        String text = reader.getString()
            .substring(start, reader.getCursor());
        if (!text.isEmpty() && text.indexOf(':') == text.lastIndexOf(':') && text.indexOf('/') != 0) {
            int colon = text.indexOf(':');
            if (colon < 0 || text.lastIndexOf('/', colon) < 0) return new ResourceLocation(text);
        }
        reader.setCursor(start);
        throw ERROR_INVALID.createWithContext(reader);
    }
}
