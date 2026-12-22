package com.akashic.modern.client.renderer.entity;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.culling.Frustum;
import com.akashic.modern.world.entity.EntityState;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.PortEntity;

import cpw.mods.fml.client.registry.RenderingRegistry;

/**
 * Renderizadores por tipo de entidade. O 1.7.10 os procura pela classe, então as entidades do port têm todas o mesmo,
 * que é este, e ele repassa para o do tipo.
 */
public final class EntityRenderers extends Render {

    private static final Map<EntityType<?>, EntityRendererProvider<?>> PROVIDERS = new IdentityHashMap<>();
    private static final Map<EntityType<?>, EntityRenderer<?>> RENDERERS = new IdentityHashMap<>();

    private final MultiBufferSource.BufferSource buffer = MultiBufferSource.immediate();

    private EntityRenderers() {}

    /** @param entityClasses classes mãe das entidades do port */
    @SafeVarargs
    public static void init(Class<? extends Entity>... entityClasses) {
        EntityRenderers bridge = new EntityRenderers();
        for (Class<? extends Entity> type : entityClasses)
            RenderingRegistry.registerEntityRenderingHandler(type, bridge);
        EntityState.renderCheck = (entity, x, y, z) -> {
            EntityRenderer<Entity> renderer = get(entity);
            return renderer != null && renderer.shouldRender(entity, Frustum.current(), x, y, z);
        };
    }

    public static <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        PROVIDERS.put(type, provider);
        RENDERERS.remove(type);
    }

    /** O renderizador de uma entidade do port, ou {@code null} se o tipo não tiver. */
    static <T extends Entity> EntityRenderer<T> get(T entity) {
        return get(((PortEntity) entity).modernType());
    }

    @SuppressWarnings("unchecked")
    static <T extends Entity> EntityRenderer<T> get(EntityType<?> type) {
        EntityRenderer<?> renderer = RENDERERS.get(type);
        if (renderer == null) {
            EntityRendererProvider<?> provider = PROVIDERS.get(type);
            if (provider == null) return null;
            RENDERERS.put(type, renderer = provider.create(new EntityRendererProvider.Context()));
        }
        return (EntityRenderer<T>) renderer;
    }

    static Iterable<EntityType<?>> types() {
        return PROVIDERS.keySet();
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityRenderer<Entity> renderer = get(entity);
        if (renderer == null) return;
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        try {
            EntityRenderDispatcher.INSTANCE.render(
                entity,
                0,
                0,
                0,
                yaw,
                partialTicks,
                new PoseStack(),
                buffer,
                renderer.getPackedLightCoords(entity, partialTicks));
        } finally {
            buffer.endBatch();
            GL11.glPopMatrix();
        }
    }

    @Override
    public void doRenderShadowAndFire(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityRenderer<Entity> renderer = get(entity);
        if (renderer == null) return;
        shadowSize = renderer.getShadowRadius(entity);
        shadowOpaque = renderer.shadowStrength;
        super.doRenderShadowAndFire(entity, x, y, z, yaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityRenderer<Entity> renderer = get(entity);
        return renderer == null ? null : renderer.getTextureLocation(entity);
    }

    static RenderManager manager() {
        return RenderManager.instance;
    }
}
