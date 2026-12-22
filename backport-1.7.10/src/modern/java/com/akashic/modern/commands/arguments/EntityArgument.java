package com.akashic.modern.commands.arguments;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

import com.akashic.modern.commands.CommandSourceStack;
import com.akashic.modern.commands.Crosshair;
import com.akashic.modern.commands.SharedSuggestionProvider;
import com.akashic.modern.commands.arguments.selector.EntityNames;
import com.akashic.modern.commands.arguments.selector.EntitySelector;
import com.akashic.modern.commands.arguments.selector.EntitySelectorParser;
import com.akashic.modern.network.chat.Component;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

/** Uma ou várias entidades, ou só jogadores. */
public class EntityArgument implements ArgumentType<EntitySelector> {

    public static final SimpleCommandExceptionType ERROR_NOT_SINGLE_ENTITY = error(
        "argument.entity.toomany",
        "Only one entity is allowed, but the provided selector allows more than one");
    public static final SimpleCommandExceptionType ERROR_NOT_SINGLE_PLAYER = error(
        "argument.player.toomany",
        "Only one player is allowed, but the provided selector allows more than one");
    public static final SimpleCommandExceptionType ERROR_ONLY_PLAYERS_ALLOWED = error(
        "argument.player.entities",
        "Only players may be affected by this command, but the provided selector includes entities");
    public static final SimpleCommandExceptionType NO_ENTITIES_FOUND = error(
        "argument.entity.notfound.entity",
        "No entity was found");
    public static final SimpleCommandExceptionType NO_PLAYERS_FOUND = error(
        "argument.entity.notfound.player",
        "No player was found");
    public static final SimpleCommandExceptionType ERROR_SELECTORS_NOT_ALLOWED = error(
        "argument.entity.selector.not_allowed",
        "Selector not allowed");

    private final boolean single;
    private final boolean playersOnly;

    protected EntityArgument(boolean single, boolean playersOnly) {
        this.single = single;
        this.playersOnly = playersOnly;
    }

    private static SimpleCommandExceptionType error(String key, String english) {
        return new SimpleCommandExceptionType(Component.translatableWithFallback(key, english));
    }

    public static EntityArgument entity() {
        return new EntityArgument(true, false);
    }

    public static EntityArgument entities() {
        return new EntityArgument(false, false);
    }

    public static EntityArgument player() {
        return new EntityArgument(true, true);
    }

    public static EntityArgument players() {
        return new EntityArgument(false, true);
    }

    private static EntitySelector selector(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, EntitySelector.class);
    }

    public static Entity getEntity(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        List<Entity> found = selector(context, name).findEntities(context.getSource());
        if (found.isEmpty()) throw NO_ENTITIES_FOUND.create();
        if (found.size() > 1) throw ERROR_NOT_SINGLE_ENTITY.create();
        return found.get(0);
    }

    public static Collection<? extends Entity> getOptionalEntities(CommandContext<CommandSourceStack> context,
        String name) throws CommandSyntaxException {
        return selector(context, name).findEntities(context.getSource());
    }

    public static Collection<? extends Entity> getEntities(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        Collection<? extends Entity> found = getOptionalEntities(context, name);
        if (found.isEmpty()) throw NO_ENTITIES_FOUND.create();
        return found;
    }

    public static EntityPlayerMP getPlayer(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        List<EntityPlayerMP> found = selector(context, name).findPlayers(context.getSource());
        if (found.size() != 1) throw NO_PLAYERS_FOUND.create();
        return found.get(0);
    }

    public static Collection<EntityPlayerMP> getOptionalPlayers(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        return selector(context, name).findPlayers(context.getSource());
    }

    public static Collection<EntityPlayerMP> getPlayers(CommandContext<CommandSourceStack> context, String name)
        throws CommandSyntaxException {
        Collection<EntityPlayerMP> found = getOptionalPlayers(context, name);
        if (found.isEmpty()) throw NO_PLAYERS_FOUND.create();
        return found;
    }

    @Override
    public EntitySelector parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        EntitySelector selector = EntitySelectorParser.parse(reader);
        SimpleCommandExceptionType error = single && selector.getMaxResults() > 1
            ? playersOnly ? ERROR_NOT_SINGLE_PLAYER : ERROR_NOT_SINGLE_ENTITY
            : playersOnly && selector.includesEntities() && !selector.isSelfSelector() ? ERROR_ONLY_PLAYERS_ALLOWED
                : null;
        if (error == null) return selector;
        reader.setCursor(start);
        throw error.createWithContext(reader);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        if (!(context.getSource() instanceof CommandSourceStack source)) return builder.buildFuture();
        String typed = builder.getRemaining();
        boolean selectors = source.hasPermission(2);
        if (typed.startsWith("@") && typed.indexOf('[') > 0) return selectors ? options(typed, builder)
            : builder.buildFuture();
        List<String> names = new ArrayList<>();
        if (source.getServer() != null) names.addAll(
            List.of(
                source.getServer()
                    .getAllUsernames()));
        if (selectors) names.addAll(EntitySelectorParser.SELECTORS);
        if (source.isPlayer()) {
            Entity aimed = Crosshair.entity(source.getPlayer());
            if (aimed != null && (!playersOnly || aimed instanceof EntityPlayer)) names.add(
                aimed instanceof EntityPlayer ? aimed.getCommandSenderName()
                    : aimed.getUniqueID()
                        .toString());
        }
        return SharedSuggestionProvider.suggest(
            names.stream()
                .distinct(),
            builder);
    }

    /** Completa a última opção dentro dos colchetes. */
    private static CompletableFuture<Suggestions> options(String typed, SuggestionsBuilder builder) {
        int from = Math.max(typed.lastIndexOf('['), typed.lastIndexOf(',')) + 1;
        int equals = typed.indexOf('=', from);
        if (equals < 0) return SharedSuggestionProvider.suggest(
            EntitySelectorParser.OPTIONS.stream()
                .map(o -> o + "="),
            builder.createOffset(builder.getStart() + from));
        String option = typed.substring(from, equals);
        int value = typed.startsWith("!", equals + 1) ? equals + 2 : equals + 1;
        Collection<String> values = switch (option) {
            case "sort" -> List.of("nearest", "furthest", "random", "arbitrary");
            case "gamemode" -> List.of("survival", "creative", "adventure", "spectator");
            case "type" -> EntityNames.all();
            default -> List.of();
        };
        SuggestionsBuilder at = builder.createOffset(builder.getStart() + value);
        if (!option.equals("type")) return SharedSuggestionProvider.suggest(values, at);
        return SharedSuggestionProvider.suggestResource(
            values.stream()
                .map(net.minecraft.util.ResourceLocation::new),
            at);
    }
}
