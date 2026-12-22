package com.akashic.modern.mixin.advancement;

import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.AchievementPage;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.advancements.AdvancementPage;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Desenha o fundo da página de progressos com a textura dela, em vez das pedras e minérios das conquistas. */
@Mixin(GuiAchievements.class)
public abstract class AchievementScreenMixin {

    @Shadow(remap = false)
    private int currentPage;

    @WrapOperation(
        method = "func_146552_b",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V",
            ordinal = 0))
    private void create$background(TextureManager textures, ResourceLocation location, Operation<Void> original) {
        ResourceLocation background = create$ownBackground();
        original.call(textures, background == null ? location : background);
    }

    @WrapOperation(
        method = "func_146552_b",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/achievement/GuiAchievements;drawTexturedModelRectFromIcon(IILnet/minecraft/util/IIcon;II)V"))
    private void create$tile(GuiAchievements self, int x, int y, IIcon icon, int width, int height,
        Operation<Void> original) {
        if (create$ownBackground() == null) {
            original.call(self, x, y, icon, width, height);
            return;
        }
        GL11.glColor4f(1, 1, 1, 1);
        GuiAchievements.func_146110_a(x, y, 0, 0, width, height, 16, 16);
    }

    private ResourceLocation create$ownBackground() {
        return currentPage >= 0 && AchievementPage.getAchievementPage(currentPage) instanceof AdvancementPage page
            ? page.background()
            : null;
    }
}
