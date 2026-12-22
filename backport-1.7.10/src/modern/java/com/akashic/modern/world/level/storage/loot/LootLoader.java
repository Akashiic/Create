package com.akashic.modern.world.level.storage.loot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.common.conditions.ICondition;
import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.DataFiles.DataFile;
import com.akashic.modern.world.level.block.BlockLoot;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

/** Lê as tabelas de {@code data/<domínio>/loot_table/<nome>.json} e passa a usá-las nos blocos. */
public final class LootLoader {

    private static final Logger LOGGER = LogManager.getLogger("Create");

    /** Quantos problemas o log mostra; todos aparecem no log detalhado. */
    private static final int SHOWN = 5;

    /** O que o bloco solta quando não tem tabela. */
    private static final BlockLoot SELF = BlockLoot.get();
    private static volatile Map<ResourceLocation, LootTable> tables = Map.of();

    private LootLoader() {}

    /** Os itens, os encantamentos e as tags já têm de existir. */
    public static void load() {
        Map<ResourceLocation, LootTable> loaded = new HashMap<>();
        Map<String, List<ResourceLocation>> problems = new TreeMap<>();
        for (DataFile file : DataFiles.top("loot_table")) {
            DataResult<Boolean> wanted = ICondition.matches(file.json(), ICondition.IContext.EMPTY);
            if (wanted.result()
                .filter(yes -> !yes)
                .isPresent()) continue;
            DataResult<LootTable> read = wanted.flatMap(yes -> LootTable.CODEC.parse(JsonOps.INSTANCE, file.json()));
            read.result()
                .ifPresent(table -> loaded.put(file.name(), table));
            read.error()
                .ifPresent(
                    e -> problems.computeIfAbsent(e.message(), k -> new ArrayList<>())
                        .add(file.name()));
        }
        tables = Map.copyOf(loaded);
        LOGGER.info(
            "{} tabelas de saque lidas; {} usam algo que não existe aqui",
            loaded.size(),
            problems.values()
                .stream()
                .mapToInt(List::size)
                .sum());
        problems.forEach((problem, names) -> LOGGER.debug("  {}: {}", problem, names));
        problems.entrySet()
            .stream()
            .limit(SHOWN)
            .forEach(e -> LOGGER.info("  {}: {}", e.getKey(), e.getValue()));
        // Um bloco sem tabela solta a si mesmo. Os do Create sem tabela já dizem que não soltam nada.
        BlockLoot.install((block, state, params) -> {
            LootTable table = get(blockTable(BuiltInRegistries.BLOCK.getKey(block)));
            return table == null ? SELF.roll(block, state, params) : table.getRandomItems(params.create());
        });
    }

    /** @return {@code null} se não há tabela com esse nome */
    public static LootTable get(ResourceLocation name) {
        return tables.get(name);
    }

    public static Map<ResourceLocation, LootTable> all() {
        return tables;
    }

    /** Nome da tabela do que um bloco solta. */
    public static ResourceLocation blockTable(ResourceLocation block) {
        return new ResourceLocation(block.getResourceDomain(), "blocks/" + block.getResourcePath());
    }
}
