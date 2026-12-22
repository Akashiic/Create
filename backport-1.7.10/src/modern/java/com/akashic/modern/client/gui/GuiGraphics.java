package com.akashic.modern.client.gui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.akashic.modern.blaze3d.platform.Lighting;
import com.akashic.modern.blaze3d.platform.Window;
import com.akashic.modern.blaze3d.systems.RenderSystem;
import com.akashic.modern.blaze3d.vertex.BufferBuilder;
import com.akashic.modern.blaze3d.vertex.BufferUploader;
import com.akashic.modern.blaze3d.vertex.DefaultVertexFormat;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.Tesselator;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.blaze3d.vertex.VertexFormat;
import com.akashic.modern.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import com.akashic.modern.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.GuiBufferSource;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.entity.ItemRenderer;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.ext.FontExt;
import com.akashic.modern.neoforge.client.ClientHooks;
import com.akashic.modern.neoforge.client.event.RenderTooltipEvent;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.FormattedText;
import com.akashic.modern.network.chat.HoverEvent;
import com.akashic.modern.network.chat.Style;
import com.akashic.modern.util.FormattedCharSequence;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.inventory.tooltip.TooltipComponent;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.world.item.ItemStacks;

/**
 * Desenho 2D das telas e do HUD. Só vale entre {@link GuiFrame#begin} e {@link GuiFrame#end}, que preparam o OpenGL do
 * jeito do jogo moderno.
 */
public class GuiGraphics {

    private static final int ITEM_Z = 150;
    private static final int ITEM_COUNT_Z = 200;
    private static final int TOOLTIP_Z = 400;
    /** O 1.7.10 já soma 50 à profundidade dos itens. */
    private static final int LEGACY_ITEM_Z = ITEM_Z - 50;

    private static final java.nio.FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private final Minecraft minecraft;
    private final PoseStack pose = new PoseStack();
    private final MultiBufferSource.BufferSource bufferSource;
    private final Deque<int[]> scissors = new ArrayDeque<>();
    private ItemStack tooltipStack;

    public GuiGraphics(Minecraft minecraft, MultiBufferSource.BufferSource bufferSource) {
        this.minecraft = minecraft;
        this.bufferSource = bufferSource;
    }

    public GuiGraphics(Minecraft minecraft) {
        this(minecraft, new GuiBufferSource());
    }

    public int guiWidth() {
        return Window.INSTANCE.getGuiScaledWidth();
    }

    public int guiHeight() {
        return Window.INSTANCE.getGuiScaledHeight();
    }

    public PoseStack pose() {
        return pose;
    }

    public MultiBufferSource.BufferSource bufferSource() {
        return bufferSource;
    }

    /** Desenha o que já foi pedido e ainda está guardado. */
    public void flush() {
        bufferSource.endBatch();
    }

    public void setColor(float r, float g, float b, float a) {
        RenderSystem.setShaderColor(r, g, b, a);
    }

    // Recorte

    /** Só desenha dentro do retângulo, e dentro dos recortes que já valiam. */
    public void enableScissor(int minX, int minY, int maxX, int maxY) {
        int[] outer = scissors.peek();
        if (outer != null) {
            minX = Math.max(minX, outer[0]);
            minY = Math.max(minY, outer[1]);
            maxX = Math.min(maxX, outer[2]);
            maxY = Math.min(maxY, outer[3]);
        }
        scissors.push(new int[] { minX, minY, Math.max(minX, maxX), Math.max(minY, maxY) });
        applyScissor();
    }

    public void disableScissor() {
        scissors.pop();
        applyScissor();
    }

    public boolean containsPointInScissor(int x, int y) {
        int[] s = scissors.peek();
        return s == null || x >= s[0] && x < s[2] && y >= s[1] && y < s[3];
    }

    private void applyScissor() {
        int[] s = scissors.peek();
        if (s == null) {
            RenderSystem.disableScissor();
            return;
        }
        double scale = Window.INSTANCE.getGuiScale();
        RenderSystem.enableScissor(
            (int) (s[0] * scale),
            (int) (Window.INSTANCE.getHeight() - s[3] * scale),
            (int) ((s[2] - s[0]) * scale),
            (int) ((s[3] - s[1]) * scale));
    }

