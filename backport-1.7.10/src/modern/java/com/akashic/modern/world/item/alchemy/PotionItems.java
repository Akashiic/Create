package com.akashic.modern.world.item.alchemy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionEffect;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.ItemComponents;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.item.Items;

/**
 * O conteúdo de uma garrafa de poção do 1.7.10, lido do dano e do NBT dela, e gravado de volta do mesmo jeito que o jogo
 * grava. Assim uma poção que passou por um cano empilha e funciona como a que saiu do suporte de poções.
 */
public final class PotionItems {

    private static final int DRINKABLE = 8192, SPLASH = 16384;
    /** Bits que dizem o tipo do efeito. */
    private static final int KIND = 15;
    private static final String EFFECTS = "CustomPotionEffects", COLOR = "CustomPotionColor";

    /** Liga o dado POTION_CONTENTS à garrafa do 1.7.10. */
    public static final ItemComponents.Bridge<PotionContents> BRIDGE = new ItemComponents.Bridge<>() {

        @Override
        public PotionContents read(ItemStack stack) {
            return stack.getItem() instanceof ItemPotion ? PotionItems.read(stack) : null;
        }

        @Override
        public void write(ItemStack stack, PotionContents value) {
            if (stack.getItem() instanceof ItemPotion) PotionItems.write(stack, value);
        }
    };

    private PotionItems() {}

    public static boolean isSplash(ItemStack stack) {
        return stack.getItem() instanceof ItemPotion && ItemPotion.isSplash(stack.getItemDamage());
    }

    /**
     * Item que o jogo moderno usaria para esta garrafa. A de beber e a de arremessar são o mesmo item no 1.7.10, então
     * comparar {@code stack.getItem()} com {@link Items#SPLASH_POTION} nunca daria certo.
     */
    public static Item kind(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.POTION && isSplash(stack) ? Items.SPLASH_POTION : item;
    }

    public static PotionContents read(ItemStack stack) {
        int damage = stack.getItemDamage();
        Optional<Holder<Potion>> potion = named(damage);
        // Efeitos que o número junta de um jeito sem nome moderno, como o nível II alongado, vão como efeitos avulsos.
        List<PotionEffect> custom = potion.isPresent() ? List.of() : Potion.effectsOf(drinkable(damage));
        NBTTagCompound tag = stack.getTagCompound();
        Optional<Integer> color = tag != null && tag.hasKey(COLOR, 99) ? Optional.of(tag.getInteger(COLOR))
            : Optional.empty();
        if (tag != null && tag.hasKey(EFFECTS, 9)) {
            // No 1.7.10 esta lista toma o lugar dos efeitos do número, em vez de se somar a eles.
            custom = new ArrayList<>();
            NBTTagList list = tag.getTagList(EFFECTS, 10);
            for (int i = 0; i < list.tagCount(); i++) {
                PotionEffect effect = PotionEffect.readCustomPotionEffectFromNBT(list.getCompoundTagAt(i));
                if (effect != null) custom.add(effect);
            }
            List<PotionEffect> own = potion.map(
                p -> p.value()
                    .getEffects())
                .orElse(List.of());
            // Só com o bit de beber ou de arremessar, a garrafa não tem outra poção além dos avulsos.
            boolean bare = damage != 0 && (damage & ~(DRINKABLE | SPLASH)) == 0;
            if (!bare && custom.containsAll(own)) custom.removeAll(own);
            else potion = Optional.empty();
        }
        return new PotionContents(potion, color, custom);
    }

    public static void write(ItemStack stack, PotionContents contents) {
        PotionContents value = contents == null ? PotionContents.EMPTY : contents;
        List<PotionEffect> custom = value.customEffects();
        // Sem o bit de beber, uma garrafa com efeitos avulsos se chamaria "garrafa de água".
        int damage = value.potion()
            .map(
                p -> p.value()
                    .damage())
            .orElse(custom.isEmpty() ? 0 : DRINKABLE);
        stack.setItemDamage(isSplash(stack) ? damage & ~DRINKABLE | SPLASH : damage);

        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) tag = new NBTTagCompound();
        tag.removeTag(EFFECTS);
        tag.removeTag(COLOR);
        if (!custom.isEmpty()) {
            NBTTagList list = new NBTTagList();
            for (PotionEffect e : value.getAllEffects())
                list.appendTag(e.writeCustomPotionEffectToNBT(new NBTTagCompound()));
            tag.setTag(EFFECTS, list);
        }
        if (value.customColor()
            .isPresent()) tag.setInteger(
                COLOR,
                value.customColor()
                    .get());
        stack.setTagCompound(tag.hasNoTags() ? null : tag);
    }

    /** O mesmo conteúdo em garrafa de beber. A de arremessar daria efeitos mais curtos. */
    private static int drinkable(int damage) {
        return damage & ~SPLASH | DRINKABLE;
    }

    /** Poção com nome que tem o conteúdo deste dano, ou vazio se os efeitos dele não formam nenhuma. */
    static Optional<Holder<Potion>> named(int damage) {
        Potions.bootstrap();
        if (damage == 0) return Optional.of(Potions.WATER);
        List<PotionEffect> effects = Potion.effectsOf(drinkable(damage));
        if (effects.isEmpty()) {
            if ((damage & KIND) == 0 && (damage & 16) != 0) return Optional.of(Potions.AWKWARD);
            return Optional.of((damage & KIND) == 0 && (damage & 32) != 0 ? Potions.THICK : Potions.MUNDANE);
        }
        for (Potion p : BuiltInRegistries.POTION) if (p.getEffects()
            .equals(effects)) return Optional.of(BuiltInRegistries.POTION.wrapAsHolder(p));
        return Optional.empty();
    }
}
