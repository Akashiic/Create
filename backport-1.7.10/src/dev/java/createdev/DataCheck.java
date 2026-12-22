package createdev;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.oredict.OreDictionary;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.registries.datamaps.DataMapType;
import com.akashic.modern.neoforge.registries.datamaps.DataMaps;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.damagesource.DamageType;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.crafting.RecipeHolder;
import com.akashic.modern.world.item.crafting.RecipeManager;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.level.block.BlockLoot;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.storage.loot.LootLoader;
import com.akashic.modern.world.level.storage.loot.LootParams;
import com.akashic.modern.world.level.storage.loot.LootTable;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;

/** Escreve em arquivos o que foi lido dos dados, para comparar com o jogo original. */
final class DataCheck {

    private DataCheck() {}

    static void run() {
        try (PrintWriter out = new PrintWriter("tags-lidas.txt", StandardCharsets.UTF_8)) {
            TreeMap<String, String> lines = new TreeMap<>();
            for (TagKey<?> tag : TagManager.known()) {
                String kind = tag.registry()
                    .location()
                    .getResourcePath();
                lines.put(kind + " " + tag.location(), members(tag));
            }
            lines.forEach((name, members) -> out.println(name + " = " + members));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        try (PrintWriter out = new PrintWriter("receitas-lidas.txt", StandardCharsets.UTF_8)) {
            for (RecipeHolder<?> r : RecipeManager.get()
                .getRecipes()) {
                ItemStack result = r.value()
                    .getResultItem();
                out.println(
                    r.id() + " "
                        + r.value()
                            .getType()
                        + " -> "
                        + (result.isEmpty() ? "nada" : name(result) + " x" + result.stackSize)
                        + (r.value()
                            .isIncomplete() ? " INCOMPLETA" : ""));
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        try (PrintWriter out = new PrintWriter("registros-lidos.txt", StandardCharsets.UTF_8)) {
            for (Enchantment e : BuiltInRegistries.ENCHANTMENT) out.println(
                "enchantment " + BuiltInRegistries.ENCHANTMENT.getKey(e)
                    + " = "
                    + e.legacy().effectId
                    + " "
                    + e.legacy()
                        .getTranslatedName(1)
                    + " custo "
                    + e.getMinCost(1)
                    + "-"
                    + e.getMaxCost(1));
            for (DamageType d : BuiltInRegistries.DAMAGE_TYPE)
                out.println("damage_type " + BuiltInRegistries.DAMAGE_TYPE.getKey(d) + " = " + d);
            for (DataMapType<?, ?> type : DataMaps.types()) out.println(type + " = " + DataMaps.all(type));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        try (PrintWriter out = new PrintWriter("minerios-lidos.txt", StandardCharsets.UTF_8)) {
            for (String ore : new TreeSet<>(List.of(OreDictionary.getOreNames()))) {
                StringBuilder text = new StringBuilder();
                for (ItemStack stack : OreDictionary.getOres(ore)) text.append(name(stack))
                    .append(' ');
                out.println(ore + " = " + text);
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        try (PrintWriter out = new PrintWriter("saques-lidos.txt", StandardCharsets.UTF_8)) {
            new TreeMap<String, LootTable>(
                LootLoader.all()
                    .entrySet()
                    .stream()
                    .collect(
                        Collectors.toMap(
                            e -> e.getKey()
                                .toString(),
                            Map.Entry::getValue)))
                                .forEach((name, table) -> out.println(name + " = " + drops(name, table)));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        RecipeCheck.run();
        System.out.println("CREATEDEV dados escritos");
    }

    /** Média do que cai em muitos sorteios: na mão, com toque de seda, com fortuna III e numa explosão de força 4. */
    private static String drops(String name, LootTable table) {
        WorldServer level = DimensionManager.getWorld(0);
        ItemStack silk = new ItemStack(Items.diamond_pickaxe);
        silk.addEnchantment(net.minecraft.enchantment.Enchantment.silkTouch, 1);
        ItemStack fortune = new ItemStack(Items.diamond_pickaxe);
        fortune.addEnchantment(net.minecraft.enchantment.Enchantment.fortune, 3);
        Block block = Block.getBlockFromName(name.replace("blocks/", ""));
        List<BlockState> states = block instanceof ModernBlock m ? m.getStateDefinition()
            .getPossibleStates() : List.of(BlockState.of(Blocks.air));
        Set<String> found = new LinkedHashSet<>();
        for (BlockState state : states) {
            LootParams.Builder params = BlockLoot.params(level, BlockPos.ZERO, state);
            String text = "mão " + average(table, params)
                + " seda "
                + average(table, params.withParameter(LootContextParams.TOOL, silk))
                + " fortuna "
                + average(table, params.withParameter(LootContextParams.TOOL, fortune))
                + " explosão "
                + average(
                    table,
                    params.withParameter(LootContextParams.TOOL, ItemStacks.EMPTY)
                        .withParameter(LootContextParams.EXPLOSION_RADIUS, 4F));
            if (!text.contains(".")) found.add(text);
            else if (found.stream()
                .noneMatch(t -> t.replaceAll("x[0-9.]+", "").equals(text.replaceAll("x[0-9.]+", ""))
                    && t.split(" seda")[0].equals(text.split(" seda")[0]))) found.add(text);
        }
        return String.join(" | ", found);
    }

    private static String average(LootTable table, LootParams.Builder params) {
        int times = 2000;
        TreeMap<String, Integer> total = new TreeMap<>();
        for (int i = 0; i < times; i++)
            for (ItemStack stack : table.getRandomItems(params.create())) total.merge(name(stack), stack.stackSize, Integer::sum);
        StringBuilder text = new StringBuilder("[");
        total.forEach(
            (item, count) -> text.append(text.length() > 1 ? " " : "")
                .append(item)
                .append('x')
                .append(count % times == 0 ? "" + count / times : String.format(Locale.ROOT, "%.2f", count / (double) times)));
        return text.append(']')
            .toString();
    }

    @SuppressWarnings("unchecked")
    private static String members(TagKey<?> tag) {
        StringBuilder text = new StringBuilder();
        List<ItemStack> stacks;
        if (tag.isFor(Registries.ITEM)) stacks = TagManager.stacks((TagKey<Item>) tag);
        else if (tag.isFor(Registries.BLOCK)) {
            TagManager.values((TagKey<Block>) tag)
                .filter(b -> Item.getItemFromBlock(b) == null)
                .forEach(
                    b -> text.append(Block.blockRegistry.getNameForObject(b))
                        .append("* "));
            stacks = TagManager.blockStacks((TagKey<Block>) tag);
        } else {
            TagManager.values(tag)
                .forEach(
                    v -> text.append(v)
                        .append(' '));
            return text.toString();
        }
        for (ItemStack stack : stacks) text.append(name(stack))
            .append(' ');
        return text.toString();
    }

    private static String name(ItemStack stack) {
        return Item.itemRegistry.getNameForObject(stack.getItem()) + "@" + stack.getItemDamage();
    }
}
