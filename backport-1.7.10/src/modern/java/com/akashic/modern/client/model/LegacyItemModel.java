package com.akashic.modern.client.model;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;

import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.block.model.ItemTransform;
import com.akashic.modern.client.renderer.block.model.ItemTransforms;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Item desenhado pelo próprio 1.7.10, posto no mesmo cubo e com as mesmas posições que o jogo moderno usa para itens
 * planos e blocos. Não tem quads: quem desenha é {@link #draw}.
 */
public final class LegacyItemModel implements BakedModel {

    private static final LegacyItemModel FLAT = new LegacyItemModel(false);
    private static final LegacyItemModel BLOCK = new LegacyItemModel(true);
    private static final RenderBlocks RENDER_BLOCKS = new RenderBlocks();

    private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");

    private final boolean block;
    private final ItemTransforms transforms;

    private LegacyItemModel(boolean block) {
        this.block = block;
        transforms = block
            ? ItemTransforms.of(
                c -> switch (c) {
                    case GUI -> transform(30, 225, 0, 0, 0.625F);
                    case GROUND -> transform(0, 0, 0, 3, 0.25F);
                    case FIXED -> transform(0, 0, 0, 0, 0.5F);
                    case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> transform(75, 45, 0, 2.5F, 0.375F);
                    case FIRST_PERSON_RIGHT_HAND -> transform(0, 45, 0, 0, 0.4F);
                    case FIRST_PERSON_LEFT_HAND -> transform(0, 225, 0, 0, 0.4F);
                    default -> ItemTransform.NO_TRANSFORM;
                })
            : ItemTransforms.of(
                c -> switch (c) {
                    case GROUND -> transform(0, 0, 0, 2, 0.5F);
                    case HEAD -> new ItemTransform(
                        new Vector3f(0, 180, 0),
                        new Vector3f(0, 13, 7).div(16),
                        new Vector3f(1));
                    case FIXED -> transform(0, 180, 0, 0, 1);
                    case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> new ItemTransform(
                        new Vector3f(),
                        new Vector3f(0, 3, 1).div(16),
                        new Vector3f(0.55F));
                    case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> new ItemTransform(
                        new Vector3f(0, -90, 25),
                        new Vector3f(1.13F, 3.2F, 1.13F).div(16),
                        new Vector3f(0.68F));
                    default -> ItemTransform.NO_TRANSFORM;
                });
    }

    private static ItemTransform transform(float x, float y, float z, float up, float scale) {
        return new ItemTransform(new Vector3f(x, y, z), new Vector3f(0, up / 16, 0), new Vector3f(scale));
    }

    public static LegacyItemModel of(ItemStack stack) {
        return !stack.isEmpty() && isBlock(stack) ? BLOCK : FLAT;
    }

    private static boolean isBlock(ItemStack stack) {
        if (custom(stack) != null) return true;
        return stack.getItemSpriteNumber() == 0 && stack.getItem() instanceof ItemBlock
            && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(stack.getItem()).getRenderType());
    }

    private static IItemRenderer custom(ItemStack stack) {
        return MinecraftForgeClient.getItemRenderer(stack, IItemRenderer.ItemRenderType.ENTITY);
    }

    /** Desenha no cubo de 0 a 1, com a matriz, a luz e o sombreamento já prontos. */
    public void draw(ItemStack stack) {
        TextureManager textures = Minecraft.getMinecraft()
            .getTextureManager();
        textures.bindTexture(textures.getResourceLocation(stack.getItemSpriteNumber()));
        IItemRenderer custom = custom(stack);
        if (custom != null) {
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            custom.renderItem(IItemRenderer.ItemRenderType.ENTITY, stack, RENDER_BLOCKS, null);
        } else if (block) {
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            // O jogo antigo desenha os blocos virados um quarto de volta em relação ao moderno.
            GL11.glRotatef(-90, 0, 1, 0);
            RENDER_BLOCKS.renderBlockAsItem(Block.getBlockFromItem(stack.getItem()), stack.getItemDamage(), 1);
        } else {
            GL11.glTranslatef(0, 0, 8.5F / 16);
            for (int pass = 0; pass < stack.getItem()
                .getRenderPasses(stack.getItemDamage()); pass++) {
                IIcon icon = stack.getItem()
                    .getIcon(stack, pass);
                if (icon == null) continue;
                int c = stack.getItem()
                    .getColorFromItemStack(stack, pass);
                GL11.glColor4f((c >> 16 & 255) / 255F, (c >> 8 & 255) / 255F, (c & 255) / 255F, 1);
                // O 1.7.10 desenha o item espelhado, porque na mão ele é visto por trás.
                extrude(icon, icon.getMinU(), icon.getMinV(), icon.getMaxU(), icon.getMaxV());
                if (stack.hasEffect(pass)) glint(icon);
            }
            GL11.glColor4f(1, 1, 1, 1);
        }
    }

    private static void extrude(IIcon icon, float left, float top, float right, float bottom) {
        net.minecraft.client.renderer.ItemRenderer.renderItemIn2D(
            Tessellator.instance,
            left,
            top,
            right,
            bottom,
            icon.getIconWidth(),
            icon.getIconHeight(),
            1 / 16F);
    }

    private static void glint(IIcon icon) {
        int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(GLINT);
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        RenderType.drawGlint(1 / 8F, () -> extrude(icon, 0, 0, 1, 1));
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDepthMask(true);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, Random random, ModelData data, RenderType type) {
        return List.of();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    /** Verdadeiro para o que aparece com volume, como blocos. */
    @Override
    public boolean isGui3d() {
        return block;
    }

    @Override
    public boolean usesBlockLight() {
        return block;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return ModelManager.INSTANCE.getSprite("missingno");
    }

    @Override
    public ItemTransforms getTransforms() {
        return transforms;
    }
}
