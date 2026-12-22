package com.akashic.modern.world;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.common.util.FakePlayer;

import com.akashic.modern.client.gui.Gui;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentSerialization;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;

/** Os pacotes que mostram texto grande no meio da tela de um jogador. */
public final class ScreenTitles {

    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("create|title");

    private ScreenTitles() {}

    /** Chame uma vez, no preInit, dos dois lados. */
    public static void init() {
        CHANNEL.registerMessage(TimesHandler.class, Times.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(SubtitleHandler.class, Subtitle.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(TitleHandler.class, Title.class, 2, Side.CLIENT);
    }

    public static void send(EntityPlayerMP player, IMessage message) {
        if (!(player instanceof FakePlayer)) CHANNEL.sendTo(message, player);
    }

    public static final class Times implements IMessage {

        private int fadeIn;
        private int stay;
        private int fadeOut;

        public Times() {}

        public Times(int fadeIn, int stay, int fadeOut) {
            this.fadeIn = fadeIn;
            this.stay = stay;
            this.fadeOut = fadeOut;
        }

        @Override
        public void toBytes(ByteBuf bytes) {
            bytes.writeInt(fadeIn)
                .writeInt(stay)
                .writeInt(fadeOut);
        }

        @Override
        public void fromBytes(ByteBuf bytes) {
            fadeIn = bytes.readInt();
            stay = bytes.readInt();
            fadeOut = bytes.readInt();
        }
    }

    private abstract static class Text implements IMessage {

        Component text;

        @Override
        public void toBytes(ByteBuf bytes) {
            ComponentSerialization.STREAM_CODEC.encode(new RegistryFriendlyByteBuf(bytes), text);
        }

        @Override
        public void fromBytes(ByteBuf bytes) {
            text = ComponentSerialization.STREAM_CODEC.decode(new RegistryFriendlyByteBuf(bytes));
        }
    }

    public static final class Subtitle extends Text {

        public Subtitle() {}

        public Subtitle(Component text) {
            this.text = text;
        }
    }

    public static final class Title extends Text {

        public Title() {}

        public Title(Component text) {
            this.text = text;
        }
    }

    public static final class TimesHandler implements IMessageHandler<Times, IMessage> {

        @Override
        public IMessage onMessage(Times message, MessageContext context) {
            Gui.INSTANCE.setTimes(message.fadeIn, message.stay, message.fadeOut);
            return null;
        }
    }

    public static final class SubtitleHandler implements IMessageHandler<Subtitle, IMessage> {

        @Override
        public IMessage onMessage(Subtitle message, MessageContext context) {
            Gui.INSTANCE.setSubtitle(message.text);
            return null;
        }
    }

    public static final class TitleHandler implements IMessageHandler<Title, IMessage> {

        @Override
        public IMessage onMessage(Title message, MessageContext context) {
            Gui.INSTANCE.setTitle(message.text);
            return null;
        }
    }
}
