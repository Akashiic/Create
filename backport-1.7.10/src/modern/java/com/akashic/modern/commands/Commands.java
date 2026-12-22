package com.akashic.modern.commands;

import java.util.function.Consumer;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandHandler;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumChatFormatting;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;

/** Os comandos do Brigadier de um lado do jogo. {@link BrigadierCommand} os liga ao 1.7.10. */
public final class Commands {

    public static final int LEVEL_ALL = 0;
    public static final int LEVEL_MODERATORS = 1;
    public static final int LEVEL_GAMEMASTERS = 2;
    public static final int LEVEL_ADMINS = 3;
    public static final int LEVEL_OWNERS = 4;

    /** Dono dos avisos aos operadores, que no 1.7.10 precisam vir de um comando que eles possam usar. */
    static final ICommand NOTIFIER = new CommandBase() {

        @Override
        public String getCommandName() {
            return "create";
        }

        @Override
        public String getCommandUsage(ICommandSender sender) {
            return "/create";
        }

        @Override
        public boolean canCommandSenderUseCommand(ICommandSender sender) {
            return true;
        }

        @Override
        public void processCommand(ICommandSender sender, String[] args) {}
    };

    private static final Logger LOGGER = LogManager.getLogger("Create");
    /** Quanto do comando aparece antes da seta que mostra o erro. */
    private static final int CONTEXT = 10;

    private static Commands server;

    private final CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();

    Commands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    public static <T> RequiredArgumentBuilder<CommandSourceStack, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    /**
     * Cria os comandos do servidor. Chame em FMLServerStartingEvent, a cada mundo aberto.
     *
     * @param register quem acrescenta os comandos, que é o evento RegisterCommandsEvent
     */
    public static void startServer(MinecraftServer minecraftServer,
        Consumer<CommandDispatcher<CommandSourceStack>> register) {
        server = new Commands();
        register.accept(server.dispatcher);
        server.attach((CommandHandler) minecraftServer.getCommandManager(), null);
    }

    /** Os comandos do servidor aberto. */
    public static Commands server() {
        return server;
    }

    void attach(CommandHandler handler, Consumer<String> fallback) {
        for (CommandNode<CommandSourceStack> root : dispatcher.getRoot()
            .getChildren()) {
            Object other = handler.getCommands()
                .get(root.getName());
            if (other != null) LOGGER.warn("O comando /{} de {} deu lugar ao do Create", root.getName(), other.getClass());
            handler.registerCommand(new BrigadierCommand(this, root.getName(), fallback));
        }
    }

    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return dispatcher;
    }

    /** Executa um comando que pode começar com "/". */
    public void performPrefixedCommand(CommandSourceStack source, String command) {
        String line = command.startsWith("/") ? command.substring(1) : command;
        performCommand(dispatcher.parse(line, source), line);
    }

    /** Executa e mostra os erros a quem mandou. */
    public void performCommand(ParseResults<CommandSourceStack> parsed, String line) {
        CommandSourceStack source = parsed.getContext()
            .getSource();
        try {
            dispatcher.execute(parsed);
        } catch (CommandSyntaxException e) {
            source.sendFailure(
                e.getRawMessage() instanceof Component c ? c
                    : Component.literal(
                        e.getRawMessage()
                            .getString()));
            if (e.getInput() != null && e.getCursor() >= 0) source.sendFailure(pointAt(e.getInput(), e.getCursor()));
        } catch (RuntimeException e) {
            LOGGER.error("O comando /{} falhou", line, e);
            source.sendFailure(
                Component.translatableWithFallback(
                    "command.failed",
                    "An unexpected error occurred trying to execute that command"));
        }
    }

    /** O fim do que foi entendido, o resto sublinhado e uma seta. */
    private static Component pointAt(String input, int cursor) {
        int end = Math.min(input.length(), cursor);
        MutableComponent text = Component.literal(end > CONTEXT ? "..." : "")
            .withStyle(EnumChatFormatting.GRAY);
        text.append(input.substring(Math.max(0, end - CONTEXT), end));
        if (end < input.length()) text.append(
            Component.literal(input.substring(end))
                .withStyle(EnumChatFormatting.RED, EnumChatFormatting.UNDERLINE));
        return text.append(
            Component.translatableWithFallback("command.context.here", "<--[HERE]")
                .withStyle(EnumChatFormatting.RED, EnumChatFormatting.ITALIC));
    }
}
