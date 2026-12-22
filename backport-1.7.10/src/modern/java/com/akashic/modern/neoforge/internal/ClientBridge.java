package com.akashic.modern.neoforge.internal;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

import com.akashic.modern.commands.ClientCommands;
import com.akashic.modern.neoforge.client.event.ClientTickEvent;
import com.akashic.modern.neoforge.client.event.RegisterClientCommandsEvent;
import com.akashic.modern.neoforge.client.event.RegisterClientReloadListenersEvent;
import com.akashic.modern.neoforge.client.event.RegisterKeyMappingsEvent;
import com.akashic.modern.neoforge.client.event.RenderFrameEvent;
import com.akashic.modern.neoforge.client.event.TextureAtlasStitchedEvent;
import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;
import com.akashic.modern.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforged.fml.ModLoader;
import com.akashic.modern.server.packs.resources.ClientResourceManager;
import com.akashic.modern.server.packs.resources.PreparableReloadListener;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventBus;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** A parte da {@link ForgeBridge} que só existe no cliente. O servidor nunca carrega esta classe. */
public final class ClientBridge {

    private static List<PreparableReloadListener> reloadListeners = List.of();

    private ClientBridge() {}

    static void init() {
        frames(
            FMLCommonHandler.instance()
                .bus());
        drawing(MinecraftForge.EVENT_BUS);
        LegacyEvents.link(MinecraftForge.EVENT_BUS, MouseEvent.class, e -> ClientInput.mouseBefore());
        FMLCommonHandler.instance()
            .bus()
            .register(new Listener());
        MinecraftForge.EVENT_BUS.register(new Listener());
    }

    private static void frames(EventBus bus) {
        LegacyEvents.link(bus, TickEvent.ClientTickEvent.class, e -> {
            if (e.phase == TickEvent.Phase.END) return new ClientTickEvent.Post();
            if (!Minecraft.getMinecraft()
                .isGamePaused()) {
                ClientFog.tick();
                ClientCamera.tick();
            }
            return new ClientTickEvent.Pre();
        });
        LegacyEvents.link(bus, TickEvent.RenderTickEvent.class, e -> {
            var timer = Minecraft.getMinecraft()
                .getTimer();
            return e.phase == TickEvent.Phase.START ? new RenderFrameEvent.Pre(timer)
                : new RenderFrameEvent.Post(timer);
        });
    }

    private static void drawing(EventBus bus) {
        LegacyEvents.linkPairs(bus, DrawBlockHighlightEvent.class, ClientDrawing::highlight);
        LegacyEvents.linkPairs(bus, RenderWorldLastEvent.class, ClientDrawing::world);
        LegacyEvents.linkPairs(bus, RenderPlayerEvent.Pre.class, ClientDrawing::player);
        LegacyEvents.linkPairs(bus, RenderPlayerEvent.Post.class, ClientDrawing::player);
    }

    /** O que não vira um evento só, ou vai para os mods e não para o barramento do jogo. */
    public static final class Listener {

        @SubscribeEvent
        public void keyPressed(InputEvent.KeyInputEvent event) {
            ClientInput.key();
        }

        @SubscribeEvent
        public void mouseUsed(InputEvent.MouseInputEvent event) {
            ClientInput.mouseAfter();
        }

        @SubscribeEvent(priority = EventPriority.HIGH)
        public void fogColored(EntityViewRenderEvent.FogColors event) {
            ClientFog.color(event);
        }

        @SubscribeEvent
        public void texturesStitched(TextureStitchEvent.Post event) {
            ModLoader.postEvent(new TextureAtlasStitchedEvent(event.map));
        }
    }

    /**
     * Pergunta a cada item quem o desenha, já com todos registrados. Precisa vir antes da primeira carga dos modelos,
     * porque é aqui que as peças soltas dos itens desenhados por código são pedidas.
     */
    public static void registerExtensions() {
        for (Object item : Item.itemRegistry) IClientItemExtensions.of((Item) item);
        ModLoader.postEvent(new RegisterClientExtensionsEvent());
    }

    /** Teclas e comandos, antes da preparação dos mods, como no jogo moderno. */
    static void register() {
        ModLoader.postEvent(new RegisterKeyMappingsEvent());
        ClientCommands.start(dispatcher -> NeoForge.EVENT_BUS.post(new RegisterClientCommandsEvent(dispatcher)));
        RegisterClientReloadListenersEvent listeners = new RegisterClientReloadListenersEvent();
        ModLoader.postEvent(listeners);
        reloadListeners = listeners.getListeners();
    }

    /** Os recursos já estão carregados, então cada um é avisado na hora, e de novo a cada recarga. */
    static void startReloading() {
        IReloadableResourceManager manager = (IReloadableResourceManager) Minecraft.getMinecraft()
            .getResourceManager();
        for (PreparableReloadListener listener : reloadListeners) manager.registerReloadListener(
            (IResourceManagerReloadListener) legacy -> listener.reload(new ClientResourceManager(legacy)));
        reloadListeners = List.of();
    }
}
