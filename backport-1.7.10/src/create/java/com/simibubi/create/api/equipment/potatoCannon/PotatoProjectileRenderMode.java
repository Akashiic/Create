package com.simibubi.create.api.equipment.potatoCannon;

import java.util.function.Function;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public interface PotatoProjectileRenderMode {
	Codec<PotatoProjectileRenderMode> CODEC = CreateBuiltInRegistries.POTATO_PROJECTILE_RENDER_MODE.byNameCodec()
		.dispatch(PotatoProjectileRenderMode::codec, Function.identity());

	@SideOnly(Side.CLIENT)
	void transform(PoseStack ms, PotatoProjectileEntity entity, float pt);

	MapCodec<? extends PotatoProjectileRenderMode> codec();
}
