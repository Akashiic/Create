package com.akashic.modern.world.item.crafting;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.neoforge.common.conditions.ICondition;
import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.DataFiles.DataFile;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

/** Lê as receitas de {@code data/<domínio>/recipe/<nome>.json} e as entrega ao {@link RecipeManager}. */
public final class RecipeLoader {

    private static final Logger LOGGER = LogManager.getLogger("Create");

    /** Quantos nomes o log mostra de cada problema; todos aparecem no log detalhado. */
    private static final int SHOWN = 5;

    private RecipeLoader() {}

    /** As tags já têm de estar lidas, porque há receitas que só valem se uma tag tem algo. */
    public static void load() {
        RecipeSerializer.init();
        List<RecipeHolder<?>> loaded = new ArrayList<>();
        Map<String, List<ResourceLocation>> problems = new TreeMap<>();
        int unmet = 0;
        for (DataFile file : DataFiles.top("recipe")) {
            DataResult<Boolean> wanted = ICondition.matches(file.json(), ICondition.IContext.EMPTY);
            if (wanted.result()
                .isPresent() && !wanted.result()
                    .get()) {
                unmet++;
                continue;
            }
            DataResult<Recipe<?>> read = wanted.flatMap(yes -> Recipe.CODEC.parse(JsonOps.INSTANCE, file.json()));
            read.result()
                .ifPresent(recipe -> loaded.add(new RecipeHolder<>(file.name(), recipe)));
            read.error()
                .ifPresent(
                    e -> problems.computeIfAbsent(e.message(), k -> new ArrayList<>())
                        .add(file.name()));
        }
        LOGGER.info(
            "{} receitas lidas; {} são de mods que não estão instalados e {} usam algo que não existe aqui",
            loaded.size(),
            unmet,
            problems.values()
                .stream()
                .mapToInt(List::size)
                .sum());
        problems.forEach((problem, names) -> {
            LOGGER.info(
                "  {}: {}{}",
                problem,
                names.subList(0, Math.min(SHOWN, names.size())),
                names.size() > SHOWN ? " e mais " + (names.size() - SHOWN) : "");
            LOGGER.debug("  {}: {}", problem, names);
        });
        LegacyRecipes.install(loaded);
        RecipeManager.get()
            .replaceRecipes(loaded);
    }
}
