package com.akashic.modern.world.level.block;

import java.util.Optional;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.IFluidBlock;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.common.SoundActions;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.IntegerProperty;
import com.akashic.modern.world.level.material.Fluids;

/**
 * Bloco líquido. É uma interface porque no 1.7.10 a água e a lava, os fluidos do Forge e os do port vêm de classes
 * diferentes; o {@code ModernKinds} a acrescenta às duas primeiras. Os do port são {@link ModernLiquidBlock}.
 */
public interface LiquidBlock extends BucketPickup {

    /** 0 é a fonte, de 1 a 7 o nível vai caindo e a partir de 8 o fluido está caindo. É o próprio metadata. */
    IntegerProperty LEVEL = BlockStateProperties.LEVEL;

    /** A fonte do fluido deste bloco. */
    default Fluid fluid() {
        if (this instanceof IFluidBlock forge) return forge.getFluid();
        return ((Block) this).getMaterial() == Material.lava ? Fluids.LAVA : Fluids.WATER;
    }

    @Override
    default ItemStack pickupBlock(EntityPlayer player, World level, BlockPos pos, BlockState state) {
        Item bucket = fluid().getBucket();
        if (!state.getFluidState()
            .isSource() || bucket == Items.AIR) return ItemStacks.EMPTY;
        level.setBlock(pos, BlockState.of(Blocks.air), 11);
        return new ItemStack(bucket);
    }

    @Override
    default Optional<SoundEvent> getPickupSound() {
        return Optional.ofNullable(
            fluid().getFluidType()
                .getSound(SoundActions.BUCKET_FILL));
    }
}
