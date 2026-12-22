package com.akashic.modern.world.level.block;

import java.util.Optional;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;

/** Bloco que pode guardar uma fonte de água. Quem lembra que ela está lá é a NeoStates. */
public interface SimpleWaterloggedBlock extends BucketPickup, LiquidBlockContainer {

    @Override
    default boolean canPlaceLiquid(EntityPlayer player, IBlockAccess level, BlockPos pos, BlockState state,
        Fluid fluid) {
        return fluid == Fluids.WATER;
    }

    @Override
    default boolean placeLiquid(World level, BlockPos pos, BlockState state, FluidState fluid) {
        if (state.getValue(BlockStateProperties.WATERLOGGED) || fluid.getType() != Fluids.WATER) return false;
        if (!level.isRemote) {
            level.setBlock(pos, state.setValue(BlockStateProperties.WATERLOGGED, true), 3);
            level.scheduleTick(pos, fluid.getType(), Fluids.WATER.getTickDelay(level));
        }
        return true;
    }

    @Override
    default ItemStack pickupBlock(EntityPlayer player, World level, BlockPos pos, BlockState state) {
        if (!state.getValue(BlockStateProperties.WATERLOGGED)) return ItemStacks.EMPTY;
        BlockState dry = state.setValue(BlockStateProperties.WATERLOGGED, false);
        level.setBlock(pos, dry, 3);
        if (!dry.canSurvive(level, pos)) level.destroyBlock(pos, true);
        return ItemStacks.of(Items.WATER_BUCKET);
    }

    @Override
    default Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL);
    }
}
