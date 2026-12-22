package com.akashic.modern.core;

import java.io.File;
import java.io.IOException;

import net.minecraft.block.Block;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.client.ModernClient;
import com.akashic.modern.client.assets.LegacyLang;
import com.akashic.modern.client.assets.ModernAssetPack;
import com.akashic.modern.client.assets.ModernSounds;
import com.akashic.modern.client.gui.GuiHooks;
import com.akashic.modern.compat.BackhandHands;
import com.akashic.modern.compat.nei.NeiTooltips;
import com.akashic.modern.compat.neostates.NeoStatesWater;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.internal.CommonModLoader;
import com.akashic.modern.neoforge.server.ServerLifecycleHooks;
import com.akashic.modern.neoforged.fml.ModScanner;
import com.akashic.modern.network.LayerNetwork;
import com.akashic.modern.server.ServerData;
import com.akashic.modern.world.inventory.MenuNetwork;
import com.akashic.modern.world.item.Hands;
import com.akashic.modern.world.item.CopperTools;
import com.akashic.modern.world.item.LegacyBuckets;
import com.akashic.modern.world.level.block.ModernBlock;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerAboutToStartEvent;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.event.FMLServerStoppingEvent;
import cpw.mods.fml.relauncher.Side;

/**
 * Ponto de entrada do mod no 1.7.10. Prepara a camada de compatibilidade, cria as classes com
 * {@code @Mod} do código convertido e registra o que elas declararam.
 */
@Mod(
    modid = "create",
    name = "Create",
    useMetadata = true,
    dependencies = "required-after:gtnhlib;required-after:endlessids;after:etfuturum;after:neostates;after:allthemodiumlegacy")
public class ModernMod {

    /** Blocos de amostra do mod de teste, usados quando o jar não traz o Create. */
    private static final String SAMPLE = "createdev.SampleEntry";

    private static final Logger LOGGER = LogManager.getLogger("Create");

    /** O Et Futurum junta os pedidos de sons e texturas nesta fase e baixa tudo na seguinte. */
    @Mod.EventHandler
    public void missingMappings(FMLMissingMappingsEvent event) {
        AbsentBlocks.remap(event);
    }

    @Mod.EventHandler
    public void construct(FMLConstructionEvent event) {
        if (event.getSide() != Side.CLIENT) return;
        ModernSounds.request();
        ModernAssetPack.request();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        try {
            load(event);
        } catch (Throwable e) {
            // O Log4j do 1.7.10 quebra ao descrever uma pilha com classes de coremod e esconderia o erro de verdade.
            e.printStackTrace();
            throw new IllegalStateException("O Create não carregou: " + e);
        }
    }

    private static void load(FMLPreInitializationEvent event) throws ReflectiveOperationException, IOException {
        boolean client = event.getSide() == Side.CLIENT;
        if (client) ModernClient.preInit();
        else LegacyLang.loadOnServer(new File("."));
        MenuNetwork.init();
        LegacyBuckets.install();
        CopperTools.install();
        if (ModernCore.hasNeoStates()) NeoStatesWater.install();
        LayerNetwork.init();
        if (Loader.isModLoaded("backhand")) Hands.install(new BackhandHands());
        AbsentBlocks.register();

        if (ModernMod.class.getResource("/com/simibubi/create/Create.class") == null) ((Runnable) Class.forName(SAMPLE)
            .getDeclaredConstructor()
            .newInstance()).run();
        String version = event.getModMetadata().version;
        CommonModLoader.begin(
            new ModScanner().declare("ponder", "Ponder", version)
                .declare("create", "Create", version),
            event.getAsmData());
        int blocks = 0;
        for (AbstractRegistrate<?> registrate : AbstractRegistrate.instances()) {
            registrate.registerAll();
            for (RegistryEntry<Block, Block> entry : registrate.getAll(Registries.BLOCK))
                if (entry.get() instanceof ModernBlock block) {
                    block.finishRegistration();
                    blocks++;
                }
        }
        LOGGER.info("{} blocos registrados", blocks);

        ServerData.begin();
        if (client) {
            ModernClient.registerItemRenderers();
            GuiHooks.init();
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        CommonModLoader.load();
    }

    @Mod.EventHandler
    public void complete(FMLLoadCompleteEvent event) {
        ServerData.load();
        CommonModLoader.complete();
        if (event.getSide() == Side.CLIENT && Loader.isModLoaded("NotEnoughItems")) NeiTooltips.init();
    }

    @Mod.EventHandler
    public void aboutToStart(FMLServerAboutToStartEvent event) {
        ServerLifecycleHooks.handleServerAboutToStart(event.getServer());
    }

    @Mod.EventHandler
    public void starting(FMLServerStartingEvent event) {
        ServerLifecycleHooks.handleServerStarting(event.getServer());
    }

    @Mod.EventHandler
    public void started(FMLServerStartedEvent event) {
        ServerLifecycleHooks.handleServerStarted(ServerLifecycleHooks.getCurrentServer());
    }

    @Mod.EventHandler
    public void stopping(FMLServerStoppingEvent event) {
        ServerLifecycleHooks.handleServerStopping(ServerLifecycleHooks.getCurrentServer());
    }

    @Mod.EventHandler
    public void stopped(FMLServerStoppedEvent event) {
        ServerLifecycleHooks.handleServerStopped(ServerLifecycleHooks.getCurrentServer());
    }
}
