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
import com.akashic.modern.neoforge.event.EventHooks;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.entity.Pose;
import com.mojang.authlib.GameProfile;

import cpw.mods.fml.common.FMLCommonHandler;
import io.netty.channel.embedded.EmbeddedChannel;

/**
 * Jogador que não existe, para as máquinas que agem como um. É também o jogador falso do Forge 1.7.10, então os outros
 * mods o reconhecem.
 */
public class FakePlayer extends net.minecraftforge.common.util.FakePlayer {

    private EntityDimensions dimensions;

    public FakePlayer(WorldServer level, GameProfile name) {
        super(level, name);
        new NoConnection(
            FMLCommonHandler.instance()
                .getMinecraftServerInstance(),
            this);
        refreshDimensions();
    }

    /** Tamanho e altura dos olhos, que quem ouve o evento de tamanho pode mudar. */
    public void refreshDimensions() {
        Pose pose = getPose();
        dimensions = EventHooks.getEntitySizeForge(this, pose, dimensions, getDefaultDimensions(pose));
        setSize(dimensions.width(), dimensions.height());
    }

    public EntityDimensions getDefaultDimensions(Pose pose) {
        return new EntityDimensions(width, height, super.getEyeHeight(), getDimensions(pose).attachments(), false);
    }

    @Override
    public float getEyeHeight() {
        return dimensions == null ? super.getEyeHeight() : dimensions.eyeHeight();
    }

    @Override
    public void setDead() {
        remove(RemovalReason.DISCARDED);
    }

    public void remove(RemovalReason reason) {
        super.setDead();
    }

    /** Se vestir um item faz barulho e avisa os sensores. O 1.7.10 não faz nenhum dos dois. */
    protected boolean doesEmitEquipEvent(EquipmentSlot slot) {
        return true;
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
