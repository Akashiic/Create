package com.akashic.modern.client.renderer.block;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.LevelRenderer;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.phys.Vec3;

/**
 * Desenha um fluido no mundo com a forma do jogo moderno: a superfície desce até a altura média dos vizinhos em cada
 * canto e a textura gira para o lado da correnteza.
 */
public final class LiquidBlockRenderer {

    /** Recebe os vértices, de quatro em quatro, em coordenadas do bloco. A cor já vem escurecida pela face. */
    @FunctionalInterface
    public interface Sink {

        void vertex(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v,
            int light);
    }

    /** Folga que evita que a face do líquido brigue com a do bloco ao lado. */
    private static final float GAP = 0.001F;
    /** A partir desta altura o vizinho puxa o canto com muito mais força, e a beira de um lago fica reta. */
    private static final float TALL = 0.8F;

    private final IBlockAccess level;
    private final BlockPos pos;
    private final Fluid fluid;
    private final Sink sink;
    private float red, green, blue, alpha;
    private int light;

    private LiquidBlockRenderer(IBlockAccess level, BlockPos pos, Fluid fluid, Sink sink) {
        this.level = level;
        this.pos = pos;
        this.fluid = fluid;
        this.sink = sink;
    }

    /** @return se alguma face apareceu */
    public static boolean render(IBlockAccess level, BlockPos pos, FluidState state, Sink sink) {
        return !state.isEmpty() && new LiquidBlockRenderer(level, pos, state.getType(), sink).render(state);
    }

