package com.akashic.modern.world.item.crafting;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.akashic.modern.core.NonNullList;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Desenho de uma receita com forma, sem as bordas vazias. */
public final class ShapedRecipePattern {

    private static int maxWidth = 3;
    private static int maxHeight = 3;

    public static final MapCodec<ShapedRecipePattern> MAP_CODEC = Data.MAP_CODEC.flatXmap(
        ShapedRecipePattern::unpack,
        p -> p.data.map(DataResult::success)
            .orElseGet(() -> DataResult.error(() -> "Este desenho não veio de um arquivo")));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShapedRecipePattern> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT,
        ShapedRecipePattern::width,
        ByteBufCodecs.VAR_INT,
        ShapedRecipePattern::height,
        Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()),
        ShapedRecipePattern::ingredients,
        (w, h, list) -> new ShapedRecipePattern(w, h, copy(list), Optional.empty()));

    private final int width;
    private final int height;
    private final NonNullList<Ingredient> ingredients;
    private final Optional<Data> data;
    private final int ingredientCount;
    private final boolean symmetrical;

    public ShapedRecipePattern(int width, int height, NonNullList<Ingredient> ingredients, Optional<Data> data) {
        this.width = width;
        this.height = height;
        this.ingredients = ingredients;
        this.data = data;
        int count = 0;
        for (Ingredient i : ingredients) if (!i.isEmpty()) count++;
        ingredientCount = count;
        boolean same = true;
        for (int y = 0; y < height; y++) for (int x = 0; x < width / 2; x++) if (!ingredients.get(x + y * width)
            .equals(ingredients.get(width - 1 - x + y * width))) same = false;
        symmetrical = same;
    }

    /** Aumenta o maior desenho aceito nos arquivos. Nunca diminui. */
    public static void setCraftingSize(int width, int height) {
        if (maxWidth < width) maxWidth = width;
        if (maxHeight < height) maxHeight = height;
    }

    public static int getMaxWidth() {
        return maxWidth;
    }

    public static int getMaxHeight() {
        return maxHeight;
    }

    public static ShapedRecipePattern of(Map<Character, Ingredient> key, String... pattern) {
        return of(key, List.of(pattern));
    }

    public static ShapedRecipePattern of(Map<Character, Ingredient> key, List<String> pattern) {
        return unpack(new Data(key, pattern)).getOrThrow();
    }

    private static NonNullList<Ingredient> copy(List<Ingredient> list) {
        NonNullList<Ingredient> copy = NonNullList.withSize(list.size(), Ingredient.EMPTY);
        for (int i = 0; i < list.size(); i++) copy.set(i, list.get(i));
        return copy;
    }

    private static DataResult<ShapedRecipePattern> unpack(Data data) {
        String[] rows = shrink(data.pattern);
        int width = rows.length == 0 ? 0 : rows[0].length();
        NonNullList<Ingredient> found = NonNullList.withSize(width * rows.length, Ingredient.EMPTY);
        Set<Character> unused = new HashSet<>(data.key.keySet());
        for (int y = 0; y < rows.length; y++) for (int x = 0; x < width; x++) {
            char symbol = rows[y].charAt(x);
            if (symbol == ' ') continue;
            Ingredient ingredient = data.key.get(symbol);
            if (ingredient == null) return DataResult.error(() -> "O desenho usa '" + symbol + "', que não está na legenda");
            unused.remove(symbol);
            found.set(x + y * width, ingredient);
        }
        if (!unused.isEmpty()) return DataResult.error(() -> "A legenda tem símbolos que o desenho não usa: " + unused);
        return DataResult.success(new ShapedRecipePattern(width, rows.length, found, Optional.of(data)));
    }

    private static String[] shrink(List<String> rows) {
        int left = Integer.MAX_VALUE;
        int right = -1;
        int top = -1;
        int bottom = -1;
        for (int y = 0; y < rows.size(); y++) for (int x = 0; x < rows.get(y)
            .length(); x++) {
            if (rows.get(y)
                .charAt(x) == ' ') continue;
            left = Math.min(left, x);
            right = Math.max(right, x);
            if (top < 0) top = y;
            bottom = y;
        }
        if (top < 0) return new String[0];
        List<String> kept = new ArrayList<>();
        for (int y = top; y <= bottom; y++) kept.add(
            rows.get(y)
                .substring(left, right + 1));
        return kept.toArray(String[]::new);
    }

    public boolean matches(CraftingInput input) {
        if (input.ingredientCount() != ingredientCount || input.width() != width || input.height() != height)
            return false;
        return !symmetrical && matches(input, true) || matches(input, false);
    }

    private boolean matches(CraftingInput input, boolean mirrored) {
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            Ingredient wanted = ingredients.get((mirrored ? width - 1 - x : x) + y * width);
            if (!wanted.test(input.getItem(x, y))) return false;
        }
        return true;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public NonNullList<Ingredient> ingredients() {
        return ingredients;
    }

    /** O desenho como está no arquivo. */
    public record Data(Map<Character, Ingredient> key, List<String> pattern) {

        private static final Codec<List<String>> PATTERN_CODEC = Codec.STRING.listOf()
            .comapFlatMap(rows -> {
                if (rows.isEmpty()) return DataResult.error(() -> "Desenho vazio");
                if (rows.size() > maxHeight) return DataResult.error(() -> "O desenho passa de " + maxHeight + " linhas");
                int width = rows.get(0)
                    .length();
                for (String row : rows) {
                    if (row.length() > maxWidth)
                        return DataResult.error(() -> "O desenho passa de " + maxWidth + " colunas");
                    if (row.length() != width) return DataResult.error(() -> "As linhas do desenho têm larguras diferentes");
                }
                return DataResult.success(rows);
            }, rows -> rows);
        private static final Codec<Character> SYMBOL_CODEC = Codec.STRING.comapFlatMap(s -> {
            if (s.length() != 1) return DataResult.error(() -> "Um símbolo deve ter um caractere só: '" + s + "'");
            if (s.equals(" ")) return DataResult.error(() -> "O espaço já quer dizer vazio");
            return DataResult.success(s.charAt(0));
        }, String::valueOf);
        public static final MapCodec<Data> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                Codec.unboundedMap(SYMBOL_CODEC, Ingredient.CODEC_NONEMPTY)
                    .fieldOf("key")
                    .forGetter(Data::key),
                PATTERN_CODEC.fieldOf("pattern")
                    .forGetter(Data::pattern))
                .apply(i, Data::new));
    }
}
