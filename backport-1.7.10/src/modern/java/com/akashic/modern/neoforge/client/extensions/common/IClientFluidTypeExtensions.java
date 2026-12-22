package com.akashic.modern.neoforge.client.extensions.common;

import net.minecraft.block.Block;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fluids.Fluid;

import org.joml.Vector3f;

import com.akashic.modern.blaze3d.shaders.FogShape;
import com.akashic.modern.client.Camera;
import com.akashic.modern.client.renderer.FogRenderer.FogMode;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;

/** Aparência de um fluido: texturas, cor e névoa de quem está dentro dele. */
public interface IClientFluidTypeExtensions {

    /** Fluido sem aparência, como a ausência de fluido. */
    IClientFluidTypeExtensions DEFAULT = new IClientFluidTypeExtensions() {};

    static IClientFluidTypeExtensions of(FluidState state) {
        return of(state.getType());
    }

    /** Fluidos de outros mods guardam a aparência no próprio {@link Fluid}. */
    static IClientFluidTypeExtensions of(Fluid fluid) {
        IClientFluidTypeExtensions own = of(fluid.getFluidType());
        return own == DEFAULT ? new Legacy(fluid.getSource()) : own;
    }

    static IClientFluidTypeExtensions of(FluidType type) {
        if (type.renderProperties() instanceof IClientFluidTypeExtensions known) return known;
        IClientFluidTypeExtensions[] given = { DEFAULT };
        type.initializeClient(extensions -> given[0] = extensions);
        type.setRenderProperties(given[0]);
        return given[0];
    }

    /** Cor que multiplica a textura, em ARGB. */
    default int getTintColor() {
        return 0xFFFFFFFF;
    }

    default int getTintColor(FluidState state, IBlockAccess level, BlockPos pos) {
        return getTintColor();
    }

    default int getTintColor(FluidStack stack) {
        return getTintColor();
    }

    default ResourceLocation getStillTexture() {
        return null;
    }

    default ResourceLocation getStillTexture(FluidState state, IBlockAccess level, BlockPos pos) {
        return getStillTexture();
    }

    default ResourceLocation getStillTexture(FluidStack stack) {
        return getStillTexture();
    }

    default ResourceLocation getFlowingTexture() {
        return null;
    }

    default ResourceLocation getFlowingTexture(FluidState state, IBlockAccess level, BlockPos pos) {
        return getFlowingTexture();
    }

    default ResourceLocation getFlowingTexture(FluidStack stack) {
        return getFlowingTexture();
    }

    /** Textura do lado que encosta em vidro e folhas; {@code null} se for a mesma. */
    default ResourceLocation getOverlayTexture() {
        return null;
    }

    default Vector3f modifyFogColor(Camera camera, float partialTick, WorldClient level, int renderDistance,
        float darkenWorldAmount, Vector3f fluidFogColor) {
        return fluidFogColor;
    }

    default void modifyFogRender(Camera camera, FogMode mode, float renderDistance, float partialTick,
        float nearDistance, float farDistance, FogShape shape) {}

    record Legacy(Fluid fluid) implements IClientFluidTypeExtensions {

        private static ResourceLocation name(IIcon icon) {
            return new ResourceLocation(icon == null ? "missingno" : icon.getIconName());
        }

        /** O 1.7.10 guarda a cor sem opacidade. */
        private static int opaque(int color) {
            return color >>> 24 == 0 ? color | 0xFF000000 : color;
        }

        @Override
        public int getTintColor() {
            return opaque(fluid.getColor());
        }

        @Override
        public int getTintColor(FluidStack stack) {
            return stack.isEmpty() ? getTintColor() : opaque(fluid.getColor(stack.toLegacy()));
        }

        @Override
        public ResourceLocation getStillTexture() {
            return name(fluid.getStillIcon());
        }

        @Override
        public ResourceLocation getStillTexture(FluidStack stack) {
            return stack.isEmpty() ? getStillTexture() : name(fluid.getIcon(stack.toLegacy()));
        }

        @Override
        public ResourceLocation getFlowingTexture() {
            IIcon flowing = fluid.getFlowingIcon();
            return flowing == null ? getStillTexture() : name(flowing);
        }

        // No mundo quem manda é o bloco: o Et Futurum, por exemplo, troca a textura e a cor da água só nele.

        @Override
        public int getTintColor(FluidState state, IBlockAccess level, BlockPos pos) {
            Block block = state.createLegacyBlock()
                .getBlock();
            return block == Blocks.air ? getTintColor()
                : opaque(block.colorMultiplier(level, pos.getX(), pos.getY(), pos.getZ()));
        }

        @Override
        public ResourceLocation getStillTexture(FluidState state, IBlockAccess level, BlockPos pos) {
            IIcon icon = blockIcon(state, 1);
            return icon == null ? getStillTexture() : name(icon);
        }

        @Override
        public ResourceLocation getFlowingTexture(FluidState state, IBlockAccess level, BlockPos pos) {
            IIcon icon = blockIcon(state, 2);
            return icon == null ? getFlowingTexture() : name(icon);
        }

        private static IIcon blockIcon(FluidState state, int side) {
            BlockState block = state.createLegacyBlock();
            return block.isAir() ? null
                : block.getBlock()
                    .getIcon(side, block.getMeta());
        }
    }
}
