package com.akashic.modern.client;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;

import com.akashic.modern.blaze3d.pipeline.RenderTarget;
import com.akashic.modern.client.renderer.MainRenderTarget;
import com.akashic.modern.util.Mth;
import com.gtnewhorizon.gtnhlib.client.renderer.shader.ShaderProgram;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * O contorno de quem está brilhando, visível através das paredes. As criaturas são desenhadas de novo numa imagem à
 * parte, viram silhuetas da cor do time, e só a borda delas vai para a tela.
 */
public final class EntityOutline {

    public static final EntityOutline INSTANCE = new EntityOutline();

    private static final int WHITE = 0xFFFFFF;
    private static final String COLOR_CODES = "0123456789abcdef";

    /** Ligado enquanto as silhuetas são desenhadas: sombra, nome, corda e auras ficam de fora. */
    private static boolean drawing;

    private final FloatBuffer view = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer projection = BufferUtils.createFloatBuffer(16);
    private final Map<Integer, List<Entity>> glowing = new LinkedHashMap<>();
    private RenderTarget shapes;
    private RenderTarget spare;
    private ShaderProgram edge;
    private ShaderProgram spread;

    private EntityOutline() {}

    public static boolean isDrawing() {
        return drawing;
    }

    /** Guarda a câmera do mundo, que a mão do jogador troca antes de o quadro acabar. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void remember(RenderWorldLastEvent event) {
        glowing.clear();
        if (!OpenGlHelper.isFramebufferEnabled() || !OpenGlHelper.shadersSupported) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityLivingBase camera = mc.renderViewEntity;
        if (camera == null) return;
        for (Object o : mc.theWorld.loadedEntityList) {
            Entity entity = (Entity) o;
            if (!entity.isCurrentlyGlowing()) continue;
            if (entity == camera && mc.gameSettings.thirdPersonView == 0 && !camera.isPlayerSleeping()) continue;
            if (!entity.isInRangeToRender3d(
                RenderManager.instance.viewerPosX,
                RenderManager.instance.viewerPosY,
                RenderManager.instance.viewerPosZ)) continue;
            glowing.computeIfAbsent(teamColor(entity), color -> new ArrayList<>())
                .add(entity);
        }
        if (glowing.isEmpty()) return;
        view.clear();
        projection.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, view);
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projection);
    }

    @SubscribeEvent
    public void hideName(RenderLivingEvent.Specials.Pre event) {
        if (drawing) event.setCanceled(true);
    }

    /** Chame depois do mundo e da mão, antes da interface. */
    public void draw(float partialTicks) {
        if (glowing.isEmpty()) return;
        RenderTarget screen = MainRenderTarget.get();
        prepare(screen.viewWidth, screen.viewHeight);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            drawShapes(partialTicks);
            startScreenPass();
            fillShapes();
            GL11.glDisable(GL11.GL_BLEND);
            pass(edge, shapes, spare, 1, 1);
            pass(spread, spare, shapes, 1, 0);
            pass(spread, shapes, spare, 0, 1);
            screen.bindWrite(true);
            GL11.glEnable(GL11.GL_BLEND);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ZERO, GL11.GL_ONE);
            spare.bindRead();
            GL11.glColor4f(1, 1, 1, 1);
            fullScreen();
        } finally {
            endScreenPass();
            GL11.glPopAttrib();
            MainRenderTarget.get()
                .bindWrite(true);
            glowing.clear();
        }
    }

    private void prepare(int width, int height) {
        if (shapes == null) {
            shapes = new RenderTarget(true);
            spare = new RenderTarget(false);
            shapes.setClearColor(0, 0, 0, 0);
            spare.setClearColor(0, 0, 0, 0);
            shapes.resize(width, height, false);
            shapes.enableStencil();
            spare.resize(width, height, false);
            edge = new ShaderProgram("createport", "shaders/screen.vert", "shaders/outline_edge.frag");
            spread = new ShaderProgram("createport", "shaders/screen.vert", "shaders/outline_spread.frag");
        } else if (shapes.width != width || shapes.height != height) {
            shapes.resize(width, height, false);
            spare.resize(width, height, false);
        }
    }

    /** Cada cor marca os seus pontos com um número; o fundo da imagem decide quem está na frente. */
    private void drawShapes(float partialTicks) {
        shapes.bindWrite(true);
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadMatrix(projection);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadMatrix(view);
        GL11.glDepthMask(true);
        GL11.glStencilMask(0xFF);
        GL11.glClearColor(0, 0, 0, 0);
        GL11.glClearDepth(1);
        GL11.glClearStencil(0);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_STENCIL_BUFFER_BIT);
        GL11.glEnable(GL11.GL_STENCIL_TEST);
        GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glDisable(GL11.GL_FOG);
        drawing = true;
        try {
            int number = 0;
            for (List<Entity> group : glowing.values()) {
                GL11.glStencilFunc(GL11.GL_ALWAYS, ++number, 0xFF);
                for (Entity entity : group) drawShape(entity, partialTicks);
            }
        } finally {
            drawing = false;
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
        }
    }

    private static void drawShape(Entity entity, float partialTicks) {
        Render renderer = RenderManager.instance.getEntityRenderObject(entity);
        if (renderer == null) return;
        double x = Mth.lerp(partialTicks, entity.lastTickPosX, entity.posX) - RenderManager.renderPosX;
        double y = Mth.lerp(partialTicks, entity.lastTickPosY, entity.posY) - RenderManager.renderPosY;
        double z = Mth.lerp(partialTicks, entity.lastTickPosZ, entity.posZ) - RenderManager.renderPosZ;
        float yaw = Mth.rotLerp(partialTicks, entity.prevRotationYaw, entity.rotationYaw);
        GL11.glColor4f(1, 1, 1, 1);
        renderer.doRender(entity, x, y, z, yaw, partialTicks);
        renderer.doRenderShadowAndFire(entity, x, y, z, yaw, partialTicks);
    }

    /** Troca o desenho das criaturas pela cor lisa de cada grupo. */
    private void fillShapes() {
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_STENCIL_TEST);
        GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
        int number = 0;
        for (int color : glowing.keySet()) {
            GL11.glStencilFunc(GL11.GL_EQUAL, ++number, 0xFF);
            GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
            fullScreen();
        }
        GL11.glDisable(GL11.GL_STENCIL_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    /** Daqui em diante as coordenadas são as da tela, de -1 a 1. */
    private static void startScreenPass() {
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glColorMask(true, true, true, true);
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GL14.glBlendEquation(GL14.GL_FUNC_ADD);
    }

    private static void endScreenPass() {
        ShaderProgram.clear();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
    }

    private static void pass(ShaderProgram program, RenderTarget from, RenderTarget to, float x, float y) {
        to.bindWrite(true);
        from.bindRead();
        program.use();
        GL20.glUniform2f(program.getUniformLocation("pixel"), x / from.width, y / from.height);
        fullScreen();
        ShaderProgram.clear();
    }

    private static void fullScreen() {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(-1, -1, 0, 0, 0);
        tessellator.addVertexWithUV(1, -1, 0, 1, 0);
        tessellator.addVertexWithUV(1, 1, 0, 1, 1);
        tessellator.addVertexWithUV(-1, 1, 0, 0, 1);
        tessellator.draw();
    }

    /** O 1.7.10 guarda a cor do time como o código no começo do nome dos membros. */
    private static int teamColor(Entity entity) {
        if (!(entity instanceof EntityLivingBase living)
            || !(living.getTeam() instanceof ScorePlayerTeam team)) return WHITE;
        String prefix = team.getColorPrefix();
        for (int i = prefix.length() - 2; i >= 0; i--) {
            if (prefix.charAt(i) != '\u00a7') continue;
            int code = COLOR_CODES.indexOf(Character.toLowerCase(prefix.charAt(i + 1)));
            if (code < 0) continue;
            int light = (code >> 3 & 1) * 0x55;
            int red = (code >> 2 & 1) * 0xAA + light + (code == 6 ? 0x55 : 0);
            int green = (code >> 1 & 1) * 0xAA + light;
            int blue = (code & 1) * 0xAA + light;
            return red << 16 | green << 8 | blue;
        }
        return WHITE;
    }
}
