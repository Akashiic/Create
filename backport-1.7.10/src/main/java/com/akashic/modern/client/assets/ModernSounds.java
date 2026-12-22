package com.akashic.modern.client.assets;

import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.apache.logging.log4j.LogManager;

import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;

/**
 * Pede ao Et Futurum os sons do jogo moderno que o Create toca. Ele já baixa os que usa direto da Mojang, na primeira
 * vez que o jogo abre, e aceita pedidos de outros mods. Sem ele, ou sem internet, tocam os do 1.7.10.
 */
public final class ModernSounds {

    static final String DOWNLOADER = "makamys.mclib.ext.assetdirector.";
    private static final String DEFAULT_VERSION = "1.21.10";

    /** Blocos do jogo moderno cujos sons os blocos do Create usam. */
    private static final List<String> BLOCKS = List
        .of(
            "netherite_block",
            "copper",
            "deepslate",
            "calcite",
            "tuff",
            "dripstone_block",
            "scaffolding",
            "chiseled_bookshelf",
            "amethyst_block");
    private static final List<String> BLOCK_ACTIONS = List.of("break", "step", "place", "hit", "fall");

    private ModernSounds() {}

    /** Chame na construção dos mods, no cliente. */
    public static void request() {
        try {
            Class<?> list = Class.forName(DOWNLOADER + "ADConfig");
            Object wanted = list.getDeclaredConstructor()
                .newInstance();
            Method add = list.getMethod("addSoundEvent", String.class, String.class, String.class);
            String version = version();
            for (String name : names()) add.invoke(wanted, version, name, category(name));
            Class.forName(DOWNLOADER + "AssetDirectorAPI")
                .getMethod("register", list)
                .invoke(null, wanted);
        } catch (ClassNotFoundException e) {
            LogManager.getLogger("Create")
                .info("Sem o Et Futurum, os sons do jogo moderno são trocados pelos do 1.7.10");
        } catch (ReflectiveOperationException e) {
            LogManager.getLogger("Create")
                .warn("Não deu para pedir os sons do jogo moderno: {}", e.toString());
        }
    }

    /** A versão de que o Et Futurum já baixa sons, para não buscar o índice de outra. */
    private static String version() {
        try {
            String domain = (String) Class.forName("ganymedes01.etfuturum.lib.Reference")
                .getField("MCAssetVer")
                .get(null);
            return domain.substring(domain.indexOf('_') + 1);
        } catch (ReflectiveOperationException e) {
            return DEFAULT_VERSION;
        }
    }

    /** O controle de volume de quem toca o som pelo nome, sem dizer a categoria, como os blocos do 1.7.10 fazem. */
    private static String category(String name) {
        if (name.startsWith("block.")) return "block";
        if (name.startsWith("item.") || name.startsWith("entity.player.")) return "player";
        return name.startsWith("entity.") ? "neutral" : "master";
    }

    private static Set<String> names() {
        Set<String> names = new LinkedHashSet<>();
        for (SoundEvent sound : SoundEvents.all()) names.add(
            sound.location()
                .getResourcePath());
        for (String block : BLOCKS) for (String action : BLOCK_ACTIONS) names.add("block." + block + "." + action);
        return names;
    }
}
