package com.akashic.modern.commands.arguments.selector;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;

import com.akashic.modern.ext.ListAccess;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.level.GameType;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

/**
 * Lê o que foi digitado no lugar de uma entidade. Ficam de fora as opções {@code tag}, {@code advancements} e
 * {@code predicate}, que falam de sistemas que o 1.7.10 não tem.
 */
public final class EntitySelectorParser {

    public static final List<String> SELECTORS = List.of("@p", "@a", "@r", "@s", "@e", "@n");
    public static final List<String> OPTIONS = List.of(
        "name",
        "distance",
        "level",
        "x",
        "y",
        "z",
        "dx",
        "dy",
        "dz",
        "x_rotation",
        "y_rotation",
        "limit",
        "sort",
        "gamemode",
        "team",
        "type",
        "nbt",
        "scores");

    private static final SimpleCommandExceptionType ERROR_INVALID = simple(
        "argument.entity.invalid",
        "Invalid name or UUID");
    private static final SimpleCommandExceptionType ERROR_MISSING = simple(
        "argument.entity.selector.missing",
        "Missing selector type");
    private static final SimpleCommandExceptionType ERROR_UNTERMINATED = simple(
        "argument.entity.options.unterminated",
        "Expected end of options");
    private static final SimpleCommandExceptionType ERROR_NEGATIVE_DISTANCE = simple(
        "argument.entity.options.distance.negative",
        "Distance cannot be negative");
    private static final SimpleCommandExceptionType ERROR_NEGATIVE_LEVEL = simple(
        "argument.entity.options.level.negative",
        "Level shouldn't be negative");
    private static final SimpleCommandExceptionType ERROR_LIMIT = simple(
        "argument.entity.options.limit.toosmall",
        "Limit must be at least 1");
    private static final SimpleCommandExceptionType ERROR_NBT = simple("argument.nbt.expected.compound", "Expected compound tag");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_SELECTOR = dynamic(
        "argument.entity.selector.unknown",
        "Unknown selector type '%s'");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_OPTION = dynamic(
        "argument.entity.options.unknown",
        "Unknown option '%s'");
    private static final DynamicCommandExceptionType ERROR_INAPPLICABLE = dynamic(
        "argument.entity.options.inapplicable",
        "Option '%s' isn't applicable here");
    private static final DynamicCommandExceptionType ERROR_VALUELESS = dynamic(
        "argument.entity.options.valueless",
        "Expected value for option '%s'");
    private static final DynamicCommandExceptionType ERROR_SORT = dynamic(
        "argument.entity.options.sort.irreversible",
        "Invalid or unknown sort type '%s'");
    private static final DynamicCommandExceptionType ERROR_TYPE = dynamic(
        "argument.entity.options.type.invalid",
        "Invalid or unknown entity type '%s'");
    private static final DynamicCommandExceptionType ERROR_GAME_MODE = dynamic(
        "argument.entity.options.mode.invalid",
        "Invalid or unknown game mode '%s'");

    private final StringReader reader;
    private final EntitySelector result = new EntitySelector();
    private final Set<String> used = new HashSet<>();

    private EntitySelectorParser(StringReader reader) {
        this.reader = reader;
    }

    private static SimpleCommandExceptionType simple(String key, String english) {
        return new SimpleCommandExceptionType(Component.translatableWithFallback(key, english));
    }

    private static DynamicCommandExceptionType dynamic(String key, String english) {
        return new DynamicCommandExceptionType(v -> Component.translatableWithFallback(key, english, v));
    }

    public static EntitySelector parse(StringReader reader) throws CommandSyntaxException {
        EntitySelectorParser parser = new EntitySelectorParser(reader);
        if (reader.canRead() && reader.peek() == '@') parser.selector();
        else parser.nameOrId();
        return parser.result;
    }

    private void nameOrId() throws CommandSyntaxException {
        int start = reader.getCursor();
        String text = reader.readString();
        result.limit = 1;
        try {
            result.id = UUID.fromString(text);
        } catch (IllegalArgumentException e) {
            if (text.isEmpty() || text.length() > 16) {
                reader.setCursor(start);
                throw ERROR_INVALID.createWithContext(reader);
            }
            result.playersOnly = true;
            result.playerName = text;
        }
    }

    private void selector() throws CommandSyntaxException {
        int start = reader.getCursor();
        reader.skip();
        if (!reader.canRead()) throw ERROR_MISSING.createWithContext(reader);
        char type = reader.read();
        result.selector = true;
        switch (type) {
            case 'p' -> set(1, true, EntitySelector.Order.NEAREST);
            case 'a' -> set(Integer.MAX_VALUE, true, EntitySelector.Order.ARBITRARY);
            case 'r' -> set(1, true, EntitySelector.Order.RANDOM);
            case 's' -> {
                set(1, false, EntitySelector.Order.ARBITRARY);
                result.self = true;
            }
            case 'e' -> set(Integer.MAX_VALUE, false, EntitySelector.Order.ARBITRARY);
            case 'n' -> set(1, false, EntitySelector.Order.NEAREST);
            default -> {
                reader.setCursor(start);
                throw ERROR_UNKNOWN_SELECTOR.createWithContext(reader, "@" + type);
            }
        }
        if (type == 'e' || type == 'n') result.filters.add(Entity::isEntityAlive);
        if (reader.canRead() && reader.peek() == '[') {
            reader.skip();
            options();
        }
    }

