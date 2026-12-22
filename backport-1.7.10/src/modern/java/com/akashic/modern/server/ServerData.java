package com.akashic.modern.server;

import com.akashic.modern.neoforge.event.AddPackFindersEvent;
import com.akashic.modern.neoforge.registries.DataPackRegistryLoader;
import com.akashic.modern.neoforge.registries.datamaps.DataMapLoader;
import com.akashic.modern.neoforged.fml.ModLoader;
import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.PackType;
import com.akashic.modern.tags.OreTags;
import com.akashic.modern.tags.TagLoader;
import com.akashic.modern.world.item.CreativeModeTabs;
import com.akashic.modern.world.item.crafting.RecipeLoader;
import com.akashic.modern.world.level.storage.loot.LootLoader;

/**
 * Lê os arquivos de dados, na ordem do jogo moderno. Lá isso acontece ao abrir cada mundo e com {@code /reload}; aqui,
 * uma vez ao carregar o jogo, porque as receitas e o dicionário de minérios do 1.7.10 também são de antes do mundo.
 */
public final class ServerData {

    private ServerData() {}

    /** No fim do preInit: os itens do Create já existem, e os outros mods ainda não leram o dicionário de minérios. */
    public static void begin() {
        TagLoader.registerOres();
    }

    /** No fim do carregamento, com tudo o que os outros mods registraram. */
    public static void load() {
        ModLoader.postEvent(
            new AddPackFindersEvent(PackType.SERVER_DATA, source -> source.loadPacks(DataFiles::add)));
        OreTags.init();
        DataPackRegistryLoader.load();
        TagLoader.load();
        DataMapLoader.load();
        RecipeLoader.load();
        LootLoader.load();
        CreativeModeTabs.rebuild();
    }
}
