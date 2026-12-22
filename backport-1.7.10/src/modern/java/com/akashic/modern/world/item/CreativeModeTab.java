package com.akashic.modern.world.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.flag.FeatureFlagSet;
import com.akashic.modern.world.level.ItemLike;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Aba do modo criativo. As do port têm a lista de itens montada por um {@link DisplayItemsGenerator}; as do jogo e dos
 * outros mods são uma vista de {@link CreativeTabs}. {@link CreativeModeTabs#tabs} dá todas.
 */
public final class CreativeModeTab {

    private final Component title;
    private final Supplier<ItemStack> icon;
    private final Type type;
    private final DisplayItemsGenerator generator;
    private final CreativeTabs legacy;
    private Collection<ItemStack> displayItems = Set.of();
    private Set<ItemStack> searchItems = Set.of();

    private CreativeModeTab(Builder builder) {
        title = builder.title;
        icon = builder.icon;
        type = Type.CATEGORY;
        generator = builder.generator;
        legacy = new Own(this);
    }

    /** Vista de uma aba que não é do port. */
    CreativeModeTab(CreativeTabs legacy, Component title) {
        this.title = title;
        this.legacy = legacy;
        icon = () -> ItemStacks.wrap(legacy.getIconItemStack());
        type = legacy == CreativeTabs.tabAllSearch ? Type.SEARCH
            : legacy == CreativeTabs.tabInventory ? Type.INVENTORY : Type.CATEGORY;
        generator = (parameters, output) -> {
            // A lista completa, com as variações, só existe no cliente. O item de cada tipo basta para saber de quem é a aba.
            for (Object item : Item.itemRegistry)
                if (CreativeModeTabs.home((Item) item) == legacy) output.accept(new ItemStack((Item) item));
        };
    }

    public static Builder builder() {
        return new Builder();
    }

    public Component getDisplayName() {
        return title;
    }

    public ItemStack getIconItem() {
        return icon.get();
    }

    public Type getType() {
        return type;
    }

    public CreativeTabs toLegacy() {
        return legacy;
    }

    boolean isOwn() {
        return isOwn(legacy);
    }

    static boolean isOwn(CreativeTabs legacy) {
        return legacy instanceof Own;
    }

    public Collection<ItemStack> getDisplayItems() {
        return displayItems;
    }

    public Collection<ItemStack> getSearchTabDisplayItems() {
        return searchItems;
    }

    public boolean contains(ItemStack stack) {
        return isOwn() ? searchItems.contains(stack) : CreativeModeTabs.home(stack.getItem()) == legacy;
    }

    public void buildContents(ItemDisplayParameters parameters) {
        Set<ItemStack> display = ItemStackLinkedSet.createTypeAndComponentsSet();
        Set<ItemStack> search = ItemStackLinkedSet.createTypeAndComponentsSet();
        generator.accept(parameters, (stack, visibility) -> {
            if (stack.getCount() != 1) throw new IllegalArgumentException("A pilha deve ter um item só: " + stack);
            if (visibility != TabVisibility.SEARCH_TAB_ONLY) display.add(stack);
            if (visibility != TabVisibility.PARENT_TAB_ONLY) search.add(stack);
        });
        displayItems = new ArrayList<>(display);
        searchItems = search;
        if (!isOwn()) return;
        // A busca do 1.7.10 e o NEI só olham os itens que dizem estar em alguma aba.
        for (ItemStack stack : search) {
            Item item = stack.getItem();
            if (item instanceof ItemBlock block) block.field_150939_a.setCreativeTab(legacy);
            item.setCreativeTab(legacy);
        }
    }

    /** O que o 1.7.10 mostra desta aba. */
    private static final class Own extends CreativeTabs {

        private final CreativeModeTab tab;
        private ItemStack icon;

        Own(CreativeModeTab tab) {
            super(tab.title.getString());
            this.tab = tab;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public Item getTabIconItem() {
            return getIconItemStack().getItem();
        }

        @Override
        @SideOnly(Side.CLIENT)
        public ItemStack getIconItemStack() {
            if (icon == null) icon = tab.getIconItem();
            return icon;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public String getTranslatedTabLabel() {
            // Quem desenha traduz de novo, então o certo é devolver a chave.
            String key = tab.title instanceof MutableComponent m ? m.getKey() : null;
            return key != null ? key : tab.title.getString();
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void displayAllReleventItems(List list) {
            for (ItemStack stack : tab.displayItems) list.add(stack.copy());
        }
    }

    public enum Type {
        CATEGORY,
        INVENTORY,
        HOTBAR,
        SEARCH
    }

    public enum TabVisibility {
        PARENT_AND_SEARCH_TABS,
        PARENT_TAB_ONLY,
        SEARCH_TAB_ONLY
    }

    public record ItemDisplayParameters(FeatureFlagSet enabledFeatures, boolean hasPermissions) {}

    @FunctionalInterface
    public interface DisplayItemsGenerator {

        void accept(ItemDisplayParameters parameters, Output output);
    }

    @FunctionalInterface
    public interface Output {

        void accept(ItemStack stack, TabVisibility visibility);

        default void accept(ItemStack stack) {
            accept(stack, TabVisibility.PARENT_AND_SEARCH_TABS);
        }

        default void accept(ItemLike item, TabVisibility visibility) {
            accept(ItemStacks.of(item), visibility);
        }

        default void accept(ItemLike item) {
            accept(ItemStacks.of(item));
        }

        default void acceptAll(Collection<ItemStack> stacks, TabVisibility visibility) {
            for (ItemStack stack : stacks) accept(stack, visibility);
        }

        default void acceptAll(Collection<ItemStack> stacks) {
            acceptAll(stacks, TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }

    public static final class Builder {

        private Component title = Component.empty();
        private Supplier<ItemStack> icon = () -> ItemStacks.EMPTY;
        private DisplayItemsGenerator generator = (parameters, output) -> {};

        private Builder() {}

        public Builder title(Component v) {
            title = v;
            return this;
        }

        public Builder icon(Supplier<ItemStack> v) {
            icon = v;
            return this;
        }

        public Builder displayItems(DisplayItemsGenerator v) {
            generator = v;
            return this;
        }

        /** O 1.7.10 mostra as abas na ordem em que são criadas, e as dos mods sempre depois das do jogo. */
        public Builder withTabsBefore(ResourceKey<?>... tabs) {
            return this;
        }

        public Builder withTabsAfter(ResourceKey<?>... tabs) {
            return this;
        }

        public CreativeModeTab build() {
            return new CreativeModeTab(this);
        }
    }
}