    private void set(int limit, boolean playersOnly, EntitySelector.Order order) {
        result.limit = limit;
        result.playersOnly = playersOnly;
        result.order = order;
    }

    private void options() throws CommandSyntaxException {
        reader.skipWhitespace();
        while (reader.canRead() && reader.peek() != ']') {
            reader.skipWhitespace();
            int start = reader.getCursor();
            String name = reader.readString();
            if (!OPTIONS.contains(name)) {
                reader.setCursor(start);
                throw ERROR_UNKNOWN_OPTION.createWithContext(reader, name);
            }
            reader.skipWhitespace();
            if (!reader.canRead() || reader.peek() != '=') {
                reader.setCursor(start);
                throw ERROR_VALUELESS.createWithContext(reader, name);
            }
            reader.skip();
            reader.skipWhitespace();
            boolean negated = Set.of("name", "gamemode", "team", "type", "nbt")
                .contains(name) && accept('!');
            boolean blocked = result.self && (name.equals("limit") || name.equals("sort"))
                || result.playersOnly && name.equals("type");
            // Uma opção negada pode se repetir; as outras valem uma vez só.
            if (blocked || !negated && !name.equals("nbt") && !used.add(name)) {
                reader.setCursor(start);
                throw ERROR_INAPPLICABLE.createWithContext(reader, name);
            }
            option(name, negated);
            reader.skipWhitespace();
            if (!reader.canRead()) break;
            if (reader.peek() == ',') reader.skip();
            else if (reader.peek() != ']') throw ERROR_UNTERMINATED.createWithContext(reader);
        }
        if (!reader.canRead()) throw ERROR_UNTERMINATED.createWithContext(reader);
        reader.skip();
    }

    private boolean accept(char c) {
        if (!reader.canRead() || reader.peek() != c) return false;
        reader.skip();
        reader.skipWhitespace();
        return true;
    }

    private void filter(boolean negated, Predicate<Entity> test) {
        result.filters.add(negated ? test.negate() : test);
    }

    private double position() throws CommandSyntaxException {
        result.sameWorld = true;
        return reader.readDouble();
    }

