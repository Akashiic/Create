package com.akashic.modern.world.item;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.MappedRegistry;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.chat.Component;

import cpw.mods.fml.relauncher.ReflectionHelper;

/** Abas pelo nome. As que não são do port entram na primeira vez em que alguém consulta. */
public final class CreativeModeTabRegistry extends MappedRegistry<CreativeModeTab> {

    /** Quantas abas do 1.7.10 já foram olhadas. A lista de lá só cresce. */
    private int seen;

    public CreativeModeTabRegistry() {
        super(Registries.CREATIVE_MODE_TAB);
    }

    private synchronized void update() {
        CreativeTabs[] all = CreativeTabs.creativeTabArray;
        if (seen == all.length) return;
        Set<CreativeTabs> known = new LinkedHashSet<>();
        for (Iterator<CreativeModeTab> i = super.iterator(); i.hasNext();) known.add(i.next().toLegacy());
        for (; seen < all.length; seen++) {
            CreativeTabs tab = all[seen];
            // Uma aba do port que ainda não foi registrada aparece quando for.
            if (tab == null || known.contains(tab) || CreativeModeTab.isOwn(tab)) continue;
            String label = ReflectionHelper.getPrivateValue(CreativeTabs.class, tab, "tabLabel", "field_78034_o");
            add(name(label, seen), new CreativeModeTab(tab, Component.translatable("itemGroup." + label)));
        }
    }

    private ResourceLocation name(String label, int index) {
        String path = label.replaceAll("([a-z])([A-Z])", "$1_$2")
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9_./-]", "_");
        // As doze primeiras são do jogo.
        ResourceLocation name = new ResourceLocation(index < 12 ? "minecraft" : "legacy", path);
        return super.containsKey(name) ? new ResourceLocation("legacy", path + "_" + index) : name;
    }

    @Override
    public ResourceLocation getKey(CreativeModeTab value) {
        update();
        return super.getKey(value);
    }

    @Override
    public CreativeModeTab get(ResourceLocation name) {
        update();
        return super.get(name);
    }

    @Override
    public boolean containsKey(ResourceLocation name) {
        update();
        return super.containsKey(name);
    }

    @Override
    public int getId(CreativeModeTab value) {
        update();
        return super.getId(value);
    }

    @Override
    public CreativeModeTab byId(int id) {
        update();
        return super.byId(id);
    }

    @Override
    public Set<ResourceLocation> keySet() {
        update();
        return super.keySet();
    }

    @Override
    public Iterator<CreativeModeTab> iterator() {
        update();
        return super.iterator();
    }
}
