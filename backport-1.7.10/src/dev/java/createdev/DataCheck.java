package createdev;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.registries.datamaps.DataMapType;
import com.akashic.modern.neoforge.registries.datamaps.DataMaps;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.damagesource.DamageType;
import com.akashic.modern.world.item.crafting.RecipeHolder;
import com.akashic.modern.world.item.crafting.RecipeManager;
import com.akashic.modern.world.item.enchantment.Enchantment;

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
        System.out.println("CREATEDEV dados escritos");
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
