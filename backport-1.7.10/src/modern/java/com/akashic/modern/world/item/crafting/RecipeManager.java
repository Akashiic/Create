package com.akashic.modern.world.item.crafting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.akashic.modern.core.NonNullList;
import com.akashic.modern.world.item.ItemStacks;

/**
 * Receitas de todos os tipos. As dos arquivos ficam guardadas aqui; as que o 1.7.10 ou outro mod guardam em outra lista
 * são lidas de lá na hora, por uma {@link RecipeSource}, então o que um mod acrescenta ou tira também vale para as
 * máquinas. Há um só, igual nos dois lados.
 */
public final class RecipeManager {

    private static final RecipeManager INSTANCE = new RecipeManager();
    private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

    private final Map<RecipeType<?>, RecipeSource<?, ?>> sources = new ConcurrentHashMap<>();
    private volatile Map<RecipeType<?>, List<RecipeHolder<?>>> byType = Map.of();
    private volatile Map<ResourceLocation, RecipeHolder<?>> byName = Map.of();

    private RecipeManager() {}

    public static RecipeManager get() {
        return INSTANCE;
    }

    /** Chama {@code listener} sempre que as receitas e as tags acabam de ser carregadas. */
    public static void onReload(Runnable listener) {
        LISTENERS.add(listener);
    }

    /** Troca a lista guardada deste tipo por outra, que passa a responder por todas as receitas dele. */
    public <I extends RecipeInput, T extends Recipe<I>> void setSource(RecipeType<T> type, RecipeSource<I, T> source) {
        sources.put(type, source);
    }

    /** Troca as receitas dos arquivos e avisa quem depende delas. */
    public void replaceRecipes(Iterable<RecipeHolder<?>> recipes) {
        Map<RecipeType<?>, List<RecipeHolder<?>>> types = new LinkedHashMap<>();
        Map<ResourceLocation, RecipeHolder<?>> names = new LinkedHashMap<>();
        for (RecipeHolder<?> r : recipes) {
            if (names.put(r.id(), r) != null) throw new IllegalStateException("Receita repetida: " + r.id());
            types.computeIfAbsent(
                r.value()
                    .getType(),
                t -> new ArrayList<>())
                .add(r);
        }
        byType = types;
        byName = names;
        LISTENERS.forEach(Runnable::run);
    }

    @SuppressWarnings("unchecked")
    private <I extends RecipeInput, T extends Recipe<I>> RecipeSource<I, T> source(RecipeType<T> type) {
        RecipeSource<I, T> source = (RecipeSource<I, T>) sources.get(type);
        return source != null ? source : () -> own(type);
    }

    /** As que vieram dos arquivos do mod. */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public <T extends Recipe<?>> List<RecipeHolder<T>> own(RecipeType<T> type) {
        return (List) byType.getOrDefault(type, List.of());
    }

    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(RecipeType<T> type,
        I input, World level) {
        return input.isEmpty() ? Optional.empty() : this.<I, T>source(type)
            .find(input, level);
    }

    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(RecipeType<T> type,
        I input, World level, ResourceLocation last) {
        return getRecipeFor(type, input, level, last == null ? null : byKeyTyped(type, last));
    }

    /** @param last receita que serviu da última vez, testada antes das outras; pode ser {@code null} */
    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(RecipeType<T> type,
        I input, World level, RecipeHolder<T> last) {
        if (input.isEmpty()) return Optional.empty();
        return last != null && last.value()
            .matches(input, level) ? Optional.of(last) : getRecipeFor(type, input, level);
    }

    public <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> getAllRecipesFor(RecipeType<T> type) {
        return List.copyOf(
            this.<I, T>source(type)
                .all());
    }

    public <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> getRecipesFor(RecipeType<T> type, I input,
        World level) {
        List<RecipeHolder<T>> found = new ArrayList<>();
        for (RecipeHolder<T> r : this.<I, T>source(type)
            .all()) if (r.value()
                .matches(input, level)) found.add(r);
        return found;
    }

    public <I extends RecipeInput, T extends Recipe<I>> NonNullList<ItemStack> getRemainingItemsFor(RecipeType<T> type,
        I input, World level) {
        Optional<RecipeHolder<T>> found = getRecipeFor(type, input, level);
        if (found.isPresent()) return found.get()
            .value()
            .getRemainingItems(input);
        NonNullList<ItemStack> same = NonNullList.withSize(input.size(), ItemStacks.EMPTY);
        for (int i = 0; i < same.size(); i++) same.set(i, input.getItem(i));
        return same;
    }

    public Optional<RecipeHolder<?>> byKey(ResourceLocation name) {
        RecipeHolder<?> own = byName.get(name);
        // Se outra lista responde pelo tipo, um mod pode ter tirado a receita de lá.
        if (own != null && !sources.containsKey(
            own.value()
                .getType())) return Optional.of(own);
        for (RecipeSource<?, ?> source : sources.values()) {
            Optional<? extends RecipeHolder<?>> found = source.byName(name);
            if (found.isPresent()) return Optional.of(found.get());
        }
        return Optional.empty();
    }

    @SuppressWarnings("unchecked")
    private <T extends Recipe<?>> RecipeHolder<T> byKeyTyped(RecipeType<T> type, ResourceLocation name) {
        RecipeHolder<?> found = byKey(name).orElse(null);
        return found != null && found.value()
            .getType() == type ? (RecipeHolder<T>) found : null;
    }

    public Collection<RecipeHolder<?>> getRecipes() {
        List<RecipeHolder<?>> all = new ArrayList<>();
        sources.values()
            .forEach(s -> all.addAll(s.all()));
        byType.forEach((type, list) -> { if (!sources.containsKey(type)) all.addAll(list); });
        return all;
    }

    public Stream<ResourceLocation> getRecipeIds() {
        return getRecipes().stream()
            .map(RecipeHolder::id);
    }
}
