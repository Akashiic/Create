package com.akashic.modern.client.renderer.entity.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderPlayer;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.model.LegacyModels;
import com.akashic.modern.client.model.PlayerModel;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.LivingEntityRenderer;
import com.akashic.modern.neoforge.client.ClientHooks;
import com.akashic.modern.world.entity.HumanoidArm;
import com.akashic.modern.world.phys.Vec3;

/** O renderizador dos jogadores. */
public class PlayerRenderer extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private static final float PIXEL = 1 / 16F;
    private static final Vec3 SNEAKING = new Vec3(0, -2 * PIXEL, 0);

    private final RenderPlayer player;

    public PlayerRenderer(RenderPlayer legacy) {
        super(legacy);
        player = legacy;
    }

    @Override
    public PlayerModel<AbstractClientPlayer> getModel() {
        return LegacyModels.ofPlayer(player.modelBipedMain);
    }

    /** O jogador agachado é desenhado mais baixo. */
    @Override
    public Vec3 getRenderOffset(AbstractClientPlayer entity, float partialTicks) {
        return entity.isSneaking() ? SNEAKING : Vec3.ZERO;
    }

    /** O desenhista do 1.7.10 já abaixa por conta própria. */
    @Override
    public void render(AbstractClientPlayer entity, float yaw, float partialTicks, PoseStack poseStack,
        MultiBufferSource buffer, int light) {
        Vec3 offset = getRenderOffset(entity, partialTicks);
        poseStack.pushPose();
        poseStack.translate(-offset.x, -offset.y, -offset.z);
        super.render(entity, yaw, partialTicks, poseStack, buffer, light);
        poseStack.popPose();
    }

    public void renderRightHand(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer entity) {
        // Pelo método do jogo, para valer também o que os outros mods põem no braço.
        renderHand(poseStack, buffer, light, entity, () -> player.renderFirstPersonArm(entity));
    }

    public void renderLeftHand(PoseStack poseStack, MultiBufferSource buffer, int light, AbstractClientPlayer entity) {
        renderHand(poseStack, buffer, light, entity, () -> {
            if (ClientHooks.renderSpecificFirstPersonArm(entity, HumanoidArm.LEFT)) return;
            ModelBiped model = player.modelBipedMain;
            model.onGround = 0;
            model.setRotationAngles(0, 0, 0, 0, 0, PIXEL, entity);
            model.bipedLeftArm.render(PIXEL);
        });
    }

    private static void renderHand(PoseStack poseStack, MultiBufferSource buffer, int light,
        AbstractClientPlayer entity, Runnable arm) {
        buffer.drawLater(
            new Matrix4f(
                poseStack.last()
                    .pose()),
            light,
            () -> {
                Minecraft.getMinecraft()
                    .getTextureManager()
                    .bindTexture(entity.getLocationSkin());
                arm.run();
            });
    }
}
