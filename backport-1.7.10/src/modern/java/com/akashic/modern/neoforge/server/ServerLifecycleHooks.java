package com.akashic.modern.neoforge.server;

import java.nio.file.Path;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.chunk.storage.AnvilSaveConverter;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.commands.Commands;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.RegisterCommandsEvent;
import com.akashic.modern.neoforge.event.server.ServerAboutToStartEvent;
import com.akashic.modern.neoforge.event.server.ServerStartedEvent;
import com.akashic.modern.neoforge.event.server.ServerStartingEvent;
import com.akashic.modern.neoforge.event.server.ServerStoppedEvent;
import com.akashic.modern.neoforge.event.server.ServerStoppingEvent;
import com.akashic.modern.neoforged.fml.config.ConfigTracker;
import com.akashic.modern.neoforged.fml.config.ModConfig;
import com.akashic.modern.neoforged.fml.loading.FMLPaths;
import com.akashic.modern.world.item.CreativeModeTabs;

/** Etapas do servidor, do dedicado e do que o cliente abre para jogar sozinho. Quem as chama é o mod no 1.7.10. */
public final class ServerLifecycleHooks {

    @Nullable
    private static volatile MinecraftServer currentServer;

    private ServerLifecycleHooks() {}

    /** @return {@code null} sem um mundo aberto nesta máquina */
    @Nullable
    public static MinecraftServer getCurrentServer() {
        return currentServer;
    }

    /** Antes de o mundo abrir. A configuração do servidor pode ser trocada em cada mundo. */
    public static void handleServerAboutToStart(MinecraftServer server) {
        currentServer = server;
        ConfigTracker.INSTANCE.loadConfigs(ModConfig.Type.SERVER, FMLPaths.CONFIGDIR.get(), serverConfig(server));
        NeoForge.EVENT_BUS.post(new ServerAboutToStartEvent(server));
        CreativeModeTabs.rebuild();
    }

    /** Nesta hora o servidor ainda não criou o mundo, então a pasta vem do nome dele. */
    private static Path serverConfig(MinecraftServer server) {
        return ((AnvilSaveConverter) server.getActiveAnvilConverter()).savesDirectory.toPath()
            .resolve(server.getFolderName())
            .resolve("serverconfig");
    }

    public static void handleServerStarting(MinecraftServer server) {
        Commands.startServer(server, dispatcher -> NeoForge.EVENT_BUS.post(new RegisterCommandsEvent(dispatcher)));
        NeoForge.EVENT_BUS.post(new ServerStartingEvent(server));
    }

    public static void handleServerStarted(MinecraftServer server) {
        NeoForge.EVENT_BUS.post(new ServerStartedEvent(server));
    }

    public static void handleServerStopping(MinecraftServer server) {
        NeoForge.EVENT_BUS.post(new ServerStoppingEvent(server));
    }

    /** Também chega aqui quando o servidor nem conseguiu abrir. */
    public static void handleServerStopped(MinecraftServer server) {
        NeoForge.EVENT_BUS.post(new ServerStoppedEvent(server));
        currentServer = null;
        ConfigTracker.INSTANCE.unloadConfigs(ModConfig.Type.SERVER);
    }
}
