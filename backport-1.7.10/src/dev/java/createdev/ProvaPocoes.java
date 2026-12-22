package createdev;

import java.util.List;
import java.util.Optional;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionEffect;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.alchemy.Potion;
import com.akashic.modern.world.item.alchemy.PotionBrewing;
import com.akashic.modern.world.item.alchemy.PotionContents;
import com.akashic.modern.world.item.alchemy.PotionItems;
import com.akashic.modern.world.item.alchemy.Potions;

/** Garrafas do 1.7.10 vistas como as do jogo moderno, e as receitas do suporte de poções. */
final class ProvaPocoes {

    private static final PotionBrewing BREWING = PotionBrewing.get();

    private ProvaPocoes() {}

    static void rodar() {
        receitas();
        garrafas();
        Prova.resumo("poções");
    }

    private static void receitas() {
        if (Boolean.getBoolean("createdev.receitas")) for (PotionBrewing.Mix<Potion> mix : BREWING.getPotionMixes())
            System.out.println("CREATEDEV " + nome(mix.from()) + " + " + mix.ingredient() + " = " + nome(mix.to()));
        mistura(Potions.WATER, Items.nether_wart, 0, Potions.AWKWARD);
        mistura(Potions.WATER, Items.fermented_spider_eye, 0, Potions.WEAKNESS);
        mistura(Potions.WATER, Items.redstone, 0, Potions.MUNDANE);
        mistura(Potions.WATER, Items.glowstone_dust, 0, Potions.THICK);
        mistura(Potions.AWKWARD, Items.sugar, 0, Potions.SWIFTNESS);
        mistura(Potions.AWKWARD, Items.fish, 3, Potions.WATER_BREATHING);
        mistura(Potions.AWKWARD, Items.fish, 0, null);
        mistura(Potions.AWKWARD, Items.ghast_tear, 0, Potions.REGENERATION);
        mistura(Potions.AWKWARD, Items.speckled_melon, 0, Potions.HEALING);
        mistura(Potions.AWKWARD, Items.redstone, 0, null);
        mistura(Potions.SWIFTNESS, Items.redstone, 0, Potions.LONG_SWIFTNESS);
        mistura(Potions.SWIFTNESS, Items.glowstone_dust, 0, Potions.STRONG_SWIFTNESS);
        mistura(Potions.SWIFTNESS, Items.fermented_spider_eye, 0, Potions.SLOWNESS);
        mistura(Potions.LONG_SWIFTNESS, Items.fermented_spider_eye, 0, Potions.LONG_SLOWNESS);
        mistura(Potions.HEALING, Items.fermented_spider_eye, 0, Potions.HARMING);
        mistura(Potions.NIGHT_VISION, Items.fermented_spider_eye, 0, Potions.INVISIBILITY);

        Prova.igual("nome do pó de redstone", Flattening.modernName(Items.redstone).toString(), "minecraft:redstone");
        Prova.igual("tipos de garrafa", BREWING.getContainerMixes().size(), 2);
        garrafa(0, com.akashic.modern.world.item.Items.POTION, com.akashic.modern.world.item.Items.SPLASH_POTION);
        garrafa(1, com.akashic.modern.world.item.Items.SPLASH_POTION, com.akashic.modern.world.item.Items.LINGERING_POTION);
    }

    private static String nome(Holder<Potion> potion) {
        return String.valueOf(BuiltInRegistries.POTION.getKey(potion.value()));
    }

    private static void mistura(Holder<Potion> from, Item ingredient, int damage, Holder<Potion> to) {
        ItemStack stack = new ItemStack(ingredient, 1, damage);
        String found = BREWING.getPotionMixes()
            .stream()
            .filter(m -> m.from().value() == from.value() && m.ingredient().test(stack))
            .map(m -> nome(m.to()))
            .toList()
            .toString();
        Prova.igual(nome(from) + " com " + stack, found, to == null ? "[]" : "[" + nome(to) + "]");
    }

    private static void garrafa(int index, Item from, Item to) {
        PotionBrewing.Mix<Item> mix = BREWING.getContainerMixes().get(index);
        Prova.igual("garrafa de antes", mix.from().value(), from);
        Prova.igual("garrafa de depois", mix.to().value(), to);
    }

    /** O que se grava pelo nome moderno tem de ser a garrafa que o jogo prepararia, e de volta. */
    private static void garrafas() {
        for (Item item : List.of(
            com.akashic.modern.world.item.Items.POTION,
            com.akashic.modern.world.item.Items.SPLASH_POTION,
            com.akashic.modern.world.item.Items.LINGERING_POTION)) for (Potion potion : BuiltInRegistries.POTION) {
                Holder<Potion> holder = BuiltInRegistries.POTION.wrapAsHolder(potion);
                ItemStack stack = ItemStacks.of(item);
                stack.set(DataComponents.POTION_CONTENTS, new PotionContents(holder));
                Prova.igual("tipo da garrafa de " + nome(holder), PotionItems.kind(stack), item);
                Prova.igual("sobra de NBT em " + nome(holder), stack.getTagCompound(), null);
                boolean plainSplash = item != com.akashic.modern.world.item.Items.POTION && potion.getEffects().isEmpty();
                // O 1.7.10 não separa as garrafas de arremessar sem efeito.
                if (!plainSplash) Prova.igual(
                    "conteúdo de " + stack + " " + stack.getItemDamage(),
                    stack.get(DataComponents.POTION_CONTENTS),
                    new PotionContents(holder));
            }
        ItemStack swiftness = ItemStacks.of(com.akashic.modern.world.item.Items.POTION);
        swiftness.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.SWIFTNESS));
        Prova.igual("dano da poção de velocidade", swiftness.getItemDamage(), 8194);

        ItemStack custom = new ItemStack(Items.potionitem, 1, 8194);
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        list.appendTag(new PotionEffect(5, 100, 1).writeCustomPotionEffectToNBT(new NBTTagCompound()));
        tag.setTag("CustomPotionEffects", list);
        custom.setTagCompound(tag);
        PotionContents contents = custom.get(DataComponents.POTION_CONTENTS);
        Prova.igual("efeitos avulsos", contents.customEffects(), List.of(new PotionEffect(5, 100, 1)));
        Prova.igual("poção trocada pelos avulsos", contents.potion(), Optional.empty());
        Prova.igual("dados soltos da garrafa", custom.get(DataComponents.CUSTOM_DATA), null);
        ItemStack copy = ItemStacks.of(com.akashic.modern.world.item.Items.POTION);
        copy.set(DataComponents.POTION_CONTENTS, contents);
        Prova.igual("efeitos avulsos copiados", copy.get(DataComponents.POTION_CONTENTS), contents);
    }
}
