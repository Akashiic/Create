package com.akashic.modern.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
    }

    private static final Map<String, List<Target>> BLOCKS = read("blocks");
    private static final Map<String, List<Target>> ITEMS = read("items");
    private static final Map<String, Block> BLOCK_HANDLES = new ConcurrentHashMap<>();
    private static final Map<String, Item> ITEM_HANDLES = new ConcurrentHashMap<>();

    private Flattening() {}

    private static Map<String, List<Target>> read(String file) {
        Map<String, List<Target>> table = new HashMap<>();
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

    /** Verdadeiro quando o metadata do item separa coisas que têm nomes diferentes no jogo moderno. */
    public static boolean itemNeedsMeta(ResourceLocation name) {
        for (Target t : itemTargets(name.getResourcePath())) if (findItem(t.id) != null) return t.hi != Integer.MAX_VALUE;
        return false;
    }

    private static Block findBlock(String id) {
        return Block.blockRegistry.containsKey(id) ? (Block) Block.blockRegistry.getObject(id) : null;
    }

    private static Item findItem(String id) {
        return (Item) Item.itemRegistry.getObject(id);
    }

    /**
     * Bloco para usar no código com o nome moderno. É o bloco do jogo quando ele sozinho corresponde ao nome; senão, um
     * {@link FlatBlock}.
     */
    public static Block block(String name) {
        return BLOCK_HANDLES.computeIfAbsent(name, n -> {
            for (Target t : blockTargets(n)) {
                Block block = findBlock(t.id);
                if (block != null && t.hi == Integer.MAX_VALUE) return block;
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
                if (item != null && t.hi == Integer.MAX_VALUE) return item;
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
                return state.getBlock() == block && t.accepts(state.getMeta() & kindMask(block));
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
