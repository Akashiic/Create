package com.akashic.modern.client.model;

import java.nio.FloatBuffer;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.akashic.modern.blaze3d.platform.Lighting;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.color.item.ItemColors;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.entity.ItemRenderer;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.item.ItemDisplayContext;

/**
 * Desenha os itens que têm modelo do port na mesma pose do jogo moderno. Antes de cada desenho desfaz a pose que o 1.7.10
 * já aplicou e põe a moderna no lugar.
 */
public class ItemModelRenderer implements IItemRenderer {

    public static final ItemModelRenderer INSTANCE = new ItemModelRenderer();

    private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private static final float DEG = (float) Math.PI / 180;

    private static final Matrix4f FIRST_PERSON = new Matrix4f().translate(0.5F, 0.5F, 0.5F)
        .scale(1 / 0.4F)
        .rotateY(-45 * DEG);

    /** Do ponto em que o 1.7.10 desenha o item até o centro da moldura, com metade do tamanho. */
    private static final Matrix4f IN_FRAME = new Matrix4f().translate(0, 0.06F, -0.015625F)
        .scale(0.5F);

    private static final Matrix4f THIRD_PERSON = new Matrix4f().translate(-0.0625F, 0.4375F, 0.0625F)
        .translate(0, 0.1875F, -0.3125F)
        .rotateX(20 * DEG)
        .rotateY(45 * DEG)
        .scale(-0.375F, -0.375F, 0.375F)
        .translate(-0.5F, -0.5F, -0.5F)
        .invert()
        .rotateX(-90 * DEG)
        .rotateY(180 * DEG)
        .translate(0.0625F, 0.125F, -0.625F);

