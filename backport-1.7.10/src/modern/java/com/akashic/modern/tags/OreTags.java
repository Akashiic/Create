package com.akashic.modern.tags;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.OreDictionary;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.registries.Registries;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Liga as tags comuns entre mods, do domínio {@code c}, ao dicionário de minérios, que tem o mesmo papel no 1.7.10. A
 * tag {@code c:ingots/zinc} tem tudo o que é {@code ingotZinc}, e o que o Create põe nela é registrado com esse nome.
 */
public final class OreTags {

    private static final String DOMAIN = "c";

    /** Começo do nome no dicionário para cada pasta de tags. */
    private static final Map<String, List<String>> PREFIXES = Map.ofEntries(
        Map.entry("ingots", List.of("ingot")),
        Map.entry("nuggets", List.of("nugget")),
        Map.entry("dusts", List.of("dust")),
        Map.entry("gems", List.of("gem")),
        Map.entry("plates", List.of("plate")),
        Map.entry("ores", List.of("ore")),
        Map.entry("raw_materials", List.of("raw", "rawOre")),
        Map.entry("storage_blocks", List.of("block")),
        Map.entry("dyes", List.of("dye")),
        Map.entry("rods", List.of("stick", "rod")),
        Map.entry("gears", List.of("gear")),
        Map.entry("wires", List.of("wire")));

    /** O mesmo material com duas grafias. */
    private static final Map<String, List<String>> SPELLINGS = Map
        .of("aluminum", List.of("aluminum", "aluminium"), "raw_aluminum", List.of("raw_aluminum", "raw_aluminium"));

    private OreTags() {}

    /** Passa a acompanhar o dicionário. Chame uma vez. */
    public static void init() {
        MinecraftForge.EVENT_BUS.register(new Listener());
    }

    public static final class Listener {

        @SubscribeEvent
        public void onRegister(OreDictionary.OreRegisterEvent event) {
            TagManager.invalidate();
        }
    }

    /** Nomes que esta tag tem no dicionário; o primeiro é o usado ao registrar. */
    static List<String> names(TagKey<?> tag) {
        String path = tag.location()
            .getResourcePath();
        int slash = path.indexOf('/');
        if (slash < 0 || !tag.location()
            .getResourceDomain()
            .equals(DOMAIN)) return List.of();
        List<String> prefixes = PREFIXES.get(path.substring(0, slash));
        if (prefixes == null) return List.of();
        String material = path.substring(slash + 1);
        List<String> names = new ArrayList<>();
        for (String prefix : prefixes) for (String m : SPELLINGS.getOrDefault(material, List.of(material)))
            names.add(prefix + camel(m));
        return names;
    }

    /** {@code light_blue} vira {@code LightBlue}. */
    private static String camel(String name) {
        StringBuilder text = new StringBuilder();
        for (String word : name.split("[_/]")) if (!word.isEmpty()) text.append(Character.toUpperCase(word.charAt(0)))
            .append(word, 1, word.length());
        return text.toString();
    }

    static List<TagManager.Source<?>> sources(TagKey<?> tag) {
        List<TagManager.Source<?>> found = new ArrayList<>();
        for (String name : names(tag)) {
            TagManager.Source<?> source = source(tag, name);
            if (source != null) found.add(source);
        }
        return found;
    }

    /**
     * @param name nome no dicionário, ou o começo de vários com {@code *} no fim
     * @return {@code null} se a tag não é de itens nem de blocos
     */
    static TagManager.Source<?> source(TagKey<?> tag, String name) {
        if (tag.isFor(Registries.ITEM)) return (TagManager.Source<Item>) members -> items(name, members);
        if (tag.isFor(Registries.BLOCK)) return (TagManager.Source<Block>) members -> blocks(name, members);
        return null;
    }

    private static Set<String> matching(String name) {
        if (!name.endsWith("*")) return Set.of(name);
        String prefix = name.substring(0, name.length() - 1);
        Set<String> found = new LinkedHashSet<>();
        for (String ore : OreDictionary.getOreNames()) if (ore.length() > prefix.length() && ore.startsWith(prefix)
            && Character.isUpperCase(ore.charAt(prefix.length()))) found.add(ore);
        return found;
    }

    private static List<ItemStack> ores(String name) {
        List<ItemStack> found = new ArrayList<>();
        // getOres cria o nome no dicionário se ele não existe.
        for (String ore : matching(name)) if (OreDictionary.doesOreNameExist(ore))
            for (ItemStack stack : OreDictionary.getOres(ore))
                if (stack != null && stack.getItem() != null && !(ore.startsWith("ore") && isRaw(stack))) found.add(stack);
        return found;
    }

    /**
     * O Et Futurum registra o minério bruto também como minério, para as máquinas dos mods de 1.7.10. Nas tags as duas
     * coisas são separadas, e as receitas do Create dão resultados diferentes para cada uma.
     */
    private static boolean isRaw(ItemStack stack) {
        for (int id : OreDictionary.getOreIDs(stack)) {
            String name = OreDictionary.getOreName(id);
            if (name.length() > 3 && name.startsWith("raw") && Character.isUpperCase(name.charAt(3))) return true;
        }
        return false;
    }

    private static void items(String name, TagManager.Members<Item> members) {
        for (ItemStack ore : ores(name)) {
            int meta = ore.getItemDamage();
            if (meta == OreDictionary.WILDCARD_VALUE || !ore.getItem()
                .getHasSubtypes()) members.add(ore.getItem());
            else members.add(ore.getItem(), meta, meta);
        }
    }

    private static void blocks(String name, TagManager.Members<Block> members) {
        for (ItemStack ore : ores(name)) {
            Block block = Block.getBlockFromItem(ore.getItem());
            if (block == null || block == Blocks.air) continue;
            int kind = ore.getItemDamage();
            if (kind == OreDictionary.WILDCARD_VALUE || !ore.getItem()
                .getHasSubtypes()) members.add(block);
            else for (int meta = 0; meta < 16; meta++) if (Flattening.kindOf(block, meta) == kind)
                members.add(block, meta, meta);
        }
    }

    /** Registra no dicionário um item que o Create pôs nesta tag. */
    static void export(TagKey<Item> tag, Item item) {
        List<String> names = names(tag);
        if (!names.isEmpty()) OreDictionary.registerOre(
            names.get(0),
            new ItemStack(item, 1, item.getHasSubtypes() ? OreDictionary.WILDCARD_VALUE : 0));
    }
}
