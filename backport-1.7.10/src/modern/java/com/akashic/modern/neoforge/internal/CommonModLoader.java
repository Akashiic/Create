package com.akashic.modern.neoforge.internal;

import java.util.List;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.capabilities.CapabilityHooks;
import com.akashic.modern.neoforge.client.event.EntityRenderersEvent;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.AddReloadListenerEvent;
import com.akashic.modern.neoforge.event.TagsUpdatedEvent;
import com.akashic.modern.neoforge.event.entity.EntityAttributeCreationEvent;
import com.akashic.modern.neoforge.network.ConfigSync;
import com.akashic.modern.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.akashic.modern.neoforge.registries.DataPackRegistries;
import com.akashic.modern.neoforge.registries.NewRegistryEvent;
import com.akashic.modern.neoforge.registries.RegisterEvent;
import com.akashic.modern.neoforge.registries.RegistryHooks;
import com.akashic.modern.neoforge.registries.datamaps.DataMaps;
import com.akashic.modern.neoforged.fml.ModLoader;
import com.akashic.modern.neoforged.fml.ModScanner;
import com.akashic.modern.neoforged.fml.config.ConfigTracker;
import com.akashic.modern.neoforged.fml.config.ModConfig;
import com.akashic.modern.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import com.akashic.modern.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import com.akashic.modern.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import com.akashic.modern.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import com.akashic.modern.neoforged.fml.loading.FMLLoader;
import com.akashic.modern.neoforged.fml.loading.FMLPaths;
import com.akashic.modern.server.packs.resources.DataResourceManager;
import com.akashic.modern.server.packs.resources.PreparableReloadListener;
import com.akashic.modern.server.packs.resources.ResourceManager;
import com.akashic.modern.world.inventory.MenuType;
import com.akashic.modern.world.item.alchemy.Potions;
import com.akashic.modern.world.item.crafting.RecipeManager;
import com.akashic.modern.world.item.crafting.RecipeSerializer;
import com.akashic.modern.world.item.crafting.RecipeType;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.discovery.ASMDataTable;

/**
 * Etapas do carregamento do jogo moderno, na ordem dele. Quem as chama é o ponto de entrada do mod no 1.7.10:
 * {@link #begin} no preInit, {@link #load} no init e {@link #complete} no fim do carregamento.
 */
public final class CommonModLoader {

    private CommonModLoader() {}

    /** Cria os mods e registra tudo. No 1.7.10 blocos e itens têm de ser registrados no preInit. */
    public static void begin(ModScanner scanner, ASMDataTable table) {
        registerVanilla();
        ForgeBridge.init();
        scanner.construct(table);
        register();
    }

    /**
     * As classes que põem nos registros o que já vem no jogo moderno só fariam isso quando alguém as usasse, e quem procura
     * um objeto pelo nome, como ao ler um pacote ou um arquivo, não as usa.
     */
    private static void registerVanilla() {
        try {
            for (Class<?> list : List.of(
                DataComponents.class,
                ParticleTypes.class,
                RecipeType.class,
                RecipeSerializer.class,
                MenuType.class,
                Potions.class)) Class.forName(list.getName(), true, list.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Dispara os eventos de registro, para quem cria os mods por conta própria. */
    public static void register() {
        ModLoader.postEvent(new NewRegistryEvent());
        DataPackRegistries.init();
        for (ResourceLocation name : RegistrationOrder.names()) {
            Registry<?> registry = BuiltInRegistries.REGISTRY.get(name);
            ModLoader.postEvent(new RegisterEvent(registry.key(), registry));
        }
        RegistryHooks.bake();
        ModLoader.postEvent(new EntityAttributeCreationEvent());
    }

    /** Lê a configuração e prepara os mods, já com os blocos e itens dos outros mods registrados. */
    public static void load() {
        boolean client = FMLLoader.getDist()
            .isClient();
        if (client) ConfigTracker.INSTANCE.loadConfigs(ModConfig.Type.CLIENT, FMLPaths.CONFIGDIR.get());
        ConfigTracker.INSTANCE.loadConfigs(ModConfig.Type.COMMON, FMLPaths.CONFIGDIR.get());
        if (client) ClientBridge.register();
        PayloadChannel.open();
        ModLoader.dispatchParallelEvent("preparação comum", FMLCommonSetupEvent::new);
        if (client) {
            ClientEvents.registerRenderers();
            ModLoader.dispatchParallelEvent("preparação do cliente", FMLClientSetupEvent::new);
        } else ModLoader.dispatchParallelEvent("preparação do servidor", FMLDedicatedServerSetupEvent::new);
        CapabilityHooks.init();
        DataMaps.init();
        registerPayloads();
        RecipeManager.onReload(CommonModLoader::dataLoaded);
    }

    private static void registerPayloads() {
        RegisterPayloadHandlersEvent event = new RegisterPayloadHandlersEvent();
        ConfigSync.registerPayload(event);
        EntityClicks.registerPayload(event);
        ModLoader.postEvent(event);
        ConfigSync.init();
        FMLCommonHandler.instance()
            .bus()
            .register(new ConfigSync.Listener());
    }

    /** As tags, as tabelas e as receitas acabaram de ser lidas. */
    private static void dataLoaded() {
        ResourceManager data = new DataResourceManager();
        for (PreparableReloadListener listener : NeoForge.EVENT_BUS.post(new AddReloadListenerEvent())
            .getListeners()) listener.reload(data);
        NeoForge.EVENT_BUS.post(new TagsUpdatedEvent(TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD, false));
    }

    /** Fica separada para o servidor nunca carregar classes do cliente. */
    private static final class ClientEvents {

        static void registerRenderers() {
            ModLoader.postEvent(new EntityRenderersEvent.RegisterRenderers());
        }
    }

    public static void complete() {
        if (FMLLoader.getDist()
            .isClient()) ClientBridge.startReloading();
        ModLoader.dispatchParallelEvent("fim do carregamento", FMLLoadCompleteEvent::new);
    }
}
