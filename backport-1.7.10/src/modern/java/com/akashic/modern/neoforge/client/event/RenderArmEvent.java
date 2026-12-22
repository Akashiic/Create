package com.akashic.modern.neoforge.client.event;

import net.minecraft.client.entity.AbstractClientPlayer;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;
import com.akashic.modern.world.entity.HumanoidArm;

/** O braço do jogador vai ser desenhado em primeira pessoa. Cancelado, o jogo não o desenha. */
public class RenderArmEvent extends Event implements ICancellableEvent {

    private final PoseStack poseStack;
    private final MultiBufferSource multiBufferSource;
    private final int packedLight;
    private final AbstractClientPlayer player;
    private final HumanoidArm arm;

    public RenderArmEvent(PoseStack poseStack, MultiBufferSource multiBufferSource, int packedLight,
        AbstractClientPlayer player, HumanoidArm arm) {
        this.poseStack = poseStack;
        this.multiBufferSource = multiBufferSource;
        this.packedLight = packedLight;
        this.player = player;
        this.arm = arm;
    }

    public HumanoidArm getArm() {
        return arm;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public MultiBufferSource getMultiBufferSource() {
        return multiBufferSource;
    }

    public int getPackedLight() {
        return packedLight;
    }

    public AbstractClientPlayer getPlayer() {
        return player;
    }
}
