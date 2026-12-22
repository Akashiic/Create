package com.akashic.modern.world.effect;

import java.io.IOException;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** O brilho em volta das criaturas, que o 1.7.10 não tem. Só marca quem o carrega; o contorno é desenhado no cliente. */
public final class GlowingEffect extends Potion {

    private static final ResourceLocation ICON = new ResourceLocation("modern", "textures/mob_effect/glowing.png");

    private GlowingEffect(int id) {
        super(id, false, 0x94A061);
        setPotionName("effect.minecraft.glowing");
        setEffectiveness(1);
    }

    /**
     * Ocupa o maior número livre, longe dos que os outros mods costumam escolher. Fica no primeiro byte mesmo com a
     * tabela aumentada, porque nem todo caminho do jogo e dos mods guarda mais que isso.
     */
    static Holder<Potion> register() {
        int id = Math.min(Potion.potionTypes.length, 256) - 1;
        while (id > 0 && Potion.potionTypes[id] != null) id--;
        if (id == 0) throw new IllegalStateException("Não sobrou número para o efeito de brilho");
        Potion effect = new GlowingEffect(id);
        BuiltInRegistries.MOB_EFFECT.add(new ResourceLocation("glowing"), effect);
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect);
    }

    /** O ícone dos efeitos do 1.7.10 vem de uma folha só; o deste é um arquivo do jogo moderno. */
    @Override
    public boolean hasStatusIcon() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
        try {
            mc.getResourceManager()
                .getResource(ICON);
        } catch (IOException noModernTextures) {
            return;
        }
        mc.getTextureManager()
            .bindTexture(ICON);
        GL11.glColor4f(1, 1, 1, 1);
        Gui.func_146110_a(x + 6, y + 7, 0, 0, 18, 18, 18, 18);
    }
}
