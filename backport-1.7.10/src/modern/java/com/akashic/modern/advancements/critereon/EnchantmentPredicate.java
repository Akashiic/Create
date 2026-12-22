package com.akashic.modern.advancements.critereon;

import java.util.Optional;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.HolderSet;
import com.akashic.modern.core.RegistryCodecs;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.item.enchantment.ItemEnchantments;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Um encantamento que o item precisa ter. Sem {@code enchantments}, vale qualquer um. */
public record EnchantmentPredicate(Optional<HolderSet<Enchantment>> enchantments, MinMaxBounds.Ints level) {

    public static final Codec<EnchantmentPredicate> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            RegistryCodecs.homogeneousList(Registries.ENCHANTMENT)
                .optionalFieldOf("enchantments")
                .forGetter(EnchantmentPredicate::enchantments),
            MinMaxBounds.Ints.CODEC.optionalFieldOf("levels", MinMaxBounds.Ints.ANY)
                .forGetter(EnchantmentPredicate::level))
            .apply(i, EnchantmentPredicate::new));

    public boolean containedIn(ItemEnchantments found) {
        if (enchantments.isEmpty()) return !found.isEmpty() && (level.equals(MinMaxBounds.Ints.ANY) || found.keySet()
            .stream()
            .anyMatch(e -> level.matches(found.getLevel(e))));
        for (Holder<Enchantment> e : enchantments.get()) {
            int has = found.getLevel(e);
            if (has > 0 && level.matches(has)) return true;
        }
        return false;
    }
}