    // Cores lisas

    public void hLine(int minX, int maxX, int y, int color) {
        hLine(RenderType.gui(), minX, maxX, y, color);
    }

    public void hLine(RenderType type, int minX, int maxX, int y, int color) {
        fill(type, Math.min(minX, maxX), y, Math.max(minX, maxX) + 1, y + 1, color);
    }

    public void vLine(int x, int minY, int maxY, int color) {
        vLine(RenderType.gui(), x, minY, maxY, color);
    }

    public void vLine(RenderType type, int x, int minY, int maxY, int color) {
        fill(type, x, Math.min(minY, maxY) + 1, x + 1, Math.max(minY, maxY), color);
    }

    public void fill(int minX, int minY, int maxX, int maxY, int color) {
        fill(minX, minY, maxX, maxY, 0, color);
    }

    public void fill(int minX, int minY, int maxX, int maxY, int z, int color) {
        fill(RenderType.gui(), minX, minY, maxX, maxY, z, color);
    }

    public void fill(RenderType type, int minX, int minY, int maxX, int maxY, int color) {
        fill(type, minX, minY, maxX, maxY, 0, color);
    }

    /** Aceita os cantos em qualquer ordem. */
    public void fill(RenderType type, int x0, int y0, int x1, int y1, int z, int color) {
        quad(
            type,
            Math.min(x0, x1),
            Math.min(y0, y1),
            Math.max(x0, x1),
            Math.max(y0, y1),
            z,
            color,
            color);
    }

    public void fillGradient(int x0, int y0, int x1, int y1, int top, int bottom) {
        fillGradient(x0, y0, x1, y1, 0, top, bottom);
    }

    public void fillGradient(int x0, int y0, int x1, int y1, int z, int top, int bottom) {
        fillGradient(RenderType.gui(), x0, y0, x1, y1, top, bottom, z);
    }

    public void fillGradient(RenderType type, int x0, int y0, int x1, int y1, int top, int bottom, int z) {
        quad(type, x0, y0, x1, y1, z, top, bottom);
    }

    private void quad(RenderType type, float x0, float y0, float x1, float y1, float z, int top, int bottom) {
        Matrix4f m = pose.last()
            .pose();
        VertexConsumer buffer = bufferSource.getBuffer(type);
        buffer.addVertex(m, x0, y0, z)
            .setColor(top);
        buffer.addVertex(m, x0, y1, z)
            .setColor(bottom);
        buffer.addVertex(m, x1, y1, z)
            .setColor(bottom);
        buffer.addVertex(m, x1, y0, z)
            .setColor(top);
        flush();
    }

