package com.akashic.modern.commands;

import java.util.function.IntPredicate;
import java.util.function.Supplier;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.RegistryAccess;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.phys.Vec2;
import com.akashic.modern.world.phys.Vec3;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

/** De onde um comando é dado: quem, em que lugar e com que permissão. */
public class CommandSourceStack {

    public static final SimpleCommandExceptionType ERROR_NOT_PLAYER = new SimpleCommandExceptionType(
        Component.translatableWithFallback("permissions.requires.player", "A player is required to run this command here"));
    public static final SimpleCommandExceptionType ERROR_NOT_ENTITY = new SimpleCommandExceptionType(
        Component.translatableWithFallback("permissions.requires.entity", "An entity is required to run this command here"));

    private final CommandSource source;
    private final Vec3 position;
    private final Vec2 rotation;
    private final WorldServer level;
    private final IntPredicate permission;
    private final String textName;
    private final Component displayName;
    private final MinecraftServer server;
    private final Entity entity;
    /** Quem mandou o comando no 1.7.10, ou {@code null} quando o comando não veio de lá. */
    private final ICommandSender sender;

    private CommandSourceStack(CommandSource source, Vec3 position, Vec2 rotation, WorldServer level,
        IntPredicate permission, String textName, Component displayName, MinecraftServer server, Entity entity,
        ICommandSender sender) {
        this.source = source;
        this.position = position;
        this.rotation = rotation;
        this.level = level;
        this.permission = permission;
        this.textName = textName;
        this.displayName = displayName;
        this.server = server;
        this.entity = entity;
        this.sender = sender;
    }

    public CommandSourceStack(CommandSource source, Vec3 position, Vec2 rotation, WorldServer level, int permission,
        String textName, Component displayName, MinecraftServer server, Entity entity) {
        this(source, position, rotation, level, p -> p <= permission, textName, displayName, server, entity, null);
    }

    /** @param command nome do comando, pelo qual os mods de permissão do 1.7.10 perguntam */
    public static CommandSourceStack of(ICommandSender sender, String command) {
        Entity entity = sender instanceof Entity e ? e : null;
        boolean client = sender.getEntityWorld() != null && sender.getEntityWorld().isRemote;
        MinecraftServer server = client ? null : MinecraftServer.getServer();
        WorldServer level = sender.getEntityWorld() instanceof WorldServer w ? w
            : server == null ? null : server.overworld();
        Vec3 position;
        if (entity != null) position = new Vec3(entity.posX, entity.boundingBox.minY, entity.posZ);
        else {
            ChunkCoordinates c = sender.getPlayerCoordinates();
            // O console fica no canto do bloco e o bloco de comando no centro dele.
            position = sender == server ? new Vec3(c.posX, c.posY, c.posZ)
                : new Vec3(c.posX + 0.5, c.posY + 0.5, c.posZ + 0.5);
        }
        return new CommandSourceStack(
            message -> sender.addChatMessage(message.toChat()),
            position,
            entity == null ? Vec2.ZERO : new Vec2(entity.rotationPitch, entity.rotationYaw),
            level,
            // Os comandos do cliente só mexem no próprio jogo, e ali o 1.7.10 responderia sempre não.
            p -> p <= 0 || client || sender.canCommandSenderUseCommand(p, command),
            sender.getCommandSenderName(),
            Component.of(sender.func_145748_c_()),
            server,
            entity,
            sender);
    }

    public boolean hasPermission(int level) {
        return permission.test(level);
    }

    public Entity getEntity() {
        return entity;
    }

    public Entity getEntityOrException() throws CommandSyntaxException {
        if (entity == null) throw ERROR_NOT_ENTITY.create();
        return entity;
    }

    public boolean isPlayer() {
        return entity instanceof EntityPlayerMP;
    }

    public EntityPlayerMP getPlayer() {
        return entity instanceof EntityPlayerMP player ? player : null;
    }

    public EntityPlayerMP getPlayerOrException() throws CommandSyntaxException {
        if (entity instanceof EntityPlayerMP player) return player;
        throw ERROR_NOT_PLAYER.create();
    }

    /** Mundo do servidor. É {@code null} em um comando do cliente. */
    public WorldServer getLevel() {
        return level;
    }

    public Vec3 getPosition() {
        return position;
    }

    /** Inclinação em x e direção em y. */
    public Vec2 getRotation() {
        return rotation;
    }

    public MinecraftServer getServer() {
        return server;
    }

    public RegistryAccess registryAccess() {
        return RegistryAccess.GLOBAL;
    }

    public String getTextName() {
        return textName;
    }

    public Component getDisplayName() {
        return displayName;
    }

    public void sendSystemMessage(Component message) {
        source.sendSystemMessage(message);
    }

    /** @param tellAdmins se os outros operadores e o registro do servidor também ficam sabendo */
    public void sendSuccess(Supplier<Component> message, boolean tellAdmins) {
        boolean admins = tellAdmins && sender != null && server != null;
        if (!source.acceptsSuccess() && !admins) return;
        Component text = message.get();
        if (source.acceptsSuccess()) source.sendSystemMessage(text);
        if (!admins) return;
        IChatComponent chat = text.toChat();
        // A opção 1 evita repetir a mensagem para quem mandou o comando.
        CommandBase.func_152374_a(sender, Commands.NOTIFIER, 1, "%s", chat);
    }

    public void sendFailure(Component message) {
        if (source.acceptsFailure()) source.sendSystemMessage(
            Component.empty()
                .append(message)
                .withStyle(EnumChatFormatting.RED));
    }
}
