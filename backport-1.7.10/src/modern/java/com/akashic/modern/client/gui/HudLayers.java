package com.akashic.modern.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;

import com.akashic.modern.client.DeltaTracker;
import com.akashic.modern.neoforge.client.event.RenderGuiLayerEvent;
import com.akashic.modern.neoforge.client.gui.VanillaGuiLayers;
import com.akashic.modern.neoforge.common.NeoForge;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * As camadas que os mods do port põem no HUD. Cada uma é desenhada logo depois da parte do 1.7.10 a que está presa, ou
 * na parte seguinte quando o jogo pula aquela: no modo criativo não há barra de ar, mas a camada presa a ela tem de sair.
 */
public final class HudLayers {

    /** A ordem em que o Forge do 1.7.10 desenha o HUD. */
    private static final List<ElementType> ORDER = List.of(
        ElementType.HELMET,
        ElementType.PORTAL,
        ElementType.CROSSHAIRS,
        ElementType.BOSSHEALTH,
        ElementType.HEALTH,
        ElementType.ARMOR,
        ElementType.FOOD,
        ElementType.HEALTHMOUNT,
        ElementType.AIR,
        ElementType.HOTBAR,
        ElementType.JUMPBAR,
        ElementType.EXPERIENCE,
        ElementType.DEBUG,
        ElementType.TEXT,
        ElementType.CHAT,
        ElementType.PLAYER_LIST,
        ElementType.ALL);

    private static final Map<ResourceLocation, ElementType> VANILLA = Map.ofEntries(
        Map.entry(VanillaGuiLayers.CAMERA_OVERLAYS, ElementType.PORTAL),
        Map.entry(VanillaGuiLayers.CROSSHAIR, ElementType.CROSSHAIRS),
        Map.entry(VanillaGuiLayers.BOSS_OVERLAY, ElementType.BOSSHEALTH),
        Map.entry(VanillaGuiLayers.PLAYER_HEALTH, ElementType.HEALTH),
        Map.entry(VanillaGuiLayers.ARMOR_LEVEL, ElementType.ARMOR),
        Map.entry(VanillaGuiLayers.FOOD_LEVEL, ElementType.FOOD),
        Map.entry(VanillaGuiLayers.VEHICLE_HEALTH, ElementType.HEALTHMOUNT),
        Map.entry(VanillaGuiLayers.AIR_LEVEL, ElementType.AIR),
        Map.entry(VanillaGuiLayers.HOTBAR, ElementType.HOTBAR),
        Map.entry(VanillaGuiLayers.JUMP_METER, ElementType.JUMPBAR),
        Map.entry(VanillaGuiLayers.EXPERIENCE_BAR, ElementType.EXPERIENCE),
        Map.entry(VanillaGuiLayers.EXPERIENCE_LEVEL, ElementType.EXPERIENCE),
        Map.entry(VanillaGuiLayers.CHAT, ElementType.CHAT),
        Map.entry(VanillaGuiLayers.TAB_LIST, ElementType.PLAYER_LIST));

    private static final List<Entry> LAYERS = new ArrayList<>();
    static {
        // Só a mira avisa os mods; ninguém no port escuta as outras partes do 1.7.10.
        LAYERS.add(new Entry(VanillaGuiLayers.CROSSHAIR, ElementType.CROSSHAIRS, null));
        LAYERS.add(new Entry(VanillaGuiLayers.TITLE, ElementType.TEXT, Titles.INSTANCE::render));
    }

    /** A próxima camada a sair neste quadro. */
    private int next;

    private record Entry(ResourceLocation id, ElementType anchor, LayeredDraw.Layer layer) {}

    HudLayers() {}

    public static void registerAbove(ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
        for (int i = 0; i < LAYERS.size(); i++) {
            if (!LAYERS.get(i).id.equals(other)) continue;
            LAYERS.add(i + 1, new Entry(id, LAYERS.get(i).anchor, layer));
            return;
        }
        ElementType anchor = VANILLA.get(other);
        if (anchor == null) throw new IllegalArgumentException("Camada do HUD desconhecida: " + other);
        int at = 0;
        while (at < LAYERS.size() && ORDER.indexOf(LAYERS.get(at).anchor) < ORDER.indexOf(anchor)) at++;
        LAYERS.add(at, new Entry(id, anchor, layer));
    }

    public static void registerAboveAll(ResourceLocation id, LayeredDraw.Layer layer) {
        LAYERS.add(new Entry(id, ElementType.ALL, layer));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void beforeElement(RenderGameOverlayEvent.Pre event) {
        if (event.type == ElementType.ALL) next = 0;
        else renderUpTo(ORDER.indexOf(event.type) - 1);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void afterElement(RenderGameOverlayEvent.Post event) {
        renderUpTo(ORDER.indexOf(event.type));
    }

    /** Desenha o que falta até a posição dada, inclusive. */
    private void renderUpTo(int position) {
        if (next >= LAYERS.size() || ORDER.indexOf(LAYERS.get(next).anchor) > position) return;
        DeltaTracker delta = Minecraft.getMinecraft()
            .getTimer();
        GuiGraphics graphics = GuiFrame.begin();
        try {
            while (next < LAYERS.size() && ORDER.indexOf(LAYERS.get(next).anchor) <= position) {
                Entry entry = LAYERS.get(next);
                graphics.pose()
                    .pushPose();
                graphics.pose()
                    .translate(0, 0, LayeredDraw.Z_SEPARATION * next);
                next++;
                render(entry, graphics, delta);
                graphics.pose()
                    .popPose();
            }
        } finally {
            GuiFrame.end();
        }
    }

    private static void render(Entry entry, GuiGraphics graphics, DeltaTracker delta) {
        if (entry.layer != null) {
            RenderGuiLayerEvent.Pre before = new RenderGuiLayerEvent.Pre(graphics, delta, entry.id, entry.layer);
            NeoForge.EVENT_BUS.post(before);
            if (before.isCanceled()) return;
            entry.layer.render(graphics, delta);
            graphics.flush();
            GuiFrame.resetState();
        }
        NeoForge.EVENT_BUS.post(new RenderGuiLayerEvent.Post(graphics, delta, entry.id, entry.layer));
        graphics.flush();
        GuiFrame.resetState();
    }
}