    public void renderOutline(int x, int y, int width, int height, int color) {
        fill(x, y, x + width, y + 1, color);
        fill(x, y + height - 1, x + width, y + height, color);
        fill(x, y + 1, x + 1, y + height - 1, color);
        fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    // Texto

    public int drawString(FontRenderer font, String text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public int drawString(FontRenderer font, String text, int x, int y, int color, boolean shadow) {
        return drawString(font, text, (float) x, (float) y, color, shadow);
    }

    public int drawString(FontRenderer font, String text, float x, float y, int color, boolean shadow) {
        if (text == null) return 0;
        int end = font.drawInBatch(
            text,
            x,
            y,
            color,
            shadow,
            pose.last()
                .pose(),
            bufferSource,
            FontExt.DisplayMode.NORMAL,
            0,
            LightTexture.FULL_BRIGHT);
        flush();
        return end;
    }

    public int drawString(FontRenderer font, FormattedCharSequence text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public int drawString(FontRenderer font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        return drawString(font, text, (float) x, (float) y, color, shadow);
    }

    public int drawString(FontRenderer font, FormattedCharSequence text, float x, float y, int color, boolean shadow) {
        int end = font.drawInBatch(
            text,
            x,
            y,
            color,
            shadow,
            pose.last()
                .pose(),
            bufferSource,
            FontExt.DisplayMode.NORMAL,
            0,
            LightTexture.FULL_BRIGHT);
        flush();
        return end;
    }

    public int drawString(FontRenderer font, Component text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public int drawString(FontRenderer font, Component text, int x, int y, int color, boolean shadow) {
        return drawString(font, text.getVisualOrderText(), x, y, color, shadow);
    }

    public void drawCenteredString(FontRenderer font, String text, int x, int y, int color) {
        drawString(font, text, x - font.width(text) / 2, y, color);
    }

    public void drawCenteredString(FontRenderer font, Component text, int x, int y, int color) {
        drawCenteredString(font, text.getVisualOrderText(), x, y, color);
    }

    public void drawCenteredString(FontRenderer font, FormattedCharSequence text, int x, int y, int color) {
        drawString(font, text, x - font.width(text) / 2, y, color);
    }

    public void drawWordWrap(FontRenderer font, FormattedText text, int x, int y, int width, int color) {
        for (FormattedCharSequence line : font.split(text, width)) {
            drawString(font, line, x, y, color, false);
            y += font.lineHeight();
        }
    }

    // Imagens. Usam a mistura e a profundidade que estiverem ligadas.

    public void blit(int x, int y, int z, int width, int height, TextureAtlasSprite sprite) {
        blit(x, y, z, width, height, sprite, 1, 1, 1, 1);
    }

    public void blit(int x, int y, int z, int width, int height, TextureAtlasSprite sprite, float r, float g, float b,
        float a) {
        ResourceLocation atlas = TextureMap.locationBlocksTexture;
        innerBlit(
            atlas,
            x,
            x + width,
            y,
            y + height,
            z,
            sprite.getMinU(),
            sprite.getMaxU(),
            sprite.getMinV(),
            sprite.getMaxV(),
            r,
            g,
            b,
            a);
    }

    /** De uma imagem de 256 por 256. */
    public void blit(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        blit(texture, x, y, 0, u, v, width, height, 256, 256);
    }

    public void blit(ResourceLocation texture, int x, int y, int z, float u, float v, int width, int height,
        int textureWidth, int textureHeight) {
        blit(texture, x, x + width, y, y + height, z, width, height, u, v, textureWidth, textureHeight);
    }

    /** Estica o pedaço {@code uWidth} por {@code vHeight} da imagem até {@code width} por {@code height}. */
    public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int uWidth,
        int vHeight, int textureWidth, int textureHeight) {
        blit(texture, x, x + width, y, y + height, 0, uWidth, vHeight, u, v, textureWidth, textureHeight);
    }

    public void blit(ResourceLocation texture, int x, int y, float u, float v, int width, int height, int textureWidth,
        int textureHeight) {
        blit(texture, x, y, width, height, u, v, width, height, textureWidth, textureHeight);
    }

    private void blit(ResourceLocation texture, int x0, int x1, int y0, int y1, int z, int uWidth, int vHeight, float u,
        float v, int textureWidth, int textureHeight) {
        innerBlit(
            texture,
            x0,
            x1,
            y0,
            y1,
            z,
            u / textureWidth,
            (u + uWidth) / textureWidth,
            v / textureHeight,
            (v + vHeight) / textureHeight);
    }

    public void innerBlit(ResourceLocation texture, int x0, int x1, int y0, int y1, int z, float u0, float u1, float v0,
        float v1) {
        RenderSystem.setShaderTexture(0, texture);
        Matrix4f m = pose.last()
            .pose();
        BufferBuilder buffer = Tesselator.getInstance()
            .begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.addVertex(m, x0, y0, z)
            .setUv(u0, v0);
        buffer.addVertex(m, x0, y1, z)
            .setUv(u0, v1);
        buffer.addVertex(m, x1, y1, z)
            .setUv(u1, v1);
        buffer.addVertex(m, x1, y0, z)
            .setUv(u1, v0);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    public void innerBlit(ResourceLocation texture, int x0, int x1, int y0, int y1, int z, float u0, float u1, float v0,
        float v1, float r, float g, float b, float a) {
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.enableBlend();
        Matrix4f m = pose.last()
            .pose();
        BufferBuilder buffer = Tesselator.getInstance()
            .begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        buffer.addVertex(m, x0, y0, z)
            .setUv(u0, v0)
            .setColor(r, g, b, a);
        buffer.addVertex(m, x0, y1, z)
            .setUv(u0, v1)
            .setColor(r, g, b, a);
        buffer.addVertex(m, x1, y1, z)
            .setUv(u1, v1)
            .setColor(r, g, b, a);
        buffer.addVertex(m, x1, y0, z)
            .setUv(u1, v0)
            .setColor(r, g, b, a);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.disableBlend();
    }

    /** Uma imagem com bordas de tamanho fixo e meio que se repete. */
    public void blitNineSliced(ResourceLocation texture, int x, int y, int width, int height, int border, int u, int v,
        int uWidth, int vHeight) {
        int side = Math.min(border, Math.min(width, height) / 2);
        int[] xs = { x, x + side, x + width - side, x + width };
        int[] ys = { y, y + side, y + height - side, y + height };
        int[] us = { u, u + side, u + uWidth - side, u + uWidth };
        int[] vs = { v, v + side, v + vHeight - side, v + vHeight };
        for (int row = 0; row < 3; row++) for (int col = 0; col < 3; col++) {
            int tileU = us[col + 1] - us[col], tileV = vs[row + 1] - vs[row];
            if (tileU <= 0 || tileV <= 0) continue;
            for (int px = xs[col]; px < xs[col + 1]; px += tileU) for (int py = ys[row]; py < ys[row + 1]; py += tileV) blit(
                texture,
                px,
                py,
                us[col],
                vs[row],
                Math.min(tileU, xs[col + 1] - px),
                Math.min(tileV, ys[row + 1] - py));
        }
    }

    // Itens

    public void renderItem(ItemStack stack, int x, int y) {
        renderItem(minecraft.thePlayer, stack, x, y, 0);
    }

    public void renderItem(ItemStack stack, int x, int y, int seed) {
        renderItem(minecraft.thePlayer, stack, x, y, seed);
    }

    public void renderItem(ItemStack stack, int x, int y, int seed, int z) {
        renderItem(minecraft.thePlayer, minecraft.theWorld, stack, x, y, seed, z);
    }

    public void renderItem(EntityLivingBase entity, ItemStack stack, int x, int y, int seed) {
        renderItem(entity, entity == null ? null : entity.worldObj, stack, x, y, seed, 0);
    }

    public void renderFakeItem(ItemStack stack, int x, int y) {
        renderFakeItem(stack, x, y, 0);
    }

    public void renderFakeItem(ItemStack stack, int x, int y, int seed) {
        renderItem(null, minecraft.theWorld, stack, x, y, seed, 0);
    }

    private void renderItem(EntityLivingBase entity, World level, ItemStack stack, int x, int y, int seed, int z) {
        if (stack == null || stack.isEmpty()) return;
        if (ModelManager.INSTANCE.getItemModel(stack) == null) {
            renderLegacyItem(stack, x, y, z);
            return;
        }
        BakedModel model = ItemRenderer.INSTANCE.getModel(stack, level, entity, seed);
        pose.pushPose();
        pose.translate(x + 8, y + 8, ITEM_Z + (model.isGui3d() ? z : 0));
        pose.scale(16, -16, 16);
        boolean flat = !model.usesBlockLight();
        if (flat) Lighting.setupForFlatItems();
        ItemRenderer.INSTANCE.render(
            stack,
            ItemDisplayContext.GUI,
            false,
            pose,
            bufferSource,
            LightTexture.FULL_BRIGHT,
            OverlayTexture.NO_OVERLAY,
            model);
        flush();
        if (flat) Lighting.setupFor3DItems();
        pose.popPose();
    }

    /** Itens do 1.7.10 e de outros mods saem pelo desenhista deles, iguais aos dos inventários. */
    private void renderLegacyItem(ItemStack stack, int x, int y, int z) {
        flush();
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LIGHTING_BIT
                | GL11.GL_CURRENT_BIT);
        GL11.glPushMatrix();
        try {
            RenderHelper.enableGUIStandardItemLighting();
            MATRIX.clear();
            pose.last()
                .pose()
                .get(MATRIX);
            GL11.glMultMatrix(MATRIX);
            GL11.glTranslatef(0, 0, LEGACY_ITEM_Z + z);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glColor4f(1, 1, 1, 1);
            RenderItem.getInstance()
                .renderItemAndEffectIntoGUI(
                    minecraft.fontRenderer,
                    minecraft.getTextureManager(),
                    stack,
                    x,
                    y);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }

    public void renderItemDecorations(FontRenderer font, ItemStack stack, int x, int y) {
        renderItemDecorations(font, stack, x, y, null);
    }

    /** Quantidade e barra de desgaste. {@code text} troca a quantidade. */
    public void renderItemDecorations(FontRenderer font, ItemStack stack, int x, int y, String text) {
        if (stack == null || stack.isEmpty()) return;
        pose.pushPose();
        if (stack.getCount() != 1 || text != null) {
            String count = text == null ? String.valueOf(stack.getCount()) : text;
            pose.translate(0, 0, ITEM_COUNT_Z);
            drawString(font, count, x + 17 - font.width(count), y + 9, 0xFFFFFF, true);
        }
        if (stack.getItem()
            .showDurabilityBar(stack)) {
            float left = 1 - (float) stack.getItem()
                .getDurabilityForDisplay(stack);
            int color = Mth.hsvToRgb(Math.max(0, left) / 3, 1, 1) | 0xFF000000;
            int barX = x + 2, barY = y + 13;
            fill(RenderType.guiOverlay(), barX, barY, barX + 13, barY + 2, 0xFF000000);
            fill(RenderType.guiOverlay(), barX, barY, barX + Math.round(13 * left), barY + 1, color);
        }
        pose.popPose();
        ItemDecorations.render(this, font, stack, x, y);
    }

    // Dicas

    public void renderTooltip(FontRenderer font, ItemStack stack, int x, int y) {
        tooltipStack = stack;
        renderTooltip(font, getTooltipFromItem(minecraft, stack), Optional.empty(), x, y);
        tooltipStack = null;
    }

    /** As linhas que o 1.7.10 mostraria, com a cor da raridade na primeira. */
    public static List<Component> getTooltipFromItem(Minecraft minecraft, ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        Collection<?> legacy = stack.getTooltip(minecraft.thePlayer, minecraft.gameSettings.advancedItemTooltips);
        for (Object line : legacy) lines.add(
            Component.literal(line.toString())
                .withStyle(lines.isEmpty() ? stack.getRarity().rarityColor : net.minecraft.util.EnumChatFormatting.GRAY));
        return lines;
    }

    public void renderTooltip(FontRenderer font, List<Component> lines, Optional<TooltipComponent> image, ItemStack stack,
        int x, int y) {
        tooltipStack = stack;
        renderTooltip(font, lines, image, x, y);
        tooltipStack = null;
    }

    public void renderTooltip(FontRenderer font, List<Component> lines, Optional<TooltipComponent> image, int x, int y) {
        renderTooltipInternal(font, wrap(font, lines, x, image), x, y);
    }

    public void renderTooltip(FontRenderer font, Component text, int x, int y) {
        renderTooltip(font, List.of(text.getVisualOrderText()), x, y);
    }

    public void renderComponentTooltip(FontRenderer font, List<Component> lines, int x, int y) {
        renderTooltipInternal(font, wrap(font, lines, x, Optional.empty()), x, y);
    }

    public void renderComponentTooltip(FontRenderer font, List<? extends FormattedText> lines, int x, int y,
        ItemStack stack) {
        tooltipStack = stack;
        renderTooltipInternal(font, wrap(font, lines, x, Optional.empty()), x, y);
        tooltipStack = null;
    }

    public void renderTooltip(FontRenderer font, List<? extends FormattedCharSequence> lines, int x, int y) {
        List<ClientTooltipComponent> parts = new ArrayList<>();
        for (FormattedCharSequence line : lines) parts.add(ClientTooltipComponent.create(line));
        renderTooltipInternal(font, parts, x, y);
    }

    private List<ClientTooltipComponent> wrap(FontRenderer font, List<? extends FormattedText> lines, int mouseX,
        Optional<TooltipComponent> image) {
        return ClientHooks
            .gatherTooltipComponents(tooltipStack, lines, image, mouseX, guiWidth(), guiHeight(), font);
    }

    private void renderTooltipInternal(FontRenderer font, List<ClientTooltipComponent> parts, int mouseX, int mouseY) {
        if (parts.isEmpty()) return;
        ItemStack stack = ItemStacks.wrap(tooltipStack);
        RenderTooltipEvent.Pre before = new RenderTooltipEvent.Pre(
            stack,
            this,
            mouseX,
            mouseY,
            guiWidth(),
            guiHeight(),
            font,
            parts,
            null);
        NeoForge.EVENT_BUS.post(before);
        if (before.isCanceled()) return;
        mouseX = before.getX();
        mouseY = before.getY();
        font = before.getFont();

        int width = 0, height = parts.size() == 1 ? -2 : 0;
        for (ClientTooltipComponent part : parts) {
            width = Math.max(width, part.getWidth(font));
            height += part.getHeight();
        }
        int x = mouseX + 12, y = mouseY - 12;
        if (x + width > guiWidth()) x = Math.max(x - 24 - width, 4);
        if (y + height + 3 > guiHeight()) y = guiHeight() - height - 3;

        RenderTooltipEvent.Color colors = new RenderTooltipEvent.Color(
            stack,
            this,
            x,
            y,
            font,
            TooltipRenderUtil.BACKGROUND,
            TooltipRenderUtil.BORDER_TOP,
            TooltipRenderUtil.BORDER_BOTTOM,
            parts);
        NeoForge.EVENT_BUS.post(colors);

        pose.pushPose();
        TooltipRenderUtil.renderTooltipBackground(
            this,
            x,
            y,
            width,
            height,
            TOOLTIP_Z,
            colors.getBackgroundStart(),
            colors.getBackgroundEnd(),
            colors.getBorderStart(),
            colors.getBorderEnd());
        pose.translate(0, 0, TOOLTIP_Z);
        int lineY = y;
        for (int i = 0; i < parts.size(); i++) {
            parts.get(i)
                .renderText(font, x, lineY, pose.last()
                    .pose(), bufferSource);
            lineY += parts.get(i)
                .getHeight() + (i == 0 ? 2 : 0);
        }
        flush();
        lineY = y;
        for (int i = 0; i < parts.size(); i++) {
            parts.get(i)
                .renderImage(font, x, lineY, this);
            lineY += parts.get(i)
                .getHeight() + (i == 0 ? 2 : 0);
        }
        pose.popPose();
    }

    /** O item de que a dica em desenho fala, ou {@code null}. */
    public ItemStack getTooltipStack() {
        return tooltipStack;
    }

    /** Mostra a dica de um pedaço de texto. */
    public void renderComponentHoverEffect(FontRenderer font, Style style, int x, int y) {
        if (style == null || style.getHoverEvent() == null) return;
        HoverEvent hover = style.getHoverEvent();
        HoverEvent.ItemStackInfo item = hover.getValue(HoverEvent.Action.SHOW_ITEM);
        Component text = hover.getValue(HoverEvent.Action.SHOW_TEXT);
        if (item != null) renderTooltip(font, item.getItemStack(), x, y);
        else if (text != null)
            renderTooltip(font, font.split(text, Math.max(guiWidth() / 2, 200)), x, y);
    }
}
