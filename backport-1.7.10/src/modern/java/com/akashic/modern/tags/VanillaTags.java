package com.akashic.modern.tags;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.world.level.block.ModernBlock;

/** Tags do jogo moderno e do NeoForge, lidas da tabela {@code /flattening/tags.txt}. O formato está explicado lá. */
final class VanillaTags {

    private static final Pattern LIST = Pattern.compile("\\{(\\w+)}");

    /** Partes do corpo na ordem de {@link ItemArmor#armorType}. */
    private static final List<String> ARMOR = List.of("head", "chest", "legs", "feet");

    private final Map<String, List<String>> lists = new HashMap<>();
    private final List<Block> blocks = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();

    private VanillaTags() {}

    static void load() {
        VanillaTags tags = new VanillaTags();
        for (Object block : Block.blockRegistry) tags.blocks.add((Block) block);
        for (Object item : Item.itemRegistry) tags.items.add((Item) item);
        try (BufferedReader in = new BufferedReader(
            new InputStreamReader(
                VanillaTags.class.getResourceAsStream("/flattening/tags.txt"),
                StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null;)
                if (!line.isBlank() && !line.startsWith("#")) tags.line(line);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void line(String line) {
        String[] sides = line.split(" = ");
        List<String> members = new ArrayList<>();
        for (String member : sides[1].split(" ")) expand(member, members);
        if (line.startsWith("@")) {
            lists.put(sides[0].substring(1), members);
            return;
        }
        String[] name = sides[0].split(" ");
        ResourceLocation tag = new ResourceLocation(name[1]);
        if (name[0].equals("fluid")) {
            fill(TagKey.create(Registries.FLUID, tag), BuiltInRegistries.FLUID, members);
            return;
        }
        if (!name[0].equals("item")) fill(TagKey.create(Registries.BLOCK, tag), BuiltInRegistries.BLOCK, members);
        if (!name[0].equals("block")) fill(TagKey.create(Registries.ITEM, tag), BuiltInRegistries.ITEM, members);
    }

    private void expand(String member, List<String> found) {
        Matcher list = LIST.matcher(member);
        if (!list.find()) {
            found.add(member);
            return;
        }
        for (String value : lists.get(list.group(1)))
            expand(member.substring(0, list.start()) + value + member.substring(list.end()), found);
    }

    private <T> void fill(TagKey<T> tag, Registry<T> registry, List<String> members) {
        for (String member : members) {
            if (member.startsWith("#")) {
                TagManager.addTag(tag, TagKey.create(tag.registry(), new ResourceLocation(member.substring(1))));
                continue;
            }
            int colon = member.indexOf(':');
            if (colon < 0) TagLoader.add(registry, tag, new ResourceLocation(member));
            else rule(tag, member.substring(0, colon), member.substring(colon + 1));
        }
    }

    @SuppressWarnings("unchecked")
    private <T> void rule(TagKey<T> tag, String kind, String value) {
        if (kind.equals("ore")) {
            TagManager.addSource(tag, (TagManager.Source<T>) OreTags.source(tag, value));
            return;
        }
        if (tag.isFor(Registries.BLOCK)) blockRule((TagManager.Members<Block>) TagManager.edit(tag), kind, value);
        else itemRule((TagManager.Members<Item>) TagManager.edit(tag), kind, value);
    }

    private void blockRule(TagManager.Members<Block> members, String kind, String value) {
        switch (kind) {
            case "class" -> {
                Predicate<Block> test = type(value);
                for (Block block : blocks) if (test.test(block)) members.add(block);
            }
            case "tool", "level" -> {
                // Os blocos do port tiram a ferramenta e o nível das próprias tags.
                for (Block block : blocks) if (!(block instanceof ModernBlock)) for (int meta = 0; meta < 16; meta++)
                    if (kind.equals("tool") ? value.equals(tool(block, meta)) : level(block, meta, value))
                        members.add(block, meta, meta);
            }
            default -> throw new IllegalArgumentException(kind);
        }
    }

    private void itemRule(TagManager.Members<Item> members, String kind, String value) {
        Predicate<Item> test = switch (kind) {
            case "class" -> {
                Predicate<Block> block = value.startsWith("net.minecraft.block.") ? type(value) : null;
                Class<?> type = block == null ? find(value) : null;
                yield item -> block != null ? block.test(Block.getBlockFromItem(item)) : type.isInstance(item);
            }
            case "tool" -> item -> toolClasses(item, value);
            case "armor" -> item -> item instanceof ItemArmor armor && armor.armorType == ARMOR.indexOf(value);
            default -> throw new IllegalArgumentException(kind);
        };
        for (Item item : items) if (test.test(item)) members.add(item);
    }

    private static Predicate<Block> type(String value) {
        boolean wood = value.endsWith("/wood");
        Class<?> type = find(wood ? value.substring(0, value.length() - "/wood".length()) : value);
        return block -> type.isInstance(block) && (!wood || block.getMaterial() == Material.wood);
    }

    private static Class<?> find(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Ferramenta certa para o bloco. Muitos do 1.7.10 não dizem qual é, e o jogo decide pelo material. */
    private static String tool(Block block, int meta) {
        String tool = block.getHarvestTool(meta);
        if (tool != null) return tool;
        Material material = block.getMaterial();
        if (material == Material.rock || material == Material.iron || material == Material.anvil) return "pickaxe";
        if (material == Material.wood || material == Material.gourd) return "axe";
        if (material == Material.ground || material == Material.grass
            || material == Material.sand
            || material == Material.snow
            || material == Material.craftedSnow
            || material == Material.clay) return "shovel";
        return material == Material.leaves || material == Material.sponge ? "hoe" : null;
    }

    private static boolean level(Block block, int meta, String wanted) {
        int level = Math.min(3, block.getHarvestLevel(meta));
        return block.getHarvestTool(meta) != null && level == Integer.parseInt(wanted);
    }

    private static boolean toolClasses(Item item, String tool) {
        try {
            return item.getToolClasses(new ItemStack(item))
                .contains(tool);
        } catch (RuntimeException e) {
            // Ferramentas montadas pelo jogador, como as do Tinkers, podem não aceitar uma pilha sem dados.
            return false;
        }
    }
}
