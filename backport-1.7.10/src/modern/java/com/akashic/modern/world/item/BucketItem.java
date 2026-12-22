package com.akashic.modern.world.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.common.SoundActions;
import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.level.block.LiquidBlockContainer;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.phys.BlockHitResult;

/**
 * Balde, vazio ou com um fluido. É uma interface para valer também nos do 1.7.10, que a recebem do {@code ModernKinds}. Os
 * dos fluidos do port são {@code ModernBucketItem}.
 */
public interface BucketItem extends DispensibleContainerItem {

    /** A fonte do fluido que está dentro, ou {@link Fluids#EMPTY}. */
    default Fluid content() {
        net.minecraftforge.fluids.FluidStack fluid = FluidContainerRegistry
            .getFluidForFilledItem(new ItemStack(asItem()));
        return fluid == null ? Fluids.EMPTY : fluid.getFluid();
    }

    /** Se é um balde comum, e não uma classe que outro mod derivou dele. */
    default boolean isPlain() {
        return ((Object) this).getClass() == ItemBucket.class;
    }

    static boolean isPlain(Item item) {
        return item instanceof BucketItem bucket && bucket.isPlain();
    }

    /** Se o bloco guarda este fluido dentro dele, em vez de dar lugar a ele. */
    static boolean canBlockContainFluid(EntityPlayer player, World level, BlockPos pos, BlockState state, Fluid fluid) {
        return state.getBlock() instanceof LiquidBlockContainer container
            && container.canPlaceLiquid(player, level, pos, state, fluid);
    }

    @Override
    default boolean emptyContents(EntityPlayer player, World level, BlockPos pos, BlockHitResult hit,
        ItemStack container) {
        Fluid fluid = content();
        if (fluid == Fluids.EMPTY) return false;
        BlockState state = level.getBlockState(pos);
        boolean contains = canBlockContainFluid(player, level, pos, state, fluid);
        boolean givesWay = state.isAir() || state.canBeReplaced(fluid);
        if (!contains && !givesWay) return hit != null
            && emptyContents(player, level, hit.getBlockPos().relative(hit.getDirection()), null, container);

        FluidType type = fluid.getFluidType();
        FluidStack stack = new FluidStack(fluid, FluidType.BUCKET_VOLUME);
        if (type.isVaporizedOnPlacement(level, pos, stack)) {
            type.onVaporize(player, level, pos, stack);
            return true;
        }
        if (contains) {
            ((LiquidBlockContainer) state.getBlock()).placeLiquid(level, pos, state, fluid.defaultFluidState());
        } else {
            BlockState liquid = fluid.defaultFluidState()
                .createLegacyBlock();
            if (liquid.isAir()) return false;
            if (!level.isRemote && !state.isAir() && !state.liquid()) level.destroyBlock(pos, true);
            if (!level.setBlock(pos, liquid, 11) && !state.getFluidState()
                .isSource()) return false;
        }
        SoundEvent sound = type.getSound(player, level, pos, SoundActions.BUCKET_EMPTY);
        if (sound != null) level.playSound(player, pos, sound, SoundSource.BLOCKS, 1, 1);
        return true;
    }
}
