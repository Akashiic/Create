package com.simibubi.create.api.equipment.potatoCannon;

import java.util.function.Function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.BlockHitResult;

public interface PotatoProjectileBlockHitAction {
	Codec<PotatoProjectileBlockHitAction> CODEC = CreateBuiltInRegistries.POTATO_PROJECTILE_BLOCK_HIT_ACTION.byNameCodec()
		.dispatch(PotatoProjectileBlockHitAction::codec, Function.identity());

	boolean execute(World level, ItemStack projectile, BlockHitResult ray);

	MapCodec<? extends PotatoProjectileBlockHitAction> codec();
}
