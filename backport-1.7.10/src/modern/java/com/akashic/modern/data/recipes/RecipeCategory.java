package com.akashic.modern.data.recipes;

/** Pasta do livro de receitas. O 1.7.10 não tem o livro; o valor só organiza as receitas geradas. */
public enum RecipeCategory {

    BUILDING_BLOCKS("building_blocks"),
    DECORATIONS("decorations"),
    REDSTONE("redstone"),
    TRANSPORTATION("transportation"),
    TOOLS("tools"),
    COMBAT("combat"),
    FOOD("food"),
    BREWING("brewing"),
    MISC("misc");

    private final String folder;

    RecipeCategory(String folder) {
        this.folder = folder;
    }

    public String getFolderName() {
        return folder;
    }
}
