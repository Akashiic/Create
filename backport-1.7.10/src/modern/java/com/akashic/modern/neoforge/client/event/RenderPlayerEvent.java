package com.akashic.modern.neoforge.client.event;

import net.minecraft.entity.player.EntityPlayer;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.player.PlayerRenderer;
import com.akashic.modern.neoforge.event.entity.player.PlayerEvent;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** Um jogador vai ser ou foi desenhado, no mundo ou em uma tela. */
public abstract class RenderPlayerEvent extends PlayerEvent {

    private final PlayerRenderer renderer;
    private final float partialTick;
    private final PoseStack poseStack;
    private final MultiBufferSource multiBufferSource;
    private final int packedLight;

    protected RenderPlayerEvent(EntityPlayer player, PlayerRenderer renderer, float partialTick, PoseStack poseStack,
        MultiBufferSource multiBufferSource, int packedLight) {
        super(player);
        this.renderer = renderer;
        this.partialTick = partialTick;
        this.poseStack = poseStack;
        this.multiBufferSource = multiBufferSource;
        this.packedLight = packedLight;
    }

    public PlayerRenderer getRenderer() {
        return renderer;
    }

    public float getPartialTick() {
        return partialTick;
    }

    /** Já no lugar do jogador, contado o quanto ele desce ao se agachar. */
    public PoseStack getPoseStack() {
        return poseStack;
    }

    public MultiBufferSource getMultiBufferSource() {
        return multiBufferSource;
    }

    public int getPackedLight() {
        return packedLight;
    }

    /** Cancelado, o jogador não é desenhado. */
    public static class Pre extends RenderPlayerEvent implements ICancellableEvent {

        public Pre(EntityPlayer player, PlayerRenderer renderer, float partialTick, PoseStack poseStack,
            MultiBufferSource multiBufferSource, int packedLight) {
            super(player, renderer, partialTick, poseStack, multiBufferSource, packedLight);
        }
    }

    public static class Post extends RenderPlayerEvent {

        public Post(EntityPlayer player, PlayerRenderer renderer, float partialTick, PoseStack poseStack,
            MultiBufferSource multiBufferSource, int packedLight) {
            super(player, renderer, partialTick, poseStack, multiBufferSource, packedLight);
        }
    }
}