    private final FloatBuffer buffer = BufferUtils.createFloatBuffer(16);
    private final Random random = new Random();

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return type != ItemRenderType.FIRST_PERSON_MAP && ModelManager.INSTANCE.getItemModel(stack) != null;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return type != ItemRenderType.INVENTORY && !(type == ItemRenderType.ENTITY && helper == ItemRendererHelper.BLOCK_3D);
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        BakedModel model = ModelManager.INSTANCE.getItemModel(stack);
        if (model == null) return;
        Matrix4f pose;
        ItemDisplayContext context;
        switch (type) {
            case INVENTORY -> {
                context = ItemDisplayContext.GUI;
                pose = new Matrix4f().translate(8, 8, 8)
                    .scale(16, -16, 16);
            }
            case EQUIPPED -> {
                context = ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
                pose = new Matrix4f(THIRD_PERSON);
            }
            case EQUIPPED_FIRST_PERSON -> {
                context = ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
                pose = new Matrix4f(FIRST_PERSON);
            }
            default -> {
                boolean frame = RenderItem.renderInFrame;
                context = frame ? ItemDisplayContext.FIXED : ItemDisplayContext.GROUND;
                pose = new Matrix4f().scale(2);
                if (frame) pose.mul(IN_FRAME);
                else pose.translate(
                    0,
                    0.25F * model.getTransforms()
                        .getTransform(context)
                        .scale().y,
                    0);
            }
        }
        render(stack, model, context, pose);
    }

    /** Desenha a pilha em {@code context} sobre a matriz atual multiplicada por {@code pose}. */
    public void render(ItemStack stack, BakedModel model, ItemDisplayContext context, Matrix4f pose) {
        if (model.isCustomRenderer()) {
            renderByCode(stack, model, context, pose);
            return;
        }
        model.getTransforms()
            .getTransform(context)
            .apply(context.leftHand(), pose);
        pose.translate(-0.5F, -0.5F, -0.5F);

        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        boolean gui = context == ItemDisplayContext.GUI;
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_LIGHTING_BIT);
        // As luzes ficam fixas na tela, então precisam ser postas antes da pose do modelo.
        if (gui && model.usesBlockLight()) {
            GL11.glPushMatrix();
            GL11.glLoadIdentity();
            RenderHelper.enableGUIStandardItemLighting();
            GL11.glPopMatrix();
        }
        if (gui && !model.usesBlockLight()) GL11.glDisable(GL11.GL_LIGHTING);
        else GL11.glEnable(GL11.GL_LIGHTING);
        buffer.clear();
        pose.get(buffer);
        GL11.glMultMatrix(buffer);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1, 1, 1, 1);
        // De frente só se vê a face da frente das figuras planas.
        boolean frontOnly = gui && !model.isGui3d();
        drawQuads(stack, model, frontOnly, false);
        if (stack.hasEffect(0)) drawGlint(stack, model, frontOnly);
        GL11.glPopAttrib();
        GL11.glPopMatrix();
    }

    /** O brilho dos itens encantados: a mesma forma, com a textura do brilho correndo em duas direções. */
    private void drawGlint(ItemStack stack, BakedModel model, boolean frontOnly) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(GLINT);
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        RenderType.drawGlint(1 / 8F, () -> drawQuads(stack, model, frontOnly, true));
        GL11.glDepthMask(true);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
    }

    private static void renderByCode(ItemStack stack, BakedModel model, ItemDisplayContext context, Matrix4f pose) {
        boolean gui = context == ItemDisplayContext.GUI;
        int light = gui ? LightTexture.FULL_BRIGHT
            : (int) OpenGlHelper.lastBrightnessY << 16 | (int) OpenGlHelper.lastBrightnessX;
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(pose);
        MultiBufferSource.BufferSource buffer = MultiBufferSource.immediate();
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        if (gui) {
            GL11.glPushMatrix();
            GL11.glLoadIdentity();
            RenderHelper.enableGUIStandardItemLighting();
            if (!model.usesBlockLight()) Lighting.setupForFlatItems();
            GL11.glPopMatrix();
        }
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderType.keepingLights(() -> {
            ItemRenderer.INSTANCE.render(
                stack,
                context,
                context.leftHand(),
                poseStack,
                buffer,
                light,
                OverlayTexture.NO_OVERLAY,
                model);
            buffer.endBatch();
        });
        GL11.glPopAttrib();
    }

    private void drawQuads(ItemStack stack, BakedModel model, boolean frontOnly, boolean glint) {
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        for (int i = 0; i <= 6; i++) {
            random.setSeed(42);
            Direction side = i == 6 ? null : Direction.from3DDataValue(i);
            for (BakedQuad quad : model.getQuads(null, side, random, ModelData.EMPTY, null)) {
                if (frontOnly && quad.getDirection() != Direction.SOUTH) continue;
                TextureAtlasSprite sprite = quad.getSprite();
                // A cor do brilho já está posta e vale para todos os quads.
                if (!glint) t.setColorOpaque_I(
                    quad.isTinted() ? ItemColors.INSTANCE.getColor(stack, quad.getTintIndex()) : 0xFFFFFF);
                for (int v = 0; v < 4; v++) {
                    int n = quad.normal(v);
                    if (n == 0) t.setNormal(
                        quad.getDirection()
                            .getStepX(),
                        quad.getDirection()
                            .getStepY(),
                        quad.getDirection()
                            .getStepZ());
                    else t.setNormal((byte) n / 127F, (byte) (n >> 8) / 127F, (byte) (n >> 16) / 127F);
                    if (glint) t.addVertexWithUV(
                        quad.x(v),
                        quad.y(v),
                        quad.z(v),
                        (quad.u(v) - sprite.getMinU()) / (sprite.getMaxU() - sprite.getMinU()),
                        (quad.v(v) - sprite.getMinV()) / (sprite.getMaxV() - sprite.getMinV()));
                    else t.addVertexWithUV(quad.x(v), quad.y(v), quad.z(v), quad.u(v), quad.v(v));
                }
            }
        }
        t.draw();
    }
}
