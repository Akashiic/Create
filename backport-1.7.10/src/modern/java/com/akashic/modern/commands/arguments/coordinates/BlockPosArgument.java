package com.akashic.modern.commands.arguments.coordinates;

import java.util.concurrent.CompletableFuture;

import net.minecraft.world.World;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Crosshair;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.network.chat.Component;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

public class BlockPosArgument implements ArgumentType<Coordinates> {

    public static final SimpleCommandExceptionType ERROR_NOT_LOADED = error(
        "argument.pos.unloaded",
        "That position is not loaded");
    public static final SimpleCommandExceptionType ERROR_OUT_OF_WORLD = error(
        "argument.pos.outofworld",
        "That position is out of this world!");
    static final SimpleCommandExceptionType ERROR_NOT_COMPLETE = error(
        "argument.pos3d.incomplete",
        "Incomplete (expected 3 coordinates)");
    static final SimpleCommandExceptionType ERROR_EXPECTED = error(
        "argument.pos.missing.int",
        "Expected a block position");
    static final SimpleCommandExceptionType ERROR_MIXED_TYPE = error(
        "argument.pos.mixed",
        "Cannot mix world & local coordinates (everything must either use ^ or not)");

    private static SimpleCommandExceptionType error(String key, String english) {
        return new SimpleCommandExceptionType(Component.translatableWithFallback(key, english));
    }

    public static BlockPosArgument blockPos() {
        return new BlockPosArgument();
    }

    public static BlockPos getBlockPos(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, Coordinates.class)
            .getBlockPos(context.getSource());
    }

    public static BlockPos getLoadedBlockPos(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        BlockPos pos = getBlockPos(context, name);
        World level = context.getSource()
            .getLevel();
        if (!level.hasChunkAt(pos)) throw ERROR_NOT_LOADED.create();
        if (!LevelExt.isInSpawnableBounds(pos)) throw ERROR_OUT_OF_WORLD.create();
        return pos;
    }

    @Override
    public Coordinates parse(StringReader reader) throws CommandSyntaxException {
        return Coordinates.parse(reader);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        String typed = builder.getRemaining();
        String[] parts = typed.split(" ", -1);
        if (parts.length > 3) return builder.buildFuture();
        String done = typed.substring(0, typed.length() - parts[parts.length - 1].length());
        // O bloco mirado, se o que já foi digitado for dele. Senão, a posição de quem manda.
        BlockPos aimed = context.getSource() instanceof CommandSourceStack s && s.isPlayer()
            ? Crosshair.block(s.getPlayer())
            : null;
        int[] at = aimed == null ? null : new int[] { aimed.getX(), aimed.getY(), aimed.getZ() };
        for (int i = 0; at != null && i < parts.length - 1; i++) if (!parts[i].equals(String.valueOf(at[i]))) at = null;
        String next = typed.startsWith("^") ? "^" : at == null ? "~" : String.valueOf(at[parts.length - 1]);
        if (next.startsWith(parts[parts.length - 1])) builder.suggest(done + next);
        return builder.buildFuture();
    }
}