    private boolean render(FluidState state) {
        IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(state);
        TextureAtlasSprite still = sprite(look.getStillTexture(state, level, pos));
        TextureAtlasSprite flowing = sprite(look.getFlowingTexture(state, level, pos));
        ResourceLocation overlay = look.getOverlayTexture();
        int tint = look.getTintColor(state, level, pos);
        alpha = (tint >>> 24) / 255F;

        float own = heightAt(pos);
        float north = heightAt(pos.north()), south = heightAt(pos.south());
        float west = heightAt(pos.west()), east = heightAt(pos.east());
        float nw = 1, sw = 1, se = 1, ne = 1;
        if (own < 1) {
            nw = corner(own, north, west, pos.north().west());
            sw = corner(own, south, west, pos.south().west());
            se = corner(own, south, east, pos.south().east());
            ne = corner(own, north, east, pos.north().east());
        }

        boolean drawn = false;
        if (!isSame(pos.above())) {
            top(state, still, flowing, tint, nw - GAP, sw - GAP, se - GAP, ne - GAP);
            drawn = true;
        }
        if (isOpen(Direction.DOWN)) {
            shade(tint, 0.5F);
            light = lightAt(pos.below());
            float u0 = still.getU0(), u1 = still.getU1(), v0 = still.getV0(), v1 = still.getV1();
            vertex(0, GAP, 1, u0, v1);
            vertex(0, GAP, 0, u0, v0);
            vertex(1, GAP, 0, u1, v0);
            vertex(1, GAP, 1, u1, v1);
            drawn = true;
        }
        light = lightAt(pos);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!isOpen(side)) continue;
            boolean glass = overlay != null && showsOverlay(pos.relative(side));
            TextureAtlasSprite sprite = glass ? sprite(overlay) : flowing;
            shade(tint, side.getAxis() == Direction.Axis.Z ? 0.8F : 0.6F);
            switch (side) {
                case NORTH -> side(sprite, glass, 0, GAP, nw, 1, GAP, ne);
                case SOUTH -> side(sprite, glass, 1, 1 - GAP, se, 0, 1 - GAP, sw);
                case WEST -> side(sprite, glass, GAP, 1, sw, GAP, 0, nw);
                default -> side(sprite, glass, 1 - GAP, 0, ne, 1 - GAP, 1, se);
            }
            drawn = true;
        }
        return drawn;
    }

    private void top(FluidState state, TextureAtlasSprite still, TextureAtlasSprite flowing, int tint, float nw,
        float sw, float se, float ne) {
        Vec3 flow = state.getFlow(level, pos);
        float[] u = { 0, 0, 1, 1 }, v = { 0, 1, 1, 0 };
        TextureAtlasSprite sprite = still;
        if (flow.x != 0 || flow.z != 0) {
            sprite = flowing;
            // A textura que corre tem o dobro do tamanho: um bloco usa metade dela, girada em volta do meio.
            float angle = (float) (Mth.atan2(flow.z, flow.x) - Math.PI / 2);
            float sin = Mth.sin(angle) / 4, cos = Mth.cos(angle) / 4;
            u = new float[] { 0.5F - cos - sin, 0.5F - cos + sin, 0.5F + cos + sin, 0.5F + cos - sin };
            v = new float[] { 0.5F - cos + sin, 0.5F + cos + sin, 0.5F + cos - sin, 0.5F - cos - sin };
        }
        float shrink = sprite.uvShrinkRatio();
        float middleU = average(u), middleV = average(v);
        for (int i = 0; i < 4; i++) {
            u[i] = sprite.getU(Mth.lerp(shrink, u[i], middleU));
            v[i] = sprite.getV(Mth.lerp(shrink, v[i], middleV));
        }
        shade(tint, 1);
        light = lightAt(pos);
        vertex(0, nw, 0, u[0], v[0]);
        vertex(0, sw, 1, u[1], v[1]);
        vertex(1, se, 1, u[2], v[2]);
        vertex(1, ne, 0, u[3], v[3]);
        if (!isSeenFromBelow()) return;
        vertex(0, nw, 0, u[0], v[0]);
        vertex(1, ne, 0, u[3], v[3]);
        vertex(1, se, 1, u[2], v[2]);
        vertex(0, sw, 1, u[1], v[1]);
    }

    /** Face em pé, da esquerda para a direita de quem olha de fora, e a de trás, para quem está no líquido. */
    private void side(TextureAtlasSprite sprite, boolean outsideOnly, float x0, float z0, float height0, float x1,
        float z1, float height1) {
        float u0 = sprite.getU(0), u1 = sprite.getU(0.5F);
        float v0 = sprite.getV((1 - height0) / 2), v1 = sprite.getV((1 - height1) / 2), bottom = sprite.getV(0.5F);
        vertex(x0, height0, z0, u0, v0);
        vertex(x1, height1, z1, u1, v1);
        vertex(x1, GAP, z1, u1, bottom);
        vertex(x0, GAP, z0, u0, bottom);
        if (outsideOnly) return;
        vertex(x0, GAP, z0, u0, bottom);
        vertex(x1, GAP, z1, u1, bottom);
        vertex(x1, height1, z1, u1, v1);
        vertex(x0, height0, z0, u0, v0);
    }

    // Forma

    private boolean isSame(BlockPos at) {
        return level.getFluidState(at)
            .getType()
            .isSame(fluid);
    }

    /** Se a face não encosta no mesmo líquido nem em um bloco que a tapa inteira. */
    private boolean isOpen(Direction side) {
        BlockPos next = pos.relative(side);
        if (isSame(next)) return false;
        BlockState there = level.getBlockState(next);
        return !there.canOcclude() || !there.getFaceOcclusionShape(level, next, side.getOpposite())
            .isFaceFull(side.getOpposite());
    }

    /** Altura do líquido em {@code at}; 0 se não há, negativa se o lugar é sólido e não deve puxar o canto. */
    private float heightAt(BlockPos at) {
        FluidState there = level.getFluidState(at);
        if (there.getType()
            .isSame(fluid)) return isSame(at.above()) ? 1 : there.getOwnHeight();
        return level.getBlockState(at)
            .isSolid() ? -1 : 0;
    }

    private float corner(float own, float a, float b, BlockPos diagonal) {
        if (a >= 1 || b >= 1) return 1;
        float across = a > 0 || b > 0 ? heightAt(diagonal) : -1;
        if (across >= 1) return 1;
        float sum = 0, weight = 0;
        for (float height : new float[] { own, a, b, across }) {
            if (height < 0) continue;
            float w = height >= TALL ? 10 : 1;
            sum += height * w;
            weight += w;
        }
        return sum / weight;
    }

    /** A superfície só é desenhada por baixo se der para chegar embaixo dela. */
    private boolean isSeenFromBelow() {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            BlockPos at = pos.offset(x, 1, z);
            if (!isSame(at) && !level.getBlockState(at)
                .isSolidRender()) return true;
        }
        return false;
    }

    private boolean showsOverlay(BlockPos at) {
        Block block = level.getBlockState(at)
            .getBlock();
        return block == Blocks.glass || block == Blocks.stained_glass || block.isLeaves(level, at.getX(), at.getY(), at.getZ());
    }

    // Cor e luz

    private void shade(int tint, float shade) {
        red = (tint >> 16 & 255) / 255F * shade;
        green = (tint >> 8 & 255) / 255F * shade;
        blue = (tint & 255) / 255F * shade;
    }

    /** O líquido pega a luz de cima quando ela é mais forte que a do lugar dele. */
    private int lightAt(BlockPos at) {
        int here = LevelRenderer.getLightColor(level, at), above = LevelRenderer.getLightColor(level, at.above());
        return Math.max(here & 0xFFFF, above & 0xFFFF) | Math.max(here & 0xFFFF0000, above & 0xFFFF0000);
    }

    private void vertex(float x, float y, float z, float u, float v) {
        sink.vertex(x, y, z, red, green, blue, alpha, u, v, light);
    }

    private static float average(float[] values) {
        return (values[0] + values[1] + values[2] + values[3]) / 4;
    }

    private static TextureAtlasSprite sprite(ResourceLocation texture) {
        return ModelManager.INSTANCE.getSprite(texture == null ? "missingno" : texture.toString());
    }
}
