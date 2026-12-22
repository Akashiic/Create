package com.akashic.modern.neoforged.fml;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import com.akashic.modern.neoforged.neoforgespi.language.IModInfo;
import com.akashic.modern.neoforged.neoforgespi.language.ModInfo;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.LoaderState;

/**
 * Todos os mods do jogo: os que rodam na camada moderna, que têm barramento, e os do 1.7.10. Quando os dois têm o mesmo
 * nome, como o próprio Create, vale o da camada.
 */
public final class ModList {

    private static final ModList INSTANCE = new ModList();

    private final Map<String, ModContainer> modern = new LinkedHashMap<>();
    private Map<String, ModContainer> all;

    private ModList() {}

    public static ModList get() {
        return INSTANCE;
    }

    synchronized void add(ModContainer container) {
        if (modern.putIfAbsent(container.getModId(), container) != null)
            throw new IllegalStateException("Mod repetido: " + container.getModId());
        all = null;
    }

    /** Mods com barramento, na ordem em que foram carregados. */
    synchronized List<ModContainer> modern() {
        return List.copyOf(modern.values());
    }

    private synchronized Map<String, ModContainer> all() {
        if (all != null) return all;
        Map<String, ModContainer> found = new LinkedHashMap<>();
        String version = Loader.instance()
            .getMCVersionString();
        found.put(
            "minecraft",
            ModContainer.legacy(new ModInfo("minecraft", "Minecraft", "", version.replace("Minecraft ", ""))));
        found.putAll(modern);
        for (cpw.mods.fml.common.ModContainer mod : Loader.instance()
            .getActiveModList())
            found.computeIfAbsent(mod.getModId(), id -> ModContainer.legacy(describe(mod)));
        // Antes disso o FML ainda não decidiu quais mods ficam.
        if (Loader.instance()
            .hasReachedState(LoaderState.PREINITIALIZATION)) all = found;
        return found;
    }

    /** O que o mod do 1.7.10 declarou no mcmod.info ou na anotação dele. */
    static IModInfo describe(cpw.mods.fml.common.ModContainer mod) {
        String description = mod.getMetadata() == null ? "" : mod.getMetadata().description;
        return new ModInfo(mod.getModId(), mod.getName(), description, mod.getDisplayVersion());
    }

    public Optional<? extends ModContainer> getModContainerById(String modId) {
        return Optional.ofNullable(all().get(modId));
    }

    public boolean isLoaded(String modId) {
        return all().containsKey(modId);
    }

    public int size() {
        return all().size();
    }

    public List<IModInfo> getMods() {
        List<IModInfo> infos = new ArrayList<>();
        for (ModContainer mod : all().values()) infos.add(mod.getModInfo());
        return infos;
    }

    public List<ModContainer> getSortedMods() {
        return List.copyOf(all().values());
    }

    public void forEachModContainer(BiConsumer<String, ModContainer> action) {
        all().forEach(action);
    }

    public void forEachModInOrder(Consumer<ModContainer> action) {
        all().values()
            .forEach(action);
    }

    public <T> Stream<T> applyForEachModContainer(Function<ModContainer, T> function) {
        return all().values()
            .stream()
            .map(function);
    }
}
