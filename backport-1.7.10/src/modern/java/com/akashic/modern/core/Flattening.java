package com.akashic.modern.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Nomes modernos dos blocos e itens que o 1.7.10 guarda de outro jeito: vários num nome só, separados pelo metadata,
 * ou vindos do Et Futurum. A tabela fica em {@code /flattening}. Só pergunte por nomes depois que os mods registraram
 * os blocos deles.
 */
public final class Flattening {

    /** Um dos equivalentes de um nome moderno. {@code meta} é o usado ao criar; de {@code lo} a {@code hi} é aceito. */
    private record Target(String id, int meta, int lo, int hi) {

        static Target parse(String text) {
            int at = text.indexOf('@');
            if (at < 0) return new Target(text, 0, 0, Integer.MAX_VALUE);
            String[] parts = text.substring(at + 1)
                .split("[/-]");
            int meta = Integer.parseInt(parts[0]);
            return new Target(
                text.substring(0, at),
                meta,
                parts.length > 1 ? Integer.parseInt(parts[1]) : meta,
                parts.length > 1 ? Integer.parseInt(parts[2]) : meta);
        }

        boolean accepts(int value) {
            return value >= lo && value <= hi;
        }

        /** Verdadeiro quando o nome moderno é o objeto inteiro, com qualquer metadata. */
        boolean whole() {
            return hi == Integer.MAX_VALUE;
        }
    }

    private static final Map<String, List<Target>> BLOCKS = read("blocks");
    private static final Map<String, List<Target>> ITEMS = read("items");
    private static final Map<String, Block> BLOCK_HANDLES = new ConcurrentHashMap<>();
    private static final Map<String, Item> ITEM_HANDLES = new ConcurrentHashMap<>();

    private Flattening() {}

