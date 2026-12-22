package com.akashic.modern.neoforge.common.util;

import java.util.OptionalInt;
import java.util.function.Consumer;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.world.MenuProvider;
import com.mojang.authlib.GameProfile;

import cpw.mods.fml.common.FMLCommonHandler;
import io.netty.channel.embedded.EmbeddedChannel;

/**
 * Jogador que não existe, para as máquinas que agem como um. É também o jogador falso do Forge 1.7.10, então os outros
 * mods o reconhecem.
 */
public class FakePlayer extends net.minecraftforge.common.util.FakePlayer {

    public FakePlayer(WorldServer level, GameProfile name) {
        super(level, name);
        new NoConnection(
            FMLCommonHandler.instance()
                .getMinecraftServerInstance(),
            this);
    }

    /** Não há ninguém para ver a tela. */
    @Override
    public OptionalInt openMenu(MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extra) {
        return OptionalInt.empty();
    }

    /**
     * Conexão que descarta tudo. No Forge 1.7.10 o jogador falso não tem conexão nenhuma, e quem lhe manda um pacote
     * derruba o jogo.
     */
    private static final class NoConnection extends NetHandlerPlayServer {

        private static final NetworkManager NOWHERE = new NetworkManager(false);

        static {
            // O FML procura o jogador pelo canal da conexão, que só existe depois disto.
            new EmbeddedChannel(NOWHERE);
        }

        NoConnection(MinecraftServer server, EntityPlayerMP player) {
            super(server, NOWHERE, player);
        }

        @Override
        public void onNetworkTick() {}

        @Override
        public void kickPlayerFromServer(String reason) {}

        @Override
        public void setPlayerLocation(double x, double y, double z, float yaw, float pitch) {}

        @Override
        public void sendPacket(Packet packet) {}
    }
}
