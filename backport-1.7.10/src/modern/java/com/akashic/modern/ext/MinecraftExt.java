package com.akashic.modern.ext;

import java.util.Locale;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.Display;

import com.akashic.modern.Util;
import com.akashic.modern.blaze3d.pipeline.RenderTarget;
import com.akashic.modern.blaze3d.platform.Window;
import com.akashic.modern.client.DeltaTracker;
import com.akashic.modern.client.color.block.BlockColors;
import com.akashic.modern.client.color.item.ItemColors;
import com.akashic.modern.client.KeyboardHandler;
import com.akashic.modern.client.MouseHandler;
import com.akashic.modern.client.gui.Gui;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.GameRenderer;
import com.akashic.modern.client.renderer.MainRenderTarget;
import com.akashic.modern.client.renderer.RenderBuffers;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.client.renderer.blockentity.BlockEntityRenderDispatcher;
import com.akashic.modern.client.renderer.entity.EntityRenderDispatcher;
import com.akashic.modern.client.renderer.entity.ItemRenderer;
import com.akashic.modern.client.sounds.SoundManager;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

/** Métodos do jogo moderno acrescentados a {@link Minecraft}. */
public interface MinecraftExt {

    boolean ON_OSX = Util.getPlatform() == Util.OS.OSX;

    /** Implementado no mixin, porque o relógio é privado. */
    default DeltaTracker getTimer() {
        throw new AssertionError();
    }

    /** Ticks até o próximo soco no ar valer. Implementado no mixin. */
    default void setMissTime(int ticks) {
        throw new AssertionError();
    }

    default SoundManager getSoundManager() {
        return SoundManager.of(((Minecraft) this).getSoundHandler());
    }

    default boolean isPaused() {
        return ((Minecraft) this).isGamePaused();
    }

    /** O que o jogador está mirando, ou {@code null} fora de um mundo. */
    default HitResult getHitResult() {
        MovingObjectPosition hit = ((Minecraft) this).objectMouseOver;
        if (hit == null) return null;
        return switch (hit.typeOfHit) {
            case BLOCK -> BlockHitResult.of(hit);
            case ENTITY -> EntityHitResult.of(hit);
            case MISS -> BlockHitResult
                .miss(hit.hitVec == null ? Vec3.ZERO : Vec3.of(hit.hitVec), Direction.UP, BlockPos.of(hit));
        };
    }

    default Entity getCameraEntity() {
        return ((Minecraft) this).renderViewEntity;
    }

    default Window getWindow() {
        return Window.INSTANCE;
    }

    default boolean isWindowActive() {
        return Display.isActive();
    }

    default boolean hasSingleplayerServer() {
        return ((Minecraft) this).isIntegratedServerRunning();
    }

    default NetHandlerPlayClient getConnection() {
        return ((Minecraft) this).getNetHandler();
    }

    default BlockRenderDispatcher getBlockRenderer() {
        return BlockRenderDispatcher.INSTANCE;
    }

    default ItemRenderer getItemRenderer() {
        return ItemRenderer.INSTANCE;
    }

    default EntityRenderDispatcher getEntityRenderDispatcher() {
        return EntityRenderDispatcher.INSTANCE;
    }

    default BlockEntityRenderDispatcher getBlockEntityRenderDispatcher() {
        return BlockEntityRenderDispatcher.INSTANCE;
    }

    default BlockColors getBlockColors() {
        return BlockColors.INSTANCE;
    }

    default ItemColors getItemColors() {
        return ItemColors.INSTANCE;
    }

    default RenderBuffers renderBuffers() {
        return RenderBuffers.INSTANCE;
    }

    /** Procura texturas no atlas de blocos, o único que o port usa. */
    default Function<ResourceLocation, TextureAtlasSprite> getTextureAtlas(ResourceLocation atlas) {
        return name -> ModelManager.INSTANCE.getSprite(name.toString());
    }

    default void execute(Runnable task) {
        Minecraft self = (Minecraft) this;
        if (self.func_152345_ab()) task.run();
        else self.func_152344_a(task);
    }

    default GameRenderer getGameRenderer() {
        return GameRenderer.INSTANCE;
    }

    default RenderTarget getMainRenderTarget() {
        return MainRenderTarget.get();
    }

    default MouseHandler mouseHandler() {
        return MouseHandler.INSTANCE;
    }

    default KeyboardHandler keyboardHandler() {
        return KeyboardHandler.INSTANCE;
    }

    default Gui gui() {
        return Gui.INSTANCE;
    }

    /** Deixa para o próximo tick do cliente. */
    default void tell(Runnable task) {
        ((Minecraft) this).func_152344_a(task);
    }

    /** O idioma escolhido, para partir linhas e escrever números. */
    default Locale getLocale() {
        String[] parts = ((Minecraft) this).getLanguageManager()
            .getCurrentLanguage()
            .getLanguageCode()
            .split("_", 2);
        return parts.length == 1 ? new Locale(parts[0]) : new Locale(parts[0], parts[1]);
    }

    /** Troca o que o jogador está mirando até o próximo quadro. */
    default void setHitResult(EntityHitResult hit) {
        ((Minecraft) this).objectMouseOver = new MovingObjectPosition(
            hit.getEntity(),
            hit.getLocation()
                .toLegacy());
    }

    default void setHitResult(BlockHitResult hit) {
        ((Minecraft) this).objectMouseOver = hit.toLegacy();
    }
}
