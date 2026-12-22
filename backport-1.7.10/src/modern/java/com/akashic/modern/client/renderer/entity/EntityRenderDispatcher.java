package com.akashic.modern.client.renderer.entity;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.joml.Quaternionf;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.Camera;
import com.akashic.modern.client.renderer.ItemInHandRenderer;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.culling.Frustum;
import com.akashic.modern.client.renderer.entity.player.PlayerRenderer;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.PortEntity;
import com.akashic.modern.world.phys.Vec3;

/** Acha e chama o renderizador de qualquer entidade, seja do port ou do 1.7.10. */
public final class EntityRenderDispatcher {

    public static final EntityRenderDispatcher INSTANCE = new EntityRenderDispatcher();

    private final Map<Render, EntityRenderer<?>> legacy = new IdentityHashMap<>();
    /** Posto por quem desenha com outra câmera, como as cenas do Ponder. */
    private Quaternionf orientation;

    private EntityRenderDispatcher() {}

    /** @return {@code null} se ninguém desenha a entidade */
    @SuppressWarnings("unchecked")
    public <T extends Entity> EntityRenderer<? super T> getRenderer(T entity) {
        if (entity instanceof PortEntity) return EntityRenderers.get(entity);
        return (EntityRenderer<? super T>) wrap(EntityRenderers.manager().getEntityRenderObject(entity));
    }

    private EntityRenderer<?> wrap(Render render) {
        if (render == null) return null;
        return legacy.computeIfAbsent(render, r -> {
            if (r instanceof RenderPlayer player) return new PlayerRenderer(player);
            if (r instanceof RendererLivingEntity living) return new LivingEntityRenderer<>(living);
            return new LegacyEntityRenderer<>(r);
        });
    }

    /** @return {@code null} se ninguém pediu {@code render} até agora, e então ele não tem camadas */
    public EntityRenderer<?> findWrapped(Render render) {
        return legacy.get(render);
    }

    /** No 1.7.10 todos os jogadores têm o mesmo corpo, então só há um modelo de pele. */
    @SuppressWarnings("unchecked")
    public Map<String, EntityRenderer<? extends EntityPlayer>> getSkinMap() {
        EntityRenderer<?> renderer = wrap(EntityRenderers.manager().getEntityClassRenderObject(EntityPlayer.class));
        return renderer == null ? Map.of() : Map.of("default", (EntityRenderer<? extends EntityPlayer>) renderer);
    }

    /** Todos os renderizadores, menos o dos jogadores. */
    public Map<EntityType<?>, EntityRenderer<?>> getRenderers() {
        Map<EntityType<?>, EntityRenderer<?>> all = new HashMap<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (type == EntityType.PLAYER) continue;
            EntityRenderer<?> renderer = EntityRenderers.get(type);
            if (renderer == null) renderer = wrap(
                EntityRenderers.manager()
                    .getEntityClassRenderObject(type.getBaseClass()));
            if (renderer != null) all.put(type, renderer);
        }
        return all;
    }

    public <E extends Entity> boolean shouldRender(E entity, Frustum frustum, double x, double y, double z) {
        EntityRenderer<? super E> renderer = getRenderer(entity);
        return renderer != null && renderer.shouldRender(entity, frustum, x, y, z);
    }

    public <E extends Entity> void render(E entity, double x, double y, double z, float yaw, float partialTicks,
        PoseStack poseStack, MultiBufferSource buffer, int light) {
        EntityRenderer<? super E> renderer = getRenderer(entity);
        if (renderer == null) return;
        Vec3 offset = renderer.getRenderOffset(entity, partialTicks);
        poseStack.pushPose();
        poseStack.translate(x + offset.x, y + offset.y, z + offset.z);
        renderer.render(entity, yaw, partialTicks, poseStack, buffer, light);
        poseStack.popPose();
    }

    public <E extends Entity> int getPackedLightCoords(E entity, float partialTicks) {
        return getRenderer(entity).getPackedLightCoords(entity, partialTicks);
    }

    public void prepare(World level, Camera camera, Entity crosshairPickEntity) {
        orientation = null;
    }

    public void overrideCameraOrientation(Quaternionf orientation) {
        this.orientation = orientation;
    }

    /** Vira para a câmera o que for desenhado no plano XY. */
    public Quaternionf cameraOrientation() {
        return orientation != null ? orientation
            : Camera.main()
                .rotation();
    }

    /** Entidade para onde o jogador olha. */
    public Entity getCrosshairPickEntity() {
        return EntityRenderers.manager().field_147941_i;
    }

    public double distanceToSqr(Entity entity) {
        return distanceToSqr(entity.posX, entity.posY, entity.posZ);
    }

    public double distanceToSqr(double x, double y, double z) {
        return Camera.main()
            .getPosition()
            .distanceToSqr(x, y, z);
    }

    /** O 1.7.10 desenha a sombra à parte, só no mundo, e por isso não há o que desligar. */
    public void setRenderShadow(boolean shadow) {}

    public ItemInHandRenderer getItemInHandRenderer() {
        return ItemInHandRenderer.INSTANCE;
    }
}
