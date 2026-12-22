package com.akashic.modern.world.item.enchantment;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.ItemComponents;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.tags.TagKey;

/**
 * Que encantamento cabe em cada item do port. O 1.7.10 decide pela classe do item; o jogo moderno, por tags que o
 * Create preenche, e o item ainda pode recusar.
 */
public final class EnchantmentRules {

    private static final Map<String, TagKey<Item>> SUPPORTED = new HashMap<>();
    /** Os que na mesa saem só para alguns dos itens que os aceitam na bigorna. */
    private static final Map<String, TagKey<Item>> PRIMARY = new HashMap<>();
    /** Ligado enquanto a pergunta é feita ao próprio encantamento, para ela não voltar para cá. */
    private static final ThreadLocal<Boolean> ASKING = ThreadLocal.withInitial(() -> false);

    static {
        put(SUPPORTED, "armor", "protection", "fire_protection", "blast_protection", "projectile_protection", "thorns");
        put(SUPPORTED, "foot_armor", "feather_falling", "frost_walker");
        put(SUPPORTED, "head_armor", "respiration", "aqua_affinity");
        put(SUPPORTED, "sharp_weapon", "sharpness");
        put(SUPPORTED, "weapon", "smite", "bane_of_arthropods");
        put(SUPPORTED, "sword", "knockback", "looting");
        put(SUPPORTED, "fire_aspect", "fire_aspect");
        put(SUPPORTED, "mining", "efficiency");
        put(SUPPORTED, "mining_loot", "silk_touch", "fortune");
        put(SUPPORTED, "durability", "unbreaking", "mending");
        put(SUPPORTED, "bow", "power", "punch", "flame", "infinity");
        put(SUPPORTED, "fishing", "luck_of_the_sea", "lure");
        put(PRIMARY, "chest_armor", "thorns");
        put(PRIMARY, "sword", "sharpness", "smite", "bane_of_arthropods", "fire_aspect");
    }

    private EnchantmentRules() {}

    private static void put(Map<String, TagKey<Item>> table, String tag, String... enchantments) {
        TagKey<Item> key = TagKey.create(Registries.ITEM, new ResourceLocation("enchantable/" + tag));
        for (String e : enchantments) table.put(e, key);
    }

    /** Se quem responde por este item são as regras do port, e não as do 1.7.10. */
    public static boolean applyTo(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemComponents.Defaults && !ASKING.get();
    }

    /** Resposta do item, que por padrão consulta {@link Enchantment#canEnchant}. */
    public static boolean supports(net.minecraft.enchantment.Enchantment enchantment, ItemStack stack) {
        return stack.getItem()
            .supportsEnchantment(stack, holder(enchantment));
    }

    public static boolean isPrimary(net.minecraft.enchantment.Enchantment enchantment, ItemStack stack) {
        TagKey<Item> primary = vanilla(PRIMARY, Enchantment.of(enchantment));
        return supports(enchantment, stack) && (primary == null || stack.is(primary));
    }

    public static Holder<Enchantment> holder(net.minecraft.enchantment.Enchantment enchantment) {
        return BuiltInRegistries.ENCHANTMENT.wrapAsHolder(Enchantment.of(enchantment));
    }

    static boolean canEnchant(Enchantment enchantment, ItemStack stack) {
        TagKey<Item> supported = applyTo(stack) ? vanilla(SUPPORTED, enchantment) : null;
        if (supported != null) return stack.is(supported);
        // Encantamentos de outros mods e os do Create sabem responder sozinhos.
        boolean before = ASKING.get();
        ASKING.set(true);
        try {
            return enchantment.legacy()
                .canApply(stack);
        } finally {
            ASKING.set(before);
        }
    }

    private static TagKey<Item> vanilla(Map<String, TagKey<Item>> table, Enchantment enchantment) {
        ResourceLocation name = EnchantmentRegistry.INSTANCE.getKey(enchantment);
        return name.getResourceDomain()
            .equals("minecraft") ? table.get(name.getResourcePath()) : null;
    }
}
