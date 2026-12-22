package com.akashic.modern.neoforge.internal;

import java.nio.FloatBuffer;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.world.biome.BiomeGenSwamp;
import net.minecraftforge.client.event.EntityViewRenderEvent;

import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.shaders.FogShape;
import com.akashic.modern.client.Camera;
import com.akashic.modern.client.renderer.FogRenderer.FogMode;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.client.event.ViewportEvent;
import com.akashic.modern.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.tags.FluidTags;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.material.FluidState;

/**
 * Neblina. A do 1.7.10 dentro da água e da lava é uma curva, e a do jogo moderno uma reta entre duas distâncias que
 * cresce conforme os olhos se acostumam. A conta moderna é feita aqui, e só substitui a outra quando um fluido ou um
 * ouvinte do port pede.
 */
public final class ClientFog {

    /** Tempo, em tiques, para enxergar o máximo dentro da água, e quanto dele se perde por tique fora dela. */
    private static final int WATER_VISION_TIME = 600;
    private static final int WATER_VISION_LOSS = 10;

    private static final FloatBuffer COLOR = BufferUtils.createFloatBuffer(4);
    private static int waterTime;

    private ClientFog() {}

    static void tick() {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player == null) waterTime = 0;
        else if (player.isInsideOfMaterial(Material.water)) waterTime = Math.min(waterTime + 1, WATER_VISION_TIME);
        else waterTime = Math.max(waterTime - WATER_VISION_LOSS, 0);
    }

    /** O quanto os olhos do jogador se acostumaram com a água, de 0 a 1. */
    private static float waterVision() {
        if (waterTime >= WATER_VISION_TIME) return 1;
        return Mth.clamp(waterTime / 100F, 0, 1) * 0.6F
            + Mth.clamp((waterTime - 100F) / (WATER_VISION_TIME - 100F), 0, 1) * 0.4F;
    }

    /** A cor que o fluido que cobre a câmera quer para a neblina. */
    static void color(EntityViewRenderEvent.FogColors event) {
        Camera camera = Camera.main();
        FluidState fluid = camera.getFluidState();
        if (fluid.isEmpty()) return;
        Minecraft mc = Minecraft.getMinecraft();
        Vector3f color = IClientFluidTypeExtensions.of(fluid)
            .modifyFogColor(
                camera,
                (float) event.renderPartialTicks,
                mc.theWorld,
                mc.gameSettings.renderDistanceChunks,
                0,
                new Vector3f(event.red, event.green, event.blue));
        event.red = color.x;
        event.green = color.y;
        event.blue = color.z;
    }

    /**
     * Chamado depois de o jogo preparar a neblina.
     *
     * @param mode    negativo para o céu
     * @param farthest até onde o jogo desenha
     */
    public static void setup(int mode, float partialTick, float farthest, float red, float green, float blue) {
        Camera camera = Camera.main();
        Entity entity = camera.getEntity();
        if (entity == null || entity.worldObj == null) return;
        FogMode fogMode = mode < 0 ? FogMode.FOG_SKY : FogMode.FOG_TERRAIN;
        FluidState fluid = camera.getFluidState();
        boolean water = fluid.is(FluidTags.WATER);
        float near = mode < 0 ? 0 : farthest * 0.75F;
        float far = farthest;
        if (water) {
            near = -8;
            far = Math.min(waterDistance(entity, camera.getBlockPosition()), farthest);
        } else if (fluid.is(FluidTags.LAVA)) {
            boolean immune = entity instanceof EntityLivingBase living && living.isPotionActive(Potion.fireResistance);
            near = immune ? 0 : 0.25F;
            far = immune ? 5 : 1;
        }
        if (!fluid.isEmpty()) IClientFluidTypeExtensions.of(fluid)
            .modifyFogRender(camera, fogMode, farthest, partialTick, near, far, FogShape.CYLINDER);
        ViewportEvent.RenderFog event = NeoForge.EVENT_BUS
            .post(new ViewportEvent.RenderFog(fogMode, camera, partialTick, near, far));
        if (!event.isCanceled()) return;
        GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
        GL11.glFogf(GL11.GL_FOG_START, event.getNearPlaneDistance());
        GL11.glFogf(GL11.GL_FOG_END, event.getFarPlaneDistance());
        if (water && entity instanceof EntityPlayerSP) brighten(red, green, blue);
    }

    private static float waterDistance(Entity entity, BlockPos pos) {
        float distance = 96;
        if (!(entity instanceof EntityPlayerSP)) return distance;
        distance *= Math.max(0.25F, waterVision());
        return entity.worldObj.getBiomeGenForCoords(pos.getX(), pos.getZ()) instanceof BiomeGenSwamp ? distance * 0.85F
            : distance;
    }

    /** Quem enxerga longe na água também a vê mais clara: a cor vai até a mais viva do mesmo tom. */
    private static void brighten(float red, float green, float blue) {
        float strongest = Math.max(red, Math.max(green, blue));
        if (strongest <= 0) return;
        float scale = Mth.lerp(waterVision(), 1, 1 / strongest);
        COLOR.clear();
        COLOR.put(red * scale)
            .put(green * scale)
            .put(blue * scale)
            .put(1);
        COLOR.flip();
        GL11.glFog(GL11.GL_FOG_COLOR, COLOR);
    }
}
