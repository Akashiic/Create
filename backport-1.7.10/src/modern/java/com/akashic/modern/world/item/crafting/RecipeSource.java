package com.akashic.modern.world.item.crafting;

import java.util.List;
import java.util.Optional;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/** De onde saem as receitas de um tipo. As da bancada e da fornalha, por exemplo, são as listas do 1.7.10. */
public interface RecipeSource<I extends RecipeInput, T extends Recipe<I>> {

    /** Todas, na ordem em que são testadas. A lista pode mudar entre uma chamada e outra. */
    List<RecipeHolder<T>> all();

    default Optional<RecipeHolder<T>> byName(ResourceLocation name) {
        for (RecipeHolder<T> r : all()) if (r.id()
            .equals(name)) return Optional.of(r);
        return Optional.empty();
    }

    default Optional<RecipeHolder<T>> find(I input, World level) {
        for (RecipeHolder<T> r : all()) if (r.value()
            .matches(input, level)) return Optional.of(r);
        return Optional.empty();
    }
}
