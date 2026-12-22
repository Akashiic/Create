package net.createmod.catnip.render;

import com.akashic.modern.blaze3d.systems.RenderSystem;

import net.minecraft.util.ResourceLocation;

public interface BindableTexture {

	default void bind() {
		RenderSystem.setShaderTexture(0, getLocation());
	}

	ResourceLocation getLocation();

}
