package com.akashic.modern.world.effect;

import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;

/** O brilho em volta das criaturas, que o 1.7.10 não tem. Só marca quem o carrega; o contorno é desenhado no cliente. */
public final class GlowingEffect extends Potion {

    private GlowingEffect(int id) {
        super(id, false, 0x94A061);
        setPotionName("effect.minecraft.glowing");
        setEffectiveness(1);
    }

    /** Ocupa o maior número livre, longe dos que os outros mods costumam escolher. */
    static Holder<Potion> register() {
        int id = Potion.potionTypes.length - 1;
        while (id > 0 && Potion.potionTypes[id] != null) id--;
        if (id == 0) throw new IllegalStateException("Não sobrou número para o efeito de brilho");
        Potion effect = new GlowingEffect(id);
        BuiltInRegistries.MOB_EFFECT.add(new ResourceLocation("glowing"), effect);
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect);
    }

    @Override
    public boolean hasStatusIcon() {
        return false;
    }
}
