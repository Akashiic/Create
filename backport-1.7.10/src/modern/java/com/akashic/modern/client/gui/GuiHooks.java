package com.akashic.modern.client.gui;

import net.minecraftforge.common.MinecraftForge;

import com.akashic.modern.client.gui.screens.ScreenHooks;
import com.akashic.modern.neoforge.client.event.RegisterGuiLayersEvent;
import com.akashic.modern.neoforge.client.event.RegisterItemDecorationsEvent;
import com.akashic.modern.neoforged.fml.ModLoader;

/** Liga ao cliente do 1.7.10 as partes do port que aparecem na tela. */
public final class GuiHooks {

    private GuiHooks() {}

    /** Chame uma vez no cliente, depois de criar os mods e registrar os itens. */
    public static void init() {
        MinecraftForge.EVENT_BUS.register(new HudLayers());
        MinecraftForge.EVENT_BUS.register(new ScreenHooks());
        ModLoader.postEvent(new RegisterGuiLayersEvent());
        ModLoader.postEvent(new RegisterItemDecorationsEvent());
    }
}
