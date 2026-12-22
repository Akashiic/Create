package com.akashic.modern.world.item.crafting;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.ItemStacks;

import cpw.mods.fml.relauncher.ReflectionHelper;

/** Grade de criação já sem as linhas e colunas vazias das bordas. */
public class CraftingInput implements RecipeInput {

    public static final CraftingInput EMPTY = new CraftingInput(0, 0, List.of());

    private static final Field LEGACY_WIDTH = ReflectionHelper
        .findField(InventoryCrafting.class, "inventoryWidth", "field_70464_b");

    private final int width;
    private final int height;
    private final List<ItemStack> items;
    private final int ingredientCount;
    private InventoryCrafting legacy;

    public CraftingInput(int width, int height, List<ItemStack> items) {
        this.width = width;
        this.height = height;
        this.items = items;
        int count = 0;
        for (ItemStack stack : items) if (!stack.isEmpty()) count++;
        ingredientCount = count;
    }

    public static CraftingInput of(int width, int height, List<ItemStack> items) {
        return ofPositioned(width, height, items).input();
    }

    public static Positioned ofPositioned(int width, int height, List<ItemStack> items) {
        int left = width;
        int right = -1;
        int top = height;
        int bottom = -1;
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            if (items.get(x + y * width)
                .isEmpty()) continue;
            left = Math.min(left, x);
            right = Math.max(right, x);
            top = Math.min(top, y);
            bottom = Math.max(bottom, y);
        }
        if (right < 0) return Positioned.EMPTY;
        int w = right - left + 1;
        int h = bottom - top + 1;
        if (w == width && h == height) return new Positioned(new CraftingInput(width, height, items), left, top);
        List<ItemStack> inside = new ArrayList<>(w * h);
        for (int y = top; y <= bottom; y++) for (int x = left; x <= right; x++) inside.add(items.get(x + y * width));
        return new Positioned(new CraftingInput(w, h, inside), left, top);
    }

    /** Uma grade do 1.7.10, sem as bordas vazias. */
    static CraftingInput ofLegacy(InventoryCrafting grid) {
        int width;
        try {
            width = LEGACY_WIDTH.getInt(grid);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        int size = grid.getSizeInventory();
        List<ItemStack> items = new ArrayList<>(size);
        for (int i = 0; i < size; i++) items.add(ItemStacks.wrap(grid.getStackInSlot(i)));
        return of(width, size / width, items);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    public ItemStack getItem(int x, int y) {
        return items.get(x + y * width);
    }

    @Override
    public int size() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return ingredientCount == 0;
    }

    public List<ItemStack> items() {
        return items;
    }

    public int ingredientCount() {
        return ingredientCount;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /**
     * A mesma grade para as receitas do 1.7.10, com {@code null} nos espaços vazios. Nunca é menor que 3 por 3, porque
     * muitas delas leem esse tamanho sem perguntar.
     */
    public InventoryCrafting asLegacy() {
        if (legacy == null) {
            legacy = grid(Math.max(3, width), Math.max(3, height));
            for (int i = 0; i < items.size(); i++) {
                int slot = width == 0 ? i : i % width + i / width * Math.max(3, width);
                if (slot < legacy.getSizeInventory())
                    legacy.setInventorySlotContents(slot, ItemStacks.unwrap(items.get(i)));
            }
        }
        return legacy;
    }

    /** Como {@link #asLegacy}, com a grade começando mais para dentro; {@code null} se não cabe em 3 por 3. */
    InventoryCrafting asLegacy(int left, int top) {
        if (left == 0 && top == 0) return asLegacy();
        if (left + width > 3 || top + height > 3) return null;
        InventoryCrafting grid = grid(3, 3);
        for (int i = 0; i < items.size(); i++)
            grid.setInventorySlotContents(left + i % width + (top + i / width) * 3, ItemStacks.unwrap(items.get(i)));
        return grid;
    }

    /** Os itens juntos numa grade de 3 por 3, para receitas em que a posição não importa; {@code null} se não cabem. */
    InventoryCrafting asCompactLegacy() {
        if (ingredientCount > 9) return null;
        InventoryCrafting grid = grid(3, 3);
        int slot = 0;
        for (ItemStack stack : items) if (!stack.isEmpty()) grid.setInventorySlotContents(slot++, stack);
        return grid;
    }

    private static InventoryCrafting grid(int width, int height) {
        return new InventoryCrafting(new Container() {

            @Override
            public boolean canInteractWith(EntityPlayer player) {
                return false;
            }
        }, width, height);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CraftingInput c && c.width == width
            && c.height == height
            && c.ingredientCount == ingredientCount
            && ItemStacks.listMatches(items, c.items);
    }

    @Override
    public int hashCode() {
        int hash = 31 * width + height;
        for (ItemStack stack : items) hash = 31 * hash + ItemStacks.hashItemAndComponents(stack);
        return hash;
    }

    /** Grade aparada e a posição dela dentro da original. */
    public record Positioned(CraftingInput input, int left, int top) {

        public static final Positioned EMPTY = new Positioned(CraftingInput.EMPTY, 0, 0);
    }
}
