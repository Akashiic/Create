package com.akashic.modern.world.item;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforged.fml.config.ConfigTracker;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.flag.FeatureFlagSet;

import cpw.mods.fml.relauncher.ReflectionHelper;

/** As abas do modo criativo. */
public final class CreativeModeTabs {

    /** No 1.7.10 os ovos ficam em "Diversos". A chave só é usada para ordenar as abas. */
    public static final ResourceKey<CreativeModeTab> SPAWN_EGGS = ResourceKey
        .create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("misc"));

    // Os getters do 1.7.10 só existem no cliente.
    private static final Field ITEM_TAB = ReflectionHelper.findField(Item.class, "tabToDisplayOn", "field_77701_a");
    private static final Field BLOCK_TAB = ReflectionHelper
        .findField(Block.class, "displayOnCreativeTab", "field_149772_a");

    private CreativeModeTabs() {}

    /** Todas as abas, inclusive as do jogo e as dos outros mods. */
    public static List<CreativeModeTab> tabs() {
        List<CreativeModeTab> all = new ArrayList<>();
        for (CreativeModeTab tab : BuiltInRegistries.CREATIVE_MODE_TAB) all.add(tab);
        return all;
    }

    /**
     * Monta a lista de itens das abas do port, que depende das tags e da configuração do servidor. Não faz nada enquanto
     * essa configuração não chega; quem a carrega chama de novo.
     */
    public static void rebuild() {
        if (!ConfigTracker.INSTANCE.serverConfigsLoaded()) return;
        for (CreativeModeTab tab : tabs()) if (tab.isOwn())
            tab.buildContents(new CreativeModeTab.ItemDisplayParameters(FeatureFlagSet.ALL, true));
    }

    /** O Create põe na frente os itens com volume, e isso só se sabe depois de ler os modelos. */
    public static void modelsLoaded() {
        rebuild();
    }

    /** Aba do 1.7.10 em que o item diz estar, ou {@code null}. */
    static CreativeTabs home(Item item) {
        if (item == null) return null;
        try {
            CreativeTabs tab = (CreativeTabs) ITEM_TAB.get(item);
            if (tab == null && item instanceof ItemBlock block) tab = (CreativeTabs) BLOCK_TAB.get(block.field_150939_a);
            return tab;
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Resposta dos itens do port a {@code getSubItems}: as variações deles que estão nas abas.
     *
     * @param tab {@code null} na aba de busca
     */
    public static void addSubItems(Item item, CreativeTabs tab, List<ItemStack> list) {
        CreativeTabs home = home(item);
        if (home == null) return;
        boolean own = false;
        for (CreativeModeTab t : tabs()) {
            if (!t.isOwn()) continue;
            own |= t.toLegacy() == home;
            if (tab == null || tab == t.toLegacy()) for (ItemStack stack : t.getSearchTabDisplayItems())
                if (stack.getItem() == item) list.add(stack.copy());
        }
        // Item que alguém pôs numa aba do 1.7.10 com setCreativeTab.
        if (!own && (tab == null || tab == home)) list.add(new ItemStack(item));
    }
}
