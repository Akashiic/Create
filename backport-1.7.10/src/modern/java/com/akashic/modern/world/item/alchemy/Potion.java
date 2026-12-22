package com.akashic.modern.world.item.alchemy;

import java.util.List;
import java.util.Optional;

import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;

import com.akashic.modern.core.Holder;

/**
 * Poção com nome próprio. No 1.7.10 ela é só um número no dano do item, e os efeitos saem desse número: as durações são
 * as do 1.7.10, iguais às da garrafa que o jogador prepara no mesmo mundo.
 */
public class Potion {

    private final String name;
    private final int damage;
    private List<PotionEffect> effects;

    /**
     * @param name   nome sem "long_" nem "strong_", usado nos textos
     * @param damage dano da garrafa de beber
     */
    public Potion(String name, int damage) {
        this.name = name;
        this.damage = damage;
    }

    /** Dano da garrafa de beber que contém esta poção. */
    public int damage() {
        return damage;
    }

    public String name() {
        return name;
    }

    /** Não altere os efeitos devolvidos: copie antes de aplicar. */
    public synchronized List<PotionEffect> getEffects() {
        // Só na primeira consulta, porque os efeitos de outros mods podem entrar depois desta classe.
        if (effects == null) effects = effectsOf(damage);
        return effects;
    }

    @SuppressWarnings("unchecked")
    static List<PotionEffect> effectsOf(int damage) {
        List<PotionEffect> found = PotionHelper.getPotionEffects(damage, false);
        return found == null ? List.of() : List.copyOf(found);
    }

    public boolean hasInstantEffects() {
        for (PotionEffect e : getEffects())
            if (net.minecraft.potion.Potion.potionTypes[e.getPotionID()].isInstant()) return true;
        return false;
    }

    /** Chave do texto com o nome da poção. */
    public static String getName(Optional<Holder<Potion>> potion, String prefix) {
        return prefix + potion.map(
            p -> p.value()
                .name())
            .orElse("empty");
    }
}
