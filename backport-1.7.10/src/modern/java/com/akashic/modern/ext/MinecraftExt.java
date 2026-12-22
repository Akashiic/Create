package com.akashic.modern.ext;

import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.Display;

import com.akashic.modern.blaze3d.platform.Window;
import com.akashic.modern.client.DeltaTracker;
import com.akashic.modern.client.color.block.BlockColors;
import com.akashic.modern.client.color.item.ItemColors;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.RenderBuffers;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.client.renderer.blockentity.BlockEntityRenderDispatcher;
import com.akashic.modern.client.renderer.entity.ItemRenderer;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

/** Métodos do jogo moderno acrescentados a {@link Minecraft}. */
public interface MinecraftExt {

    /** Implementado no mixin, porque o relógio é privado. */
    default DeltaTracker getTimer() {
        throw new AssertionError();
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
}
