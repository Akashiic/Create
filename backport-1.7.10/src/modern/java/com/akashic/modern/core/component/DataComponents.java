package com.akashic.modern.core.component;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentSerialization;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.util.ExtraCodecs;
import com.akashic.modern.util.Unit;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.JukeboxPlayable;
import com.akashic.modern.world.item.alchemy.PotionContents;
import com.akashic.modern.world.item.armortrim.ArmorTrim;
import com.akashic.modern.world.item.component.CustomData;
import com.akashic.modern.world.item.component.DyedItemColor;
import com.akashic.modern.world.item.component.FireworkExplosion;
import com.akashic.modern.world.item.component.Fireworks;
import com.akashic.modern.world.item.component.ItemAttributeModifiers;
import com.akashic.modern.world.item.component.ItemContainerContents;
import com.akashic.modern.world.item.component.ItemLore;
import com.akashic.modern.world.item.component.SeededContainerLoot;
import com.akashic.modern.world.item.component.SuspiciousStewEffects;
import com.akashic.modern.world.item.component.Unbreakable;
import com.akashic.modern.world.item.component.WritableBookContent;
import com.akashic.modern.world.item.component.WrittenBookContent;
import com.akashic.modern.world.item.enchantment.ItemEnchantments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

/**
 * Os dados de item do próprio jogo. Os que o 1.7.10 já guardava de outro jeito são lidos e gravados no lugar antigo, por
 * {@link LegacyItemData}, para valerem também para o jogo e para os outros mods.
 */
public final class DataComponents {

    /** Todo o NBT do item que não tem um tipo próprio. */
    public static final DataComponentType<CustomData> CUSTOM_DATA = register(
        "custom_data",
        CustomData.CODEC,
        CustomData.STREAM_CODEC);
    public static final DataComponentType<Integer> MAX_STACK_SIZE = register(
        "max_stack_size",
        ExtraCodecs.intRange(1, 99),
        ByteBufCodecs.VAR_INT);
    public static final DataComponentType<Integer> MAX_DAMAGE = register(
        "max_damage",
        ExtraCodecs.POSITIVE_INT,
        ByteBufCodecs.VAR_INT);
    /** No 1.7.10 é também o metadata, que separa itens diferentes. */
    public static final DataComponentType<Integer> DAMAGE = register(
        "damage",
        ExtraCodecs.NON_NEGATIVE_INT,
        ByteBufCodecs.VAR_INT);
    public static final DataComponentType<Unbreakable> UNBREAKABLE = register(
        "unbreakable",
        Unbreakable.CODEC,
        Unbreakable.STREAM_CODEC);
    public static final DataComponentType<Component> CUSTOM_NAME = register(
        "custom_name",
        Codec.withAlternative(ComponentSerialization.FLAT_CODEC, ComponentSerialization.CODEC),
        ComponentSerialization.STREAM_CODEC);
    public static final DataComponentType<ItemLore> LORE = register("lore", ItemLore.CODEC, ItemLore.STREAM_CODEC);
    public static final DataComponentType<ItemEnchantments> ENCHANTMENTS = register(
        "enchantments",
        ItemEnchantments.CODEC,
        ItemEnchantments.STREAM_CODEC);
    public static final DataComponentType<ItemEnchantments> STORED_ENCHANTMENTS = register(
        "stored_enchantments",
        ItemEnchantments.CODEC,
        ItemEnchantments.STREAM_CODEC);
    /** Só de leitura: a comida de cada item é fixa. */
    public static final DataComponentType<FoodProperties> FOOD = register("food", null, null);
    public static final DataComponentType<Unit> FIRE_RESISTANT = register(
        "fire_resistant",
        MapCodec.unit(Unit.INSTANCE).codec(),
        StreamCodec.unit(Unit.INSTANCE));
    public static final DataComponentType<DyedItemColor> DYED_COLOR = register(
        "dyed_color",
        DyedItemColor.CODEC,
        DyedItemColor.STREAM_CODEC);
    public static final DataComponentType<PotionContents> POTION_CONTENTS = register(
        "potion_contents",
        PotionContents.CODEC,
        PotionContents.STREAM_CODEC);
    public static final DataComponentType<SuspiciousStewEffects> SUSPICIOUS_STEW_EFFECTS = register(
        "suspicious_stew_effects",
        SuspiciousStewEffects.CODEC,
        SuspiciousStewEffects.STREAM_CODEC);
    public static final DataComponentType<WritableBookContent> WRITABLE_BOOK_CONTENT = register(
        "writable_book_content",
        WritableBookContent.CODEC,
        WritableBookContent.STREAM_CODEC);
    public static final DataComponentType<WrittenBookContent> WRITTEN_BOOK_CONTENT = register(
        "written_book_content",
        WrittenBookContent.CODEC,
        WrittenBookContent.STREAM_CODEC);
    public static final DataComponentType<CustomData> BLOCK_ENTITY_DATA = register(
        "block_entity_data",
        CustomData.CODEC,
        CustomData.STREAM_CODEC);
    public static final DataComponentType<CustomData> BUCKET_ENTITY_DATA = register(
        "bucket_entity_data",
        CustomData.CODEC,
        CustomData.STREAM_CODEC);
    public static final DataComponentType<JukeboxPlayable> JUKEBOX_PLAYABLE = register(
        "jukebox_playable",
        JukeboxPlayable.CODEC,
        null);
    public static final DataComponentType<FireworkExplosion> FIREWORK_EXPLOSION = register(
        "firework_explosion",
        FireworkExplosion.CODEC,
        FireworkExplosion.STREAM_CODEC);
    public static final DataComponentType<Fireworks> FIREWORKS = register(
        "fireworks",
        Fireworks.CODEC,
        Fireworks.STREAM_CODEC);
    public static final DataComponentType<ItemContainerContents> CONTAINER = register(
        "container",
        ItemContainerContents.CODEC,
        ItemContainerContents.STREAM_CODEC);
    public static final DataComponentType<SeededContainerLoot> CONTAINER_LOOT = register(
        "container_loot",
        SeededContainerLoot.CODEC,
        null);

    public static final DataComponentType<ItemAttributeModifiers> ATTRIBUTE_MODIFIERS = register(
        "attribute_modifiers",
        ItemAttributeModifiers.CODEC,
        ItemAttributeModifiers.STREAM_CODEC);
    /** O 1.7.10 não desenha enfeites de armadura; o dado só fica guardado no item. */
    public static final DataComponentType<ArmorTrim> TRIM = register("trim", ArmorTrim.CODEC, ArmorTrim.STREAM_CODEC);

    static {
        LegacyItemData.install();
    }

    private DataComponents() {}

    private static <T> DataComponentType<T> register(String name, Codec<T> codec,
        StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        DataComponentType<T> type = DataComponentType.<T>builder()
            .persistent(codec)
            .networkSynchronized(streamCodec)
            .build();
        BuiltInRegistries.DATA_COMPONENT_TYPE.add(new ResourceLocation(name), type);
        return type;
    }

    /** Usado por quem só precisa garantir que os tipos existem. */
    public static void init() {}
}
