package com.akashic.modern.commands;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.tree.CommandNode;

/** Uma raiz do Brigadier, como "/create", vista como comando do 1.7.10. */
final class BrigadierCommand extends CommandBase {

    private final Commands commands;
    private final String name;
    private final Consumer<String> fallback;

    /**
     * @param fallback recebe a linha inteira quando este lado não conhece o comando; {@code null} mostra o erro. O
     *                 cliente a manda ao servidor, porque cada lado tem uma parte de "/create"
     */
    BrigadierCommand(Commands commands, String name, Consumer<String> fallback) {
        this.commands = commands;
        this.name = name;
        this.fallback = fallback;
    }

    private CommandNode<CommandSourceStack> root() {
        return commands.getDispatcher()
            .getRoot()
            .getChild(name);
    }

    private ParseResults<CommandSourceStack> parse(ICommandSender sender, String line) {
        return commands.getDispatcher()
            .parse(line, CommandSourceStack.of(sender, name));
    }

    private String line(String[] args) {
        return args.length == 0 ? name : name + " " + String.join(" ", args);
    }

    @Override
    public String getCommandName() {
        return name;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/" + name
            + " "
            + String.join(
                " | ",
                commands.getDispatcher()
                    .getSmartUsage(root(), CommandSourceStack.of(sender, name))
                    .values());
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return root().canUse(CommandSourceStack.of(sender, name));
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        String line = line(args);
        ParseResults<CommandSourceStack> parsed = parse(sender, line);
        if (fallback != null && unknown(parsed)) fallback.accept("/" + line);
        else commands.performCommand(parsed, line);
    }

    /** Verdadeiro se falta um pedaço do comando deste lado. Um argumento errado de um comando conhecido não conta. */
    private static boolean unknown(ParseResults<CommandSourceStack> parsed) {
        return parsed.getExceptions()
            .isEmpty() && (parsed.getReader()
                .canRead() || parsed.getContext()
                    .getLastChild()
                    .getCommand() == null);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        String line = line(args);
        int word = line.lastIndexOf(' ') + 1;
        Set<String> options = new LinkedHashSet<>();
        for (Suggestion s : commands.getDispatcher()
            .getCompletionSuggestions(parse(sender, line))
            .join()
            .getList()) {
            String full = s.apply(line);
            if (full.length() <= word) continue;
            // O chat do 1.7.10 completa e alterna uma palavra por vez.
            int end = full.indexOf(' ', word);
            options.add(full.substring(word, end < 0 ? full.length() : end));
        }
        return new ArrayList<>(options);
    }
}
