package com.akashic.modern.world.inventory;

import java.util.OptionalInt;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.FakePlayer;

import com.akashic.modern.client.gui.Gui;
import com.akashic.modern.client.gui.screens.MenuScreens;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentSerialization;
import com.akashic.modern.world.MenuProvider;
import com.akashic.modern.world.PlayerActions;
import com.akashic.modern.world.ScreenTitles;
import com.akashic.modern.world.CommandPermissions;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/**
 * Abre no cliente os menus que o servidor cria e mostra as mensagens acima da barra de itens. Também liga o aviso do
 * nível de comandos, que as telas usam.
 */
public final class MenuNetwork implements PlayerActions {

    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("create|menu");

    private MenuNetwork() {}

    /** Chame uma vez, no preInit, dos dois lados. */
    public static void init() {
        CHANNEL.registerMessage(OpenMenuHandler.class, OpenMenu.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(ActionBarHandler.class, ActionBar.class, 1, Side.CLIENT);
        PlayerActions.install(new MenuNetwork());
        CommandPermissions.init();
        ScreenTitles.init();
    }

    @Override
    public OptionalInt openMenu(EntityPlayerMP player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extra) {
        if (player instanceof FakePlayer) return OptionalInt.empty();
        if (player.openContainer != player.inventoryContainer) player.closeScreen();
        player.getNextWindowId();
        int id = player.currentWindowId;
        Container menu = provider.createMenu(id, player.inventory, player);
        if (menu == null) return OptionalInt.empty();
        if (!(menu instanceof ModernMenu modern)) throw new IllegalArgumentException("Menu sem tipo: " + menu);

        ByteBuf bytes = Unpooled.buffer();
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(bytes);
        provider.writeClientSideData(menu, buffer);
        extra.accept(buffer);
        OpenMenu message = new OpenMenu();
        message.id = id;
        message.type = BuiltInRegistries.MENU.getKey(modern.getType());
        message.title = provider.getDisplayName();
        message.extra = new byte[bytes.readableBytes()];
        bytes.readBytes(message.extra);
        CHANNEL.sendTo(message, player);

        player.openContainer = menu;
        modern.setViewer(player);
        menu.windowId = id;
        // Manda o conteúdo dos espaços; tem de vir depois da mensagem que cria o menu.
        menu.addCraftingToCrafters(player);
        return OptionalInt.of(id);
    }

    @Override
    public void displayClientMessage(EntityPlayer player, Component message, boolean actionBar) {
        if (!actionBar) player.addChatMessage(message.toChat());
        else if (player.worldObj.isRemote) ActionBarHandler.show(message);
        else if (player instanceof EntityPlayerMP server && !(player instanceof FakePlayer)) {
            ActionBar packet = new ActionBar();
            packet.text = message;
            CHANNEL.sendTo(packet, server);
        }
    }

    public static final class OpenMenu implements IMessage {

        private int id;
        private ResourceLocation type;
        private Component title;
        private byte[] extra;

        @Override
        public void toBytes(ByteBuf bytes) {
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(bytes);
            buffer.writeVarInt(id);
            buffer.writeResourceLocation(type);
            ComponentSerialization.STREAM_CODEC.encode(buffer, title);
            buffer.writeByteArray(extra);
        }

        @Override
        public void fromBytes(ByteBuf bytes) {
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(bytes);
            id = buffer.readVarInt();
            type = buffer.readResourceLocation();
            title = ComponentSerialization.STREAM_CODEC.decode(buffer);
            extra = buffer.readByteArray();
        }
    }

    public static final class OpenMenuHandler implements IMessageHandler<OpenMenu, IMessage> {

        @Override
        public IMessage onMessage(OpenMenu message, MessageContext context) {
            RegistryFriendlyByteBuf extra = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(message.extra));
            MenuScreens.open(message.type, Minecraft.getMinecraft(), message.id, message.title, extra);
            return null;
        }
    }

    public static final class ActionBar implements IMessage {

        private Component text;

        @Override
        public void toBytes(ByteBuf bytes) {
            ComponentSerialization.STREAM_CODEC.encode(new RegistryFriendlyByteBuf(bytes), text);
        }

        @Override
        public void fromBytes(ByteBuf bytes) {
            text = ComponentSerialization.STREAM_CODEC.decode(new RegistryFriendlyByteBuf(bytes));
        }
    }

    public static final class ActionBarHandler implements IMessageHandler<ActionBar, IMessage> {

        @Override
        public IMessage onMessage(ActionBar message, MessageContext context) {
            show(message.text);
            return null;
        }

        static void show(Component text) {
            Gui.INSTANCE.setOverlayMessage(text, false);
        }
    }
}
