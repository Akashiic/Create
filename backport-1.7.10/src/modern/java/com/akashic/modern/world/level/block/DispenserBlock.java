package com.akashic.modern.world.level.block;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.world.level.ItemLike;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DirectionProperty;

/** Ejetor. É interface para valer no do 1.7.10, que a recebe do {@code ModernKinds}. */
public interface DispenserBlock {

    DirectionProperty FACING = BlockStateProperties.FACING;
    BooleanProperty TRIGGERED = BlockStateProperties.TRIGGERED;

    static void registerBehavior(ItemLike item, IBehaviorDispenseItem behavior) {
        BlockDispenser.dispenseBehaviorRegistry.putObject(item.asItem(), behavior);
    }

    static IBehaviorDispenseItem getBehavior(ItemLike item) {
        return (IBehaviorDispenseItem) BlockDispenser.dispenseBehaviorRegistry.getObject(item.asItem());
    }

    default IBehaviorDispenseItem getDispenseMethod(World level, ItemStack stack) {
        return getBehavior(stack.getItem());
    }
}
