package com.akashic.modern.world.item.crafting;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Flattening;

/** O cortador de pedra não existe no 1.7.10 e o do Et Futurum não traz receitas; a serra do Create usa as do jogo. */
final class VanillaStonecutting {

    private static final String TABLE = "/vanilla/stonecutting.txt";

    private VanillaStonecutting() {}

    /** Junta as receitas cujos dois blocos existem aqui. */
    static void addTo(List<RecipeHolder<?>> recipes) {
        try (InputStream in = VanillaStonecutting.class.getResourceAsStream(TABLE);
            BufferedReader lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            for (String line; (line = lines.readLine()) != null;) {
                if (line.startsWith("#")) continue;
                String[] words = line.split(" ");
                ItemStack input = Flattening.item(new ResourceLocation(words[0]));
                if (input == null || input.isEmpty()) continue;
                for (int i = 1; i < words.length; i++) add(recipes, words[0], input, words[i]);
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void add(List<RecipeHolder<?>> recipes, String from, ItemStack input, String text) {
        String[] named = text.split("=");
        String[] counted = named[0].split("\\*");
        ItemStack result = Flattening.item(new ResourceLocation(counted[0]));
        if (result == null || result.isEmpty()) return;
        result = result.copyWithCount(counted.length == 1 ? 1 : Integer.parseInt(counted[1]));
        String name = named.length == 1 ? counted[0] + "_from_" + from + "_stonecutting" : named[1];
        recipes.add(
            new RecipeHolder<>(
                new ResourceLocation(name),
                new StonecutterRecipe("", LegacyRecipes.exact(input), result)));
    }
}
