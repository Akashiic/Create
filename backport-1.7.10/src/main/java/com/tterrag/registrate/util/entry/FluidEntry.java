package com.tterrag.registrate.util.entry;

import java.util.Optional;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.neoforge.fluids.BaseFlowingFluid;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.Items;
import com.tterrag.registrate.AbstractRegistrate;

/** Fluido declarado por um registrate. O objeto guardado é o fluido correndo; a fonte sai de {@link #getSource}. */
public class FluidEntry<T extends BaseFlowingFluid> extends RegistryEntry<Fluid, T> {

    public FluidEntry(AbstractRegistrate<?> owner, ResourceKey<Fluid> key) {
        super(owner, key);
    }

    @SuppressWarnings("unchecked")
    public <S extends BaseFlowingFluid> S getSource() {
        return (S) get().getSource();
    }

    public FluidType getType() {
        return get().getFluidType();
    }

    /** Bloco do fluido no mundo; vazio nos fluidos que só existem em tanques. */
    @SuppressWarnings("unchecked")
    public <B extends Block> Optional<B> getBlock() {
        Block block = getSource().defaultFluidState()
            .createLegacyBlock()
            .getBlock();
        return block == Blocks.air ? Optional.empty() : Optional.of((B) block);
    }

    @SuppressWarnings("unchecked")
    public <I extends Item> Optional<I> getBucket() {
        Item bucket = get().getBucket();
        return bucket == null || bucket == Items.AIR ? Optional.empty() : Optional.of((I) bucket);
    }
}
