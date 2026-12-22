package net.createmod.catnip.platform.services;

import javax.annotation.Nullable;

import net.createmod.catnip.annotations.ClientOnly;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.inventory.InventoryMenu;
import net.minecraft.world.IBlockAccess;
import com.akashic.modern.world.level.material.FluidState;

public interface ModFluidHelper<R> {
	@ClientOnly
	int getColor(R fluid, @Nullable IBlockAccess level, @Nullable BlockPos pos);

	int getLuminosity(R fluid);

	@ClientOnly
	@Nullable
	TextureAtlasSprite getStillTexture(R fluid);

	@ClientOnly
	default TextureAtlasSprite getStillTextureOrMissing(R fluid) {
		TextureAtlasSprite texture = this.getStillTexture(fluid);
		if (texture != null)
			return texture;

		return Minecraft.getMinecraft().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(MissingTextureAtlasSprite.getLocation());
	}

	boolean isLighterThanAir(R fluid);

	R toStack(FluidState state);
}
