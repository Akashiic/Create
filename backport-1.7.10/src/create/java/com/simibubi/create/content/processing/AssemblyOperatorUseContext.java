package com.simibubi.create.content.processing;

import javax.annotation.Nullable;

import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.BlockHitResult;

public class AssemblyOperatorUseContext extends BlockPlaceContext {
	public AssemblyOperatorUseContext(World p_i50056_1_, @Nullable EntityPlayer p_i50056_2_, InteractionHand p_i50056_3_, ItemStack p_i50056_4_, BlockHitResult p_i50056_5_) {
		super(p_i50056_1_, p_i50056_2_, p_i50056_3_, p_i50056_4_, p_i50056_5_);
	}
}