    private static Map<String, List<Target>> read(String file) {
        Map<String, List<Target>> table = new LinkedHashMap<>();
        try (BufferedReader in = new BufferedReader(
            new InputStreamReader(
                Flattening.class.getResourceAsStream("/flattening/" + file + ".txt"),
                StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null;) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] words = line.split(" ");
                List<Target> targets = new ArrayList<>();
                for (int i = 1; i < words.length; i++) targets.add(Target.parse(words[i]));
                table.put(words[0], targets);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return table;
    }

    private static List<Target> blockTargets(String name) {
        List<Target> found = BLOCKS.get(name);
        return found != null ? found : sameName(name);
    }

    private static List<Target> itemTargets(String name) {
        List<Target> found = ITEMS.get(name);
        return found != null ? found : blockTargets(name);
    }

    private static List<Target> sameName(String name) {
        return List.of(Target.parse("minecraft:" + name), Target.parse("etfuturum:" + name));
    }

    /** Estado que faz o papel do bloco moderno, ou {@code null} se não há equivalente instalado. */
    public static BlockState blockState(ResourceLocation name) {
        if (!name.getResourceDomain()
            .equals("minecraft")) {
            Block block = findBlock(name.toString());
            return block == null ? null : block.defaultBlockState();
        }
        for (Target t : blockTargets(name.getResourcePath())) {
            Block block = findBlock(t.id);
            // Sem metadata na tabela, vale o estado que o jogo moderno usa como padrão.
            if (block != null) return t.hi == Integer.MAX_VALUE ? block.defaultBlockState() : BlockState.of(block, t.meta);
        }
        return null;
    }

    /** Uma unidade do item moderno, ou {@link ItemStacks#EMPTY} se não há equivalente instalado. */
    public static ItemStack item(ResourceLocation name) {
        if (!name.getResourceDomain()
            .equals("minecraft")) {
            Item item = findItem(name.toString());
            return item == null ? ItemStacks.EMPTY : new ItemStack(item);
        }
        for (Target t : itemTargets(name.getResourcePath())) {
            Item item = findItem(t.id);
            if (item != null) return new ItemStack(item, 1, t.meta);
        }
        return ItemStacks.EMPTY;
    }

    /**
     * Entrega o item do 1.7.10 que faz o papel de um nome moderno e os metadatas dele que valem.
     *
     * @return {@code false} se não há equivalente instalado
     */
    public static boolean items(String name, TagManager.Members<Item> found) {
        for (Target t : itemTargets(name)) {
            Item item = findItem(t.id);
            if (item == null) continue;
            if (t.whole()) found.add(item);
            else found.add(item, t.lo, t.hi);
            return true;
        }
        return false;
    }

    /** Como {@link #items}, para blocos. Os metadatas incluem todos os lados para que o bloco pode estar virado. */
    public static boolean blocks(String name, TagManager.Members<Block> found) {
        for (Target t : blockTargets(name)) {
            Block block = findBlock(t.id);
            if (block == null) continue;
            if (t.whole()) found.add(block);
            else for (int meta = 0; meta < 16; meta++) if (t.accepts(kindOf(block, meta))) found.add(block, meta, meta);
            return true;
        }
        return false;
    }

    /** Parte do metadata que diz qual é o bloco, sem os bits que dizem como ele está virado. */
    public static int kindOf(Block block, int meta) {
        return meta & kindMask(block);
    }

    /** Verdadeiro quando o metadata do item separa coisas que têm nomes diferentes no jogo moderno. */
    public static boolean itemNeedsMeta(ResourceLocation name) {
        for (Target t : itemTargets(name.getResourcePath())) if (findItem(t.id) != null) return !t.whole();
        return false;
    }

    /** Nome moderno e o equivalente instalado dele. */
    private record Named(ResourceLocation name, Target target) {}

    private static Map<Item, List<Named>> itemNames;

    /** Nomes modernos de cada item do 1.7.10; os que valem para um metadata só vêm antes. */
    private static synchronized Map<Item, List<Named>> itemNames() {
        if (itemNames != null) return itemNames;
        Map<Item, List<Named>> found = new IdentityHashMap<>();
        for (String name : tableNames()) for (Target t : itemTargets(name)) {
            Item item = findItem(t.id);
            if (item == null) continue;
            List<Named> names = found.computeIfAbsent(item, i -> new ArrayList<>());
            Named named = new Named(new ResourceLocation(name), t);
            if (t.whole()) names.add(named);
            else names.add(
                (int) names.stream()
                    .filter(n -> !n.target.whole())
                    .count(),
                named);
            break;
        }
        return itemNames = found;
    }

    private static Map<Block, Map<String, Target>> blockNames;

    private static synchronized Map<Block, Map<String, Target>> blockNames() {
        if (blockNames != null) return blockNames;
        Map<Block, Map<String, Target>> found = new IdentityHashMap<>();
        for (String name : BLOCKS.keySet()) for (Target t : blockTargets(name)) {
            Block block = findBlock(t.id);
            if (block == null) continue;
            found.computeIfAbsent(block, b -> new LinkedHashMap<>())
                .put(name, t);
            break;
        }
        return blockNames = found;
    }

    /** Nome moderno de um bloco do 1.7.10 que está na tabela, ou {@code null}. */
    public static String blockName(BlockState state) {
        int kind = kindOf(state.getBlock(), state.getMeta());
        for (Map.Entry<String, Target> e : blockNames().getOrDefault(state.getBlock(), Map.of())
            .entrySet()) if (e.getValue()
                .accepts(kind)) return e.getKey();
        return null;
    }

    /** O bloco moderno {@code name} virado como {@code state} está; {@code null} se não há equivalente instalado. */
    public static BlockState blockLike(String name, BlockState state) {
        for (Target t : blockTargets(name)) {
            Block block = findBlock(t.id);
            if (block == null) continue;
            int side = state.getMeta() - kindOf(state.getBlock(), state.getMeta());
            return BlockState.of(block, t.whole() ? state.getMeta() : t.meta | side);
        }
        return null;
    }

    /** Nomes que têm entrada nas tabelas. */
    private static Set<String> tableNames() {
        Set<String> names = new LinkedHashSet<>(ITEMS.keySet());
        names.addAll(BLOCKS.keySet());
        return names;
    }

    /**
     * Nome moderno que sozinho diz qual é este item, ou {@code null} se é preciso dizer também o metadata.
     */
    public static ResourceLocation modernName(ItemStack stack) {
        if (stack.getItem() == null) return null;
        for (Named n : itemNames().getOrDefault(stack.getItem(), List.of()))
            if (n.target.accepts(stack.getItemDamage())) return n.name;
        return stack.getItem()
            .getHasSubtypes() ? null : plainName(stack.getItem());
    }

    /** Nome moderno de um item inteiro. Se ele divide o nome com outros, é o próprio nome do 1.7.10. */
    public static ResourceLocation modernName(Item item) {
        if (item instanceof FlatItem flat) return new ResourceLocation(flat.name);
        for (Named n : itemNames().getOrDefault(item, List.of())) if (n.target.whole()) return n.name;
        return plainName(item);
    }

    /** Nomes modernos dos itens que no 1.7.10 são só um metadata deste. */
    public static List<ResourceLocation> partNames(Item item) {
        return itemNames().getOrDefault(item, List.of())
            .stream()
            .filter(n -> !n.target.whole())
            .map(Named::name)
            .toList();
    }

    private static ResourceLocation plainName(Item item) {
        String id = Item.itemRegistry.getNameForObject(item);
        if (id == null) return null;
        ResourceLocation name = new ResourceLocation(id);
        // O que o Et Futurum trouxe do jogo moderno com o mesmo nome.
        String path = name.getResourcePath();
        if (name.getResourceDomain()
            .equals("etfuturum") && !ITEMS.containsKey(path)
            && !BLOCKS.containsKey(path)
            && findItem("minecraft:" + path) == null) return new ResourceLocation(path);
        return name;
    }

    /** Item com este nome, moderno ou do 1.7.10; {@code null} se nada instalado corresponde. */
    public static Item findItem(ResourceLocation name) {
        if (!name.getResourceDomain()
            .equals("minecraft")) return findItem(name.toString());
        Item handle = itemHandle(name.getResourcePath());
        return handle instanceof FlatItem flat && !flat.exists() ? findItem(name.toString()) : handle;
    }

    /** Metadatas deste item que têm nome moderno próprio. */
    public static Set<Integer> knownMetas(Item item) {
        Set<Integer> metas = new TreeSet<>();
        for (Named n : itemNames().getOrDefault(item, List.of())) if (!n.target.whole()) metas.add(n.target.meta);
        return metas;
    }

    /** Número dos {@link FlatItem} nos pacotes. É a ordem na tabela, igual dos dois lados, depois dos ids do jogo. */
    private static final int FLAT_IDS = 1 << 20;
    private static List<String> numbered;

    private static synchronized List<String> numbered() {
        if (numbered == null) numbered = tableNames().stream()
            .sorted()
            .toList();
        return numbered;
    }

    public static int itemId(Item item) {
        if (!(item instanceof FlatItem flat)) return Item.getIdFromItem(item);
        int index = Collections.binarySearch(numbered(), flat.name);
        return index < 0 ? -1 : FLAT_IDS + index;
    }

    public static Item itemById(int id) {
        if (id < FLAT_IDS) return Item.getItemById(id);
        return id - FLAT_IDS < numbered().size() ? itemHandle(numbered().get(id - FLAT_IDS)) : null;
    }

    private static Block findBlock(String id) {
        String real = LegacyNames.find(Block.blockRegistry, id);
        return real == null ? null : (Block) Block.blockRegistry.getObject(real);
    }

    private static Item findItem(String id) {
        String real = LegacyNames.find(Item.itemRegistry, id);
        return real == null ? null : (Item) Item.itemRegistry.getObject(real);
    }

    /**
     * Bloco para usar no código com o nome moderno. É o bloco do jogo quando ele sozinho corresponde ao nome; senão, um
     * {@link FlatBlock}.
     */
    public static Block block(String name) {
        return BLOCK_HANDLES.computeIfAbsent(name, n -> {
            for (Target t : blockTargets(n)) {
                Block block = findBlock(t.id);
                if (block != null && t.whole()) return block;
                if (block != null) break;
            }
            return new FlatBlock(n);
        });
    }

    /** Como {@link #block}, para itens. */
    public static Item itemHandle(String name) {
        return ITEM_HANDLES.computeIfAbsent(name, n -> {
            for (Target t : itemTargets(n)) {
                Item item = findItem(t.id);
                if (item != null && t.whole()) return item;
                if (item != null) break;
            }
            return new FlatItem(n);
        });
    }

    /**
     * Representa um nome moderno que no 1.7.10 é um bloco com certo metadata, ou que nem existe. Nunca vai para o mundo:
     * {@link BlockState#of} troca pelo bloco de verdade, e {@link BlockState#is(Block)} compara com ele.
     */
    public static final class FlatBlock extends Block {

        public final String name;

        private FlatBlock(String name) {
            super(Material.rock);
            this.name = name;
        }

        /** Estado de verdade; ar se nada instalado faz o papel deste bloco. */
        public BlockState real() {
            BlockState found = blockState(new ResourceLocation(name));
            return found != null ? found : BlockState.of(net.minecraft.init.Blocks.air);
        }

        @Override
        public BlockState defaultBlockState() {
            return real();
        }

        public boolean matches(BlockState state) {
            for (Target t : blockTargets(name)) {
                Block block = findBlock(t.id);
                if (block == null) continue;
                return state.getBlock() == block && t.accepts(kindOf(block, state.getMeta()));
            }
            return false;
        }

        @Override
        public Item asItem() {
            return itemHandle(name);
        }

        @Override
        public String toString() {
            return "FlatBlock[" + name + "]";
        }
    }

    /** Bits do metadata que dizem qual é o bloco, sem os que dizem como ele está virado. */
    private static int kindMask(Block block) {
        if (block instanceof BlockRotatedPillar || block instanceof BlockLeavesBase) return 3;
        if (block instanceof BlockSlab || block instanceof BlockSapling) return 7;
        return -1;
    }

    /** Como {@link FlatBlock}, para itens. {@link ItemStacks#of} cria a pilha de verdade. */
    public static final class FlatItem extends Item {

        public final String name;

        private FlatItem(String name) {
            this.name = name;
        }

        /** Diz se algo instalado faz o papel deste item. */
        public boolean exists() {
            return !item(new ResourceLocation(name)).isEmpty();
        }

        public ItemStack real(int count) {
            ItemStack stack = item(new ResourceLocation(name));
            return stack.isEmpty() ? stack : stack.copyWithCount(count);
        }

        public boolean matches(ItemStack stack) {
            if (stack.isEmpty()) return false;
            for (Target t : itemTargets(name)) {
                Item item = findItem(t.id);
                if (item == null) continue;
                return stack.getItem() == item && t.accepts(stack.getItemDamage());
            }
            return false;
        }

        @Override
        public String toString() {
            return "FlatItem[" + name + "]";
        }
    }
}
