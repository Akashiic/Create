package com.akashic.modern.neoforge.network;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.neoforge.internal.PayloadChannel;
import com.akashic.modern.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.akashic.modern.neoforge.server.ServerLifecycleHooks;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.fml.config.ConfigTracker;
import com.akashic.modern.neoforged.fml.config.ModConfig;
import com.akashic.modern.neoforged.fml.event.config.ModConfigEvent;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.network.protocol.PacketFlow;
import com.akashic.modern.network.protocol.common.custom.CustomPacketPayload;
import com.akashic.modern.world.item.CreativeModeTabs;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;

/**
 * Leva a configuração do servidor aos clientes: inteira antes de entrarem no mundo, e de novo cada arquivo que mudar. Quem
 * joga no próprio mundo já usa os mesmos valores e não recebe nada.
 */
public final class ConfigSync {

    private static final Logger LOGGER = LogManager.getLogger("Create/Config");

    private static final Set<ModConfig> CHANGED = ConcurrentHashMap.newKeySet();

    /** @param contents o arquivo, em TOML */
    private record ConfigFilePayload(String fileName, String contents) implements CustomPacketPayload {

        static final Type<ConfigFilePayload> TYPE = new Type<>(new ResourceLocation("neoforge", "config_file"));
        static final StreamCodec<RegistryFriendlyByteBuf, ConfigFilePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            ConfigFilePayload::fileName,
            ByteBufCodecs.stringUtf8(Integer.MAX_VALUE),
            ConfigFilePayload::contents,
            ConfigFilePayload::new);

        @Override
        public Type<ConfigFilePayload> type() {
            return TYPE;
        }
    }

    private ConfigSync() {}

    /** Depois de os mods registrarem as configurações. */
    public static void init() {
        for (ModConfig config : ConfigTracker.INSTANCE.ofType(ModConfig.Type.SERVER)) {
            IEventBus bus = config.getContainer()
                .getEventBus();
            // Só um mod da camada moderna recebe estes avisos.
            if (bus != null) bus.addListener((ModConfigEvent.Reloading event) -> {
                if (event.getConfig() == config) CHANGED.add(config);
            });
        }
    }

    public static void registerPayload(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
            .playToClient(ConfigFilePayload.TYPE, ConfigFilePayload.CODEC, (payload, context) -> accept(payload));
    }

    private static void accept(ConfigFilePayload payload) {
        ModConfig config = ConfigTracker.INSTANCE.byFileName(payload.fileName());
        if (config == null || config.getType() != ModConfig.Type.SERVER) {
            LOGGER.warn("O servidor mandou uma configuração desconhecida: {}", payload.fileName());
            return;
        }
        ConfigTracker.acceptSyncedConfig(
            config,
            payload.contents()
                .getBytes(StandardCharsets.UTF_8));
        CreativeModeTabs.rebuild();
    }

    private static void send(Iterable<ModConfig> configs, Consumer<Packet> target) {
        for (ModConfig config : configs) {
            String contents = ConfigTracker.contents(config);
            if (contents != null) PayloadChannel
                .encode(PacketFlow.CLIENTBOUND, new ConfigFilePayload(config.getFileName(), contents))
                .forEach(target);
        }
    }

    public static final class Listener {

        /** O FML avisa antes de mandar o mundo ao cliente, como na etapa de configuração do jogo moderno. */
        @SubscribeEvent
        public void joining(FMLNetworkEvent.ServerConnectionFromClientEvent event) {
            if (event.isLocal) return;
            NetworkManager connection = event.manager;
            send(ConfigTracker.INSTANCE.ofType(ModConfig.Type.SERVER), connection::scheduleOutboundPacket);
        }

        @SubscribeEvent
        public void serverTick(TickEvent.ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || CHANGED.isEmpty()) return;
            List<ModConfig> changed = new ArrayList<>(CHANGED);
            CHANGED.removeAll(changed);
            for (Object player : MinecraftServer.getServer()
                .getConfigurationManager().playerEntityList) {
                NetworkManager connection = ((EntityPlayerMP) player).playerNetServerHandler.netManager;
                if (!connection.isLocalChannel()) send(changed, connection::scheduleOutboundPacket);
            }
        }

        /** Os valores eram daquele servidor. */
        @SubscribeEvent
        public void left(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
            if (ServerLifecycleHooks.getCurrentServer() == null)
                ConfigTracker.INSTANCE.unloadConfigs(ModConfig.Type.SERVER);
        }
    }
}
