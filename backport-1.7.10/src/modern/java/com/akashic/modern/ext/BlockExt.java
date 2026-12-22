package com.akashic.modern.ext;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.BlockItems;
import com.akashic.modern.world.level.ItemLike;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.VanillaStates;

/** Métodos do jogo moderno acrescentados a {@link Block}. */
public interface BlockExt extends ItemLike {

    default BlockState defaultBlockState() {
        return VanillaStates.defaultState((Block) this);
    }

    @Override
    default Item asItem() {
        return BlockItems.get((Block) this);
    }

    default String getDescriptionId() {
        return ((Block) this).getUnlocalizedName() + ".name";
    }

    default MutableComponent getName() {
        return Component.translatable(getDescriptionId());
    }

    default Holder<Block> builtInRegistryHolder() {
        return BuiltInRegistries.BLOCK.wrapAsHolder((Block) this);
    }

    default float getExplosionResistance() {
        return ((Block) this).getExplosionResistance(null);
    }

    default float defaultDestroyTime() {
        return ((Block) this).getBlockHardness(null, 0, 0, 0);
    }

    default float getFriction() {
        return ((Block) this).slipperiness;
    }
}
