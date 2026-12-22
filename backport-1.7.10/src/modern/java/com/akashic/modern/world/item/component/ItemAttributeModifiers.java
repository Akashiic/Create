package com.akashic.modern.world.item.component;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.BiConsumer;

import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.entity.EquipmentSlotGroup;
import com.akashic.modern.world.entity.ai.attributes.AttributeModifier;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

/** Mudanças de atributo que um item causa em quem o segura ou veste. */
public record ItemAttributeModifiers(List<Entry> modifiers, boolean showInTooltip) {

    public static final ItemAttributeModifiers EMPTY = new ItemAttributeModifiers(List.of(), true);
    public static final DecimalFormat ATTRIBUTE_MODIFIER_FORMAT = new DecimalFormat(
        "#.##",
        DecimalFormatSymbols.getInstance(Locale.ROOT));

    /** Nomes das mudanças que são a força e a velocidade do próprio item, e não um bônus. */
    public static final ResourceLocation BASE_ATTACK_DAMAGE_ID = new ResourceLocation("base_attack_damage");
    public static final ResourceLocation BASE_ATTACK_SPEED_ID = new ResourceLocation("base_attack_speed");

    /** Número que o 1.7.10 dá ao dano da arma: é a ele que a dica soma os encantamentos. */
    private static final UUID WEAPON_DAMAGE = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");

    private static final Codec<ItemAttributeModifiers> FULL_CODEC = RecordCodecBuilder.create(
        i -> i.group(
            Entry.CODEC.listOf()
                .fieldOf("modifiers")
                .forGetter(ItemAttributeModifiers::modifiers),
            Codec.BOOL.optionalFieldOf("show_in_tooltip", true)
                .forGetter(ItemAttributeModifiers::showInTooltip))
            .apply(i, ItemAttributeModifiers::new));
    public static final Codec<ItemAttributeModifiers> CODEC = Codec.withAlternative(
        FULL_CODEC,
        Entry.CODEC.listOf(),
        list -> new ItemAttributeModifiers(list, true));
    public static final StreamCodec<ByteBuf, ItemAttributeModifiers> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    /** O que a pilha faz na mão, seja o item do port, do jogo ou de outro mod. */
    public static ItemAttributeModifiers of(ItemStack stack) {
        ItemAttributeModifiers own = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (own != null) return own;
        Builder builder = builder();
        Multimap<String, net.minecraft.entity.ai.attributes.AttributeModifier> legacy = stack.getAttributeModifiers();
        for (IAttribute attribute : BuiltInRegistries.ATTRIBUTE)
            for (var modifier : legacy.get(attribute.getAttributeUnlocalizedName())) builder.add(
                BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute),
                AttributeModifier.of(modifier),
                EquipmentSlotGroup.MAINHAND);
        return builder.build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public void forEach(EquipmentSlot slot, BiConsumer<Holder<IAttribute>, AttributeModifier> action) {
        for (Entry entry : modifiers) if (entry.slot()
            .test(slot)) action.accept(entry.attribute(), entry.modifier());
    }

    /** Tabela no formato que o 1.7.10 pede ao item. */
    public Multimap<String, net.minecraft.entity.ai.attributes.AttributeModifier> toLegacy() {
        Multimap<String, net.minecraft.entity.ai.attributes.AttributeModifier> table = HashMultimap.create();
        for (Entry entry : modifiers) table.put(
            entry.attribute()
                .value()
                .getAttributeUnlocalizedName(),
            legacy(entry.modifier()));
        return table;
    }

    /** Só as mudanças que valem com o item neste lugar do corpo. */
    public Multimap<String, net.minecraft.entity.ai.attributes.AttributeModifier> toLegacy(EquipmentSlot slot) {
        return new ItemAttributeModifiers(
            modifiers.stream()
                .filter(
                    e -> e.slot()
                        .test(slot))
                .toList(),
            showInTooltip).toLegacy();
    }

    private static net.minecraft.entity.ai.attributes.AttributeModifier legacy(AttributeModifier modifier) {
        if (!modifier.is(BASE_ATTACK_DAMAGE_ID)) return modifier.toLegacy();
        return new net.minecraft.entity.ai.attributes.AttributeModifier(
            WEAPON_DAMAGE,
            "Weapon modifier",
            modifier.amount(),
            modifier.operation()
                .id());
    }

    public record Entry(Holder<IAttribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {

        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(
            i -> i.group(
                BuiltInRegistries.ATTRIBUTE.holderByNameCodec()
                    .fieldOf("type")
                    .forGetter(Entry::attribute),
                AttributeModifier.MAP_CODEC.forGetter(Entry::modifier),
                EquipmentSlotGroup.CODEC.optionalFieldOf("slot", EquipmentSlotGroup.ANY)
                    .forGetter(Entry::slot))
                .apply(i, Entry::new));
    }

    public static final class Builder {

        private final List<Entry> entries = new ArrayList<>();

        public Builder add(Holder<IAttribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
            entries.add(new Entry(attribute, modifier, slot));
            return this;
        }

        public ItemAttributeModifiers build() {
            return new ItemAttributeModifiers(List.copyOf(entries), true);
        }
    }
}
