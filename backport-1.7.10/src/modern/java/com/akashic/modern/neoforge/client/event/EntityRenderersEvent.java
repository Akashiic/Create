package com.akashic.modern.neoforge.client.event;

import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.client.renderer.blockentity.BlockEntityRendererProvider;
import com.akashic.modern.client.renderer.blockentity.BlockEntityRenderers;
import com.akashic.modern.client.renderer.entity.EntityRenderDispatcher;
import com.akashic.modern.client.renderer.entity.EntityRenderer;
import com.akashic.modern.client.renderer.entity.EntityRendererProvider;
import com.akashic.modern.client.renderer.entity.EntityRenderers;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.level.block.entity.BlockEntityType;

public abstract class EntityRenderersEvent extends Event implements IModBusEvent {

    /** Hora de registrar os renderizadores. */
    public static class RegisterRenderers extends EntityRenderersEvent {

        public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type,
            EntityRendererProvider<T> provider) {
            EntityRenderers.register(type, provider);
        }

        public <T extends TileEntity> void registerBlockEntityRenderer(BlockEntityType<? extends T> type,
            BlockEntityRendererProvider<T> provider) {
            BlockEntityRenderers.register(type, provider);
        }
    }

    /** Hora de pôr camadas a mais nos renderizadores que já existem. */
    public static class AddLayers extends EntityRenderersEvent {

        public Set<EntityType<?>> getEntityTypes() {
            return EntityRenderDispatcher.INSTANCE.getRenderers()
                .keySet();
        }

        public EntityRenderer<?> getRenderer(EntityType<?> type) {
            return EntityRenderDispatcher.INSTANCE.getRenderers()
                .get(type);
        }

        public Set<String> getSkins() {
            return EntityRenderDispatcher.INSTANCE.getSkinMap()
                .keySet();
        }

        public EntityRenderer<? extends EntityPlayer> getSkin(String skin) {
            return EntityRenderDispatcher.INSTANCE.getSkinMap()
                .get(skin);
        }

        public EntityRendererProvider.Context getContext() {
            return new EntityRendererProvider.Context();
        }
    }
}
