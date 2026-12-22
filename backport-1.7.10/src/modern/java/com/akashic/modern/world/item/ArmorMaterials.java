package com.akashic.modern.world.item;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import net.minecraft.item.ItemArmor;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.EnumHelper;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.world.item.crafting.Ingredient;

/** Materiais do jogo moderno que o 1.7.10 não tem. */
public final class ArmorMaterials {

    private static final Map<ResourceLocation, ItemArmor.ArmorMaterial> LEGACY = new ConcurrentHashMap<>();

    public static final Holder<ArmorMaterial> NETHERITE = register(
        "netherite",
        Map.of(
            ArmorSlots.Type.HELMET,
            3,
            ArmorSlots.Type.CHESTPLATE,
            8,
            ArmorSlots.Type.LEGGINGS,
            6,
            ArmorSlots.Type.BOOTS,
            3,
            ArmorSlots.Type.BODY,
            11),
        15,
        SoundEvents.ARMOR_EQUIP_NETHERITE,
        3,
        0.1F,
        () -> Ingredient.of(Flattening.itemHandle("netherite_ingot")));

    private ArmorMaterials() {}

    private static Holder<ArmorMaterial> register(String name, Map<ArmorSlots.Type, Integer> defense,
        int enchantmentValue, Holder<SoundEvent> sound, float toughness, float knockbackResistance,
        Supplier<Ingredient> repair) {
        ResourceLocation id = new ResourceLocation(name);
        ArmorMaterial material = new ArmorMaterial(
            defense,
            enchantmentValue,
            sound,
            repair,
            List.of(new ArmorMaterial.Layer(id)),
            toughness,
            knockbackResistance);
        BuiltInRegistries.ARMOR_MATERIAL.add(id, material);
        return BuiltInRegistries.ARMOR_MATERIAL.wrapAsHolder(material);
    }

    /**
     * Material do 1.7.10 com a mesma proteção. O construtor de {@link ItemArmor} já precisa dele, então o material tem de
     * ser registrado antes dos itens. A durabilidade vem das propriedades do item.
     */
    public static ItemArmor.ArmorMaterial toLegacy(Holder<ArmorMaterial> holder) {
        ArmorMaterial material = holder.value();
        ResourceLocation id = BuiltInRegistries.ARMOR_MATERIAL.getKey(material);
        if (id == null) throw new IllegalStateException("Material de armadura sem registro: " + material);
        return LEGACY.computeIfAbsent(
            id,
            k -> EnumHelper.addArmorMaterial(
                (k.getResourceDomain() + "_" + k.getResourcePath()).toUpperCase(Locale.ROOT),
                0,
                new int[] { material.getDefense(ArmorSlots.Type.HELMET), material.getDefense(ArmorSlots.Type.CHESTPLATE),
                    material.getDefense(ArmorSlots.Type.LEGGINGS), material.getDefense(ArmorSlots.Type.BOOTS) },
                material.enchantmentValue()));
    }
}
