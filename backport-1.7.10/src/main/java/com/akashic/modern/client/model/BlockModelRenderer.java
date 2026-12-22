package com.akashic.modern.client.model;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.ForgeHooksClient;

import com.akashic.modern.client.color.block.BlockColors;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.ChunkRenderTypeSet;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.neoforge.common.util.TriState;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;

/** Desenha no mundo os modelos dos blocos do port. Não guarda estado, porque a Angelica o chama de várias threads. */
@ThreadSafeISBRH(perThread = false)
public class BlockModelRenderer implements ISimpleBlockRenderingHandler {

    // Claridade de cada face no jogo, sem luz suave: baixo, cima, norte, sul, oeste, leste.
    private static final float[] FACE_SHADE = { 0.5F, 1, 0.8F, 0.8F, 0.6F, 0.6F };
    private static final Direction[] SIDES = Direction.values();

    private final int id;

    public BlockModelRenderer(int id) {
        this.id = id;
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess level, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        if (!(block instanceof ModernBlock modern)) return false;
        if (!state.is(block)) state = block.defaultBlockState();
        if (!modern.hasModel(state)) return false;

        BakedModel model = ModelManager.INSTANCE.getModel(state);
        ModelData data = model.getModelData(level, pos, state, level.getModelData(pos));
        long seed = modern.getSeed(state, pos);
        Random random = new Random(seed);
        ChunkRenderTypeSet types = model.getRenderTypes(state, random, data);
        int pass = ForgeHooksClient.getWorldRenderPass();
        boolean smooth = Minecraft.isAmbientOcclusionEnabled();
        boolean emits = smooth && modern.getLightEmission(state, level, pos) != 0;
        Tessellator tessellator = SmoothLight.tessellator();
        boolean drawn = false;
        for (int i = 0; i <= SIDES.length; i++) {
            Direction side = i == SIDES.length ? null : SIDES[i];
            for (RenderType type : types) {
                if (pass >= 0 && (type.isTranslucent() ? 1 : 0) != pass) continue;
                random.setSeed(seed);
                List<BakedQuad> quads = model.getQuads(state, side, random, data, type);
                if (quads.isEmpty()) continue;
                // O modelo pode pedir luz suave até em bloco que ilumina.
                TriState wanted = smooth ? model.useAmbientOcclusion(state, data, type) : TriState.FALSE;
                boolean ao = wanted.isTrue() || wanted.isDefault() && !emits;
                if (side != null && !renderer.renderAllFaces
                    && !block.shouldSideBeRendered(
                        level,
                        x + side.getStepX(),
                        y + side.getStepY(),
                        z + side.getStepZ(),
                        side.ordinal()))
                    continue;
                for (BakedQuad quad : quads)
                    draw(quad, side, state, level, pos, ao, tessellator, renderer.overrideBlockTexture);
                drawn = true;
            }
        }
        SmoothLight.reset(tessellator);
        return drawn;
    }

    private static void draw(BakedQuad quad, Direction side, BlockState state, IBlockAccess level, BlockPos pos,
        boolean modelAo, Tessellator t, IIcon override) {
        Block block = state.getBlock();
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        boolean ao = modelAo && quad.hasAmbientOcclusion();
        int color = quad.isTinted() ? BlockColors.INSTANCE.getColor(state, level, pos, quad.getTintIndex()) : 0xFFFFFF;
        // Com luz suave quem escurece as faces é a Angelica.
        float shade = quad.isShade() && !(ao && SmoothLight.AVAILABLE) ? FACE_SHADE[quad.getDirection()
            .ordinal()] : 1;
        SmoothLight.quad(t, ao, !quad.isShade());
        float r = (color >> 16 & 255) / 255F * shade, g = (color >> 8 & 255) / 255F * shade,
            b = (color & 255) / 255F * shade;

        Direction lit = side != null ? side : touching(quad);
        int light = lit == null ? block.getMixedBrightnessForBlock(level, x, y, z)
            : block.getMixedBrightnessForBlock(
                level,
                x + lit.getStepX(),
                y + lit.getStepY(),
                z + lit.getStepZ());
        for (int i = 0; i < 4; i++) {
            int own = quad.color(i);
            t.setColorOpaque_F((own & 255) / 255F * r, (own >> 8 & 255) / 255F * g, (own >> 16 & 255) / 255F * b);
            t.setBrightness(maxLight(light, quad.light(i)));
            double u = quad.u(i), v = quad.v(i);
            if (override != null) {
                // A rachadura cobre a face inteira, seja qual for a textura do modelo.
                u = override.getInterpolatedU(crackU(quad, i) * 16);
                v = override.getInterpolatedV(crackV(quad, i) * 16);
            }
            t.addVertexWithUV(x + quad.x(i), y + quad.y(i), z + quad.z(i), u, v);
        }
    }

    /** Lado do bloco em que o quad está encostado, de onde vem a luz dele; nulo se estiver para dentro. */
    private static Direction touching(BakedQuad quad) {
        Direction d = quad.getDirection();
        float edge = d.getAxisDirection()
            .getStep() > 0 ? 1 : 0;
        for (int i = 0; i < 4; i++) {
            float along = (float) d.getAxis()
                .choose(quad.x(i), quad.y(i), quad.z(i));
            if (edge == 1 ? along < 0.9999F : along > 0.0001F) return null;
        }
        return d;
    }

    private static int maxLight(int a, int b) {
        return Math.max(a & 0xFFFF, b & 0xFFFF) | Math.max(a & 0xFFFF0000, b & 0xFFFF0000);
    }

    private static float crackU(BakedQuad quad, int i) {
        return switch (quad.getDirection()) {
            case DOWN, UP, SOUTH -> quad.x(i);
            case NORTH -> 1 - quad.x(i);
            case WEST -> quad.z(i);
            case EAST -> 1 - quad.z(i);
        };
    }

    private static float crackV(BakedQuad quad, int i) {
        return switch (quad.getDirection()) {
            case DOWN -> 1 - quad.z(i);
            case UP -> quad.z(i);
            default -> 1 - quad.y(i);
        };
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {}

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public int getRenderId() {
        return id;
    }
}
