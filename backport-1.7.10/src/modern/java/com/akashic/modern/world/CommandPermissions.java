package com.akashic.modern.world;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.util.FakePlayer;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;

/** O nível de comandos de cada jogador. O 1.7.10 não o conta ao cliente, e as telas do jogo moderno perguntam por ele. */
public final class CommandPermissions {

    private static final int HIGHEST = 4;
    private static final int CHECK_INTERVAL = 20;
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("create|permission");

    private static volatile int ownLevel;

    private final Map<EntityPlayer, Integer> sent = new WeakHashMap<>();

    private CommandPermissions() {}

    /** Chame uma vez, no preInit, dos dois lados. */
    public static void init() {
        CHANNEL.registerMessage(LevelHandler.class, Level.class, 0, Side.CLIENT);
        FMLCommonHandler.instance()
            .bus()
            .register(new CommandPermissions());
    }

    public static boolean has(EntityPlayer player, int level) {
        return player.worldObj.isRemote ? ownLevel >= level : player.canCommandSenderUseCommand(level, "");
    }

    /** Também pega quem vira operador ou deixa de ser no meio do jogo. */
    @SubscribeEvent
    public void afterPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.ticksExisted % CHECK_INTERVAL != 1) return;
        if (!(event.player instanceof EntityPlayerMP player) || player instanceof FakePlayer) return;
        int level = HIGHEST;
        while (level > 0 && !has(player, level)) level--;
        Integer before = sent.put(player, level);
        if (before != null && before == level) return;
        Level message = new Level();
        message.level = level;
        CHANNEL.sendTo(message, player);
    }

    public static final class Level implements IMessage {

        private int level;

        @Override
        public void toBytes(ByteBuf bytes) {
            bytes.writeByte(level);
        }

        @Override
        public void fromBytes(ByteBuf bytes) {
            level = bytes.readByte();
        }
    }

    public static final class LevelHandler implements IMessageHandler<Level, IMessage> {

        @Override
        public IMessage onMessage(Level message, MessageContext context) {
            ownLevel = message.level;
            return null;
        }
    }
}
