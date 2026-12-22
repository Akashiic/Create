package com.akashic.modern.neoforge.internal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.Camera;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderBuffers;
import com.akashic.modern.client.renderer.entity.EntityRenderDispatcher;
import com.akashic.modern.client.renderer.entity.player.PlayerRenderer;
import com.akashic.modern.neoforge.client.event.RenderHighlightEvent;
import com.akashic.modern.neoforge.client.event.RenderLevelStageEvent;
import com.akashic.modern.neoforge.client.event.RenderPlayerEvent;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.Vec3;

/** Eventos em que os mods desenham no mundo e nos jogadores. */
public final class ClientDrawing {

    private static final int STATE = GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
        | GL11.GL_LIGHTING_BIT
        | GL11.GL_DEPTH_BUFFER_BIT
        | GL11.GL_POLYGON_BIT
        | GL11.GL_FOG_BIT
        | GL11.GL_LINE_BIT
        | GL11.GL_CURRENT_BIT;

    private static final MultiBufferSource.BufferSource PLAYER_BUFFER = MultiBufferSource.immediate();
    private static double playerX, playerY, playerZ;

    private ClientDrawing() {}

    static void save() {
        GL11.glPushAttrib(STATE);
        GL11.glPushMatrix();
    }

    static void restore() {
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    static LegacyEvents.Pair<?, ?> highlight(DrawBlockHighlightEvent legacy) {
        if (legacy.target == null) return null;
        Minecraft mc = Minecraft.getMinecraft();
        MultiBufferSource buffer = RenderBuffers.INSTANCE.bufferSource();
        return switch (legacy.target.typeOfHit) {
            case BLOCK -> new WorldPair<>(
                legacy,
                new RenderHighlightEvent.Block(
                    Camera.main(),
                    BlockHitResult.of(legacy.target),
                    mc.getTimer(),
                    new PoseStack(),
                    buffer),
                legacy.partialTicks);
            case ENTITY -> new WorldPair<>(
                legacy,
                new RenderHighlightEvent.Entity(
                    Camera.main(),
                    EntityHitResult.of(legacy.target),
                    mc.getTimer(),
                    new PoseStack(),
                    buffer),
                legacy.partialTicks);
            case MISS -> null;
        };
    }

    static LegacyEvents.Pair<?, ?> world(RenderWorldLastEvent legacy) {
        return new WorldPair<>(
            legacy,
            new RenderLevelStageEvent(
                RenderLevelStageEvent.Stage.AFTER_PARTICLES,
                new PoseStack(),
                Minecraft.getMinecraft()
                    .getTimer(),
                Camera.main()),
            legacy.partialTicks);
    }

    /**
     * O jogo moderno desenha o mundo em volta da câmera, e o 1.7.10 em volta dos pés de quem olha. Enquanto os ouvintes
     * do port desenham, o OpenGL fica no lugar que eles esperam, com a neblina e a luz do mundo ligadas; entre uma
     * prioridade e outra tudo volta a ser como os outros mods conhecem.
     */
    private static final class WorldPair<L extends cpw.mods.fml.common.eventhandler.Event, M extends Event>
        extends LegacyEvents.Pair<L, M> {

        private final float partialTick;
        private float lightX;
        private float lightY;

        WorldPair(L legacy, M modern, float partialTick) {
            super(legacy, modern);
            this.partialTick = partialTick;
        }

        @Override
        void push() {
            EntityLivingBase view = Minecraft.getMinecraft().renderViewEntity;
            Vec3 camera = Camera.main()
                .getPosition();
            lightX = OpenGlHelper.lastBrightnessX;
            lightY = OpenGlHelper.lastBrightnessY;
            save();
            GL11.glTranslated(
                camera.x - Mth.lerp((double) partialTick, view.lastTickPosX, view.posX),
                camera.y - Mth.lerp((double) partialTick, view.lastTickPosY, view.posY),
                camera.z - Mth.lerp((double) partialTick, view.lastTickPosZ, view.posZ));
            GL11.glEnable(GL11.GL_FOG);
            LightTexture.INSTANCE.turnOnLightLayer();
        }

        @Override
        void pull() {
            RenderBuffers.INSTANCE.bufferSource()
                .endBatch();
            LightTexture.INSTANCE.turnOffLightLayer();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
            restore();
        }
    }

    /** O evento do Forge não diz onde o jogador vai ser desenhado, então o mixin guarda o lugar antes. */
    public static void playerAt(double x, double y, double z) {
        playerX = x;
        playerY = y;
        playerZ = z;
    }

    static LegacyEvents.Pair<?, ?> player(net.minecraftforge.client.event.RenderPlayerEvent.Pre legacy) {
        return player(legacy, RenderPlayerEvent.Pre::new);
    }

    static LegacyEvents.Pair<?, ?> player(net.minecraftforge.client.event.RenderPlayerEvent.Post legacy) {
        return player(legacy, RenderPlayerEvent.Post::new);
    }

    @FunctionalInterface
    private interface PlayerFactory {

        RenderPlayerEvent create(EntityPlayer player, PlayerRenderer renderer, float partialTick, PoseStack poseStack,
            MultiBufferSource buffer, int light);
    }

    private static LegacyEvents.Pair<?, ?> player(net.minecraftforge.client.event.RenderPlayerEvent legacy,
        PlayerFactory factory) {
        if (!(legacy.entityPlayer instanceof AbstractClientPlayer player)
            || !(EntityRenderDispatcher.INSTANCE.getRenderer(player) instanceof PlayerRenderer renderer)) return null;
        float partialTick = legacy.partialRenderTick;
        Vec3 offset = renderer.getRenderOffset(player, partialTick);
        PoseStack poseStack = new PoseStack();
        // A posição do próprio jogador é a dos olhos, e o 1.7.10 a abaixa quando ele se agacha; aqui valem os pés.
        poseStack.translate(
            playerX + offset.x,
            playerY - player.yOffset + player.ySize + offset.y,
            playerZ + offset.z);
        return new PlayerPair(
            legacy,
            factory.create(
                player,
                renderer,
                partialTick,
                poseStack,
                PLAYER_BUFFER,
                player.getBrightnessForRender(partialTick)));
    }

    private static final class PlayerPair
        extends LegacyEvents.Pair<net.minecraftforge.client.event.RenderPlayerEvent, RenderPlayerEvent> {

        PlayerPair(net.minecraftforge.client.event.RenderPlayerEvent legacy, RenderPlayerEvent modern) {
            super(legacy, modern);
        }

        @Override
        void pull() {
            save();
            PLAYER_BUFFER.endBatch();
            restore();
        }
    }
}