    private void option(String name, boolean negated) throws CommandSyntaxException {
        int start = reader.getCursor();
        switch (name) {
            case "name" -> {
                String wanted = reader.readString();
                filter(negated, e -> e.getCommandSenderName()
                    .equals(wanted));
            }
            case "distance" -> {
                result.distance = Range.parse(reader, false);
                if (negative(result.distance)) throw at(start, ERROR_NEGATIVE_DISTANCE);
                result.sameWorld = true;
            }
            case "level" -> {
                Range range = Range.parse(reader, true);
                if (negative(range)) throw at(start, ERROR_NEGATIVE_LEVEL);
                result.playersOnly = true;
                filter(false, e -> e instanceof EntityPlayer p && range.matches(p.experienceLevel));
            }
            case "x" -> result.x = position();
            case "y" -> result.y = position();
            case "z" -> result.z = position();
            case "dx" -> result.dx = position();
            case "dy" -> result.dy = position();
            case "dz" -> result.dz = position();
            case "x_rotation" -> {
                Range range = Range.parse(reader, false);
                filter(false, e -> range.matchesAngle(e.rotationPitch));
            }
            case "y_rotation" -> {
                Range range = Range.parse(reader, false);
                filter(false, e -> range.matchesAngle(e.rotationYaw));
            }
            case "limit" -> {
                result.limit = reader.readInt();
                if (result.limit < 1) throw at(start, ERROR_LIMIT);
            }
            case "sort" -> {
                String order = reader.readUnquotedString();
                try {
                    result.order = EntitySelector.Order.valueOf(order.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) {
                    reader.setCursor(start);
                    throw ERROR_SORT.createWithContext(reader, order);
                }
            }
            case "gamemode" -> {
                String mode = reader.readUnquotedString();
                GameType wanted = Arrays.stream(GameType.values())
                    .filter(
                        t -> t.getName()
                            .equals(mode))
                    .findFirst()
                    .orElse(null);
                if (wanted == null) {
                    reader.setCursor(start);
                    throw ERROR_GAME_MODE.createWithContext(reader, mode);
                }
                result.playersOnly = true;
                // Só jogadores têm modo de jogo, então a negação também deixa as outras entidades de fora.
                filter(false, e -> e instanceof EntityPlayerMP p
                    && (p.gameMode()
                        .getGameModeForPlayer() == wanted) != negated);
            }
            case "team" -> {
                String wanted = reader.readUnquotedString();
                filter(negated, e -> {
                    String team = e instanceof EntityLivingBase l && l.getTeam() != null ? l.getTeam()
                        .getRegisteredName() : "";
                    return team.equals(wanted);
                });
            }
            case "type" -> {
                String text = readName();
                // Aceita também o nome do 1.7.10, como "MinecartRideable".
                String wanted = text.indexOf(':') >= 0 ? text.toLowerCase(Locale.ROOT)
                    : "minecraft:" + text.toLowerCase(Locale.ROOT);
                String legacy = EntityNames.of(text);
                if (!EntityNames.exists(wanted) && !EntityNames.exists(legacy)) {
                    reader.setCursor(start);
                    throw ERROR_TYPE.createWithContext(reader, text);
                }
                if (!negated && wanted.equals("minecraft:player")) result.playersOnly = true;
                filter(negated, e -> {
                    String type = EntityNames.of(e);
                    return type.equals(wanted) || type.equals(legacy);
                });
            }
            case "nbt" -> {
                NBTTagCompound wanted = readCompound();
                filter(negated, e -> {
                    NBTTagCompound data = new NBTTagCompound();
                    e.writeToNBT(data);
                    return contains(wanted, data);
                });
            }
            case "scores" -> scores();
            default -> throw new IllegalStateException(name);
        }
    }

    private static boolean negative(Range range) {
        return range.min() != null && range.min() < 0 || range.max() != null && range.max() < 0;
    }

    private CommandSyntaxException at(int cursor, SimpleCommandExceptionType error) {
        reader.setCursor(cursor);
        return error.createWithContext(reader);
    }

    private String readName() {
        int start = reader.getCursor();
        while (reader.canRead() && (StringReader.isAllowedInUnquotedString(reader.peek()) || reader.peek() == ':'
            || reader.peek() == '/')) reader.skip();
        return reader.getString()
            .substring(start, reader.getCursor());
    }

    private void scores() throws CommandSyntaxException {
        reader.expect('{');
        reader.skipWhitespace();
        while (reader.canRead() && reader.peek() != '}') {
            reader.skipWhitespace();
            String objective = reader.readUnquotedString();
            reader.skipWhitespace();
            reader.expect('=');
            reader.skipWhitespace();
            Range range = Range.parse(reader, true);
            filter(false, e -> {
                Scoreboard board = e.worldObj.getScoreboard();
                ScoreObjective wanted = board.getObjective(objective);
                if (wanted == null) return false;
                String holder = e instanceof EntityPlayer ? e.getCommandSenderName()
                    : e.getUniqueID()
                        .toString();
                // Este mapa não cria a pontuação de quem não tem.
                Map<?, ?> scores = board.func_96510_d(holder);
                return scores.get(wanted) instanceof Score s && range.matches(s.getScorePoints());
            });
            reader.skipWhitespace();
            if (reader.canRead() && reader.peek() == ',') reader.skip();
        }
        reader.expect('}');
    }

    /** Lê até a chave que fecha a primeira, sem contar as que estão entre aspas. */
    private NBTTagCompound readCompound() throws CommandSyntaxException {
        int start = reader.getCursor(), depth = 0;
        char quote = 0;
        while (reader.canRead()) {
            char c = reader.read();
            if (quote != 0) {
                if (c == '\\' && reader.canRead()) reader.skip();
                else if (c == quote) quote = 0;
            } else if (c == '"' || c == '\'') quote = c;
            else if (c == '{') depth++;
            else if (c == '}') depth--;
            if (depth == 0) break;
        }
        String text = reader.getString()
            .substring(start, reader.getCursor());
        try {
            if (depth == 0 && JsonToNBT.func_150315_a(text) instanceof NBTTagCompound tag) return tag;
        } catch (NBTException e) {
            // Cai no erro abaixo.
        }
        throw at(start, ERROR_NBT);
    }

    /** Verdadeiro se tudo de {@code wanted} está em {@code data}. Nas listas a ordem não importa. */
    static boolean contains(NBTBase wanted, NBTBase data) {
        if (wanted instanceof NBTTagCompound w && data instanceof NBTTagCompound d) {
            for (String key : w.getAllKeys()) if (!d.contains(key) || !contains(w.get(key), d.get(key))) return false;
            return true;
        }
        if (wanted instanceof NBTTagList w && data instanceof NBTTagList d) {
            List<NBTBase> expected = ((ListAccess) w).modern$values(), present = ((ListAccess) d).modern$values();
            if (expected.isEmpty()) return present.isEmpty();
            for (NBTBase e : expected) if (present.stream()
                .noneMatch(p -> contains(e, p))) return false;
            return true;
        }
        return wanted.equals(data);
    }
}
