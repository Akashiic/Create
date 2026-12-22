package com.akashic.modern.client.model;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

/** Traduz nomes de modelos e texturas do jogo moderno para os do 1.7.10. */
public final class ModelIds {

    // Só o que mudou de nome. O resto da pasta "block/" tem o mesmo nome no 1.7.10 ou na Et Futurum Requiem.
    private static final Map<String, String> VANILLA_TEXTURES = Map.ofEntries(
        Map.entry("acacia_planks", "planks_acacia"),
        Map.entry("birch_planks", "planks_birch"),
        Map.entry("dark_oak_planks", "planks_big_oak"),
        Map.entry("jungle_planks", "planks_jungle"),
        Map.entry("oak_planks", "planks_oak"),
        Map.entry("spruce_planks", "planks_spruce"),
        Map.entry("oak_log", "log_oak"),
        Map.entry("oak_log_top", "log_oak_top"),
        Map.entry("dark_oak_log", "log_big_oak"),
        Map.entry("dark_oak_log_top", "log_big_oak_top"),
        Map.entry("spruce_log", "log_spruce"),
        Map.entry("spruce_log_top", "log_spruce_top"),
        Map.entry("activator_rail", "rail_activator"),
        Map.entry("activator_rail_on", "rail_activator_powered"),
        Map.entry("detector_rail", "rail_detector"),
        Map.entry("detector_rail_on", "rail_detector_powered"),
        Map.entry("powered_rail", "rail_golden"),
        Map.entry("powered_rail_on", "rail_golden_powered"),
        Map.entry("rail", "rail_normal"),
        Map.entry("anvil", "anvil_base"),
        Map.entry("black_stained_glass", "glass_black"),
        Map.entry("light_blue_stained_glass", "glass_light_blue"),
        Map.entry("white_stained_glass", "glass_white"),
        Map.entry("piston_top", "piston_top_normal"),
        Map.entry("redstone_torch", "redstone_torch_on"),
        Map.entry("smooth_stone", "stone_slab_top"),
        Map.entry("smooth_stone_slab_side", "stone_slab_side"));

    /** As mais parecidas do 1.7.10, para quando o jar do jogo moderno não pôde ser baixado. */
    private static final Map<String, String> SUBSTITUTES = Map
        .of("campfire_fire", "fire_layer_0", "soul_campfire_fire", "soul_fire_0");

    /** O que {@link #sprite} já respondeu, até a próxima recarga de recursos. */
    private static final Map<String, String> SPRITES = new ConcurrentHashMap<>();

    /** Domínio dos modelos e texturas do jogo moderno que o 1.7.10 não tem. */
    public static final String MODERN = "modern";

    private ModelIds() {}

    /** Põe o domínio "minecraft" quando não há um. */
    public static String normalize(String id) {
        return id.indexOf(':') < 0 ? "minecraft:" + id : id;
    }

    /**
     * Nome da textura no atlas de blocos do 1.7.10. Vale a do 1.7.10 ou a do Et Futurum, que os pacotes do jogador
     * trocam; a do jogo moderno, no domínio {@link #MODERN}, entra quando nenhum dos dois a tem.
     */
    public static String sprite(String texture) {
        String id = normalize(texture);
        return id.startsWith("minecraft:") ? SPRITES.computeIfAbsent(id.substring("minecraft:".length()), ModelIds::find)
            : id;
    }

    private static String find(String path) {
        String name = path.startsWith("block/") ? path.substring("block/".length()) : path;
        String old = VANILLA_TEXTURES.getOrDefault(name, name);
        if (exists("minecraft", old)) return old;
        if (exists(MODERN, path)) return MODERN + ":" + path;
        return SUBSTITUTES.getOrDefault(name, old);
    }

    private static boolean exists(String domain, String sprite) {
        try (InputStream in = Minecraft.getMinecraft()
            .getResourceManager()
            .getResource(new ResourceLocation(domain, "textures/blocks/" + sprite + ".png"))
            .getInputStream()) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /** Chame quando os pacotes de recursos mudarem. */
    static void reload() {
        SPRITES.clear();
    }
}
