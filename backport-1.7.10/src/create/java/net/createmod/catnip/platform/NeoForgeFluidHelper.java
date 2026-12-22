package net.createmod.catnip.platform;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.inventory.InventoryMenu;
import net.minecraft.world.IBlockAccess;
import com.akashic.modern.world.level.material.FluidState;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

import net.createmod.catnip.platform.services.ModFluidHelper;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.world.level.material.Fluid;

import com.akashic.modern.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import com.akashic.modern.neoforge.fluids.FluidStack;

public class NeoForgeFluidHelper implements ModFluidHelper<FluidStack> {
	@SideOnly(Side.CLIENT)
	@Override
	public int getColor(FluidStack stack, @Nullable IBlockAccess level, @Nullable BlockPos pos) {
		Fluid fluid = stack.getFluid();
		IClientFluidTypeExtensions extension = IClientFluidTypeExtensions.of(fluid);
		if (level == null || pos == null)
			return extension.getTintColor(stack);
		return extension.getTintColor(fluid.defaultFluidState(), level, pos);
	}

	@Override
	public int getLuminosity(FluidStack fluid) {
		return fluid.getFluid().getFluidType().getLightLevel();
	}

	@SideOnly(Side.CLIENT)
	@Override
	@Nullable
	public TextureAtlasSprite getStillTexture(FluidStack fluid) {
		ResourceLocation id = IClientFluidTypeExtensions.of(fluid.getFluid()).getStillTexture(fluid);
		return id == null ? null : Minecraft.getMinecraft().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(id);
	}

	@Override
	public boolean isLighterThanAir(FluidStack fluid) {
		return fluid.getFluid().getFluidType().isLighterThanAir();
	}

	@Override
	public FluidStack toStack(FluidState state) {
		return new FluidStack(state.getType(), 1000);
	}
}
