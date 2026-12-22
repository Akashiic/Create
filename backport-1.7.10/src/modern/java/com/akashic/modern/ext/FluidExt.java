package com.akashic.modern.ext;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.neoforge.fluids.LegacyFluids;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FlowingFluid;
import com.akashic.modern.world.level.material.FlowingTwin;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;

/**
 * Métodos do jogo moderno acrescentados a {@link Fluid}. As respostas daqui valem para a água, a lava e os fluidos de
 * outros mods; os do port respondem por {@link com.akashic.modern.neoforge.fluids.BaseFlowingFluid}.
 */
public interface FluidExt extends FlowingFluid {

    private Fluid fluid() {
        return (Fluid) this;
    }

    @Override
    default Fluid getSource() {
        return fluid();
    }

    @Override
    default Fluid getFlowing() {
        return fluid() == Fluids.EMPTY ? fluid() : FlowingTwin.of(fluid());
    }

    default FluidState defaultFluidState() {
        if (fluid() == Fluids.EMPTY) return FluidState.EMPTY;
        return getSource() == this ? FluidState.source(fluid()) : new FluidState(fluid(), 7, false);
    }

    default boolean isSource(FluidState state) {
        return getSource() == this && fluid() != Fluids.EMPTY;
    }

    default int getAmount(FluidState state) {
        return state.level();
    }

    default boolean isSame(Fluid other) {
        return other != null && getSource() == other.getSource();
    }

    /** As tags modernas listam a fonte e o fluido correndo; basta um deles para valer para os dois. */
    default boolean is(TagKey<Fluid> tag) {
        return TagManager.contains(tag, fluid()) || TagManager.contains(tag, getSource());
    }

    default Holder<Fluid> builtInRegistryHolder() {
        return BuiltInRegistries.FLUID.wrapAsHolder(fluid());
    }

    default FluidType getFluidType() {
        return LegacyFluids.type(fluid());
    }

    /** Balde cheio deste fluido, ou {@code Items.AIR} se não houver. */
    default Item getBucket() {
        return LegacyFluids.bucket(getSource());
    }

    /** Bloco que representa este estado no mundo; ar se o fluido não tem bloco. */
    default BlockState legacyBlockOf(FluidState state) {
        Block block = getSource().getBlock();
        return block == null || state.isEmpty() ? BlockState.of(Blocks.air) : BlockState.of(block, state.toBlockLevel());
    }

    @Override
    default int getTickDelay(World level) {
        return LegacyFluids.tickDelay(getSource(), level);
    }

    @Override
    default int getSlopeFindDistance(World level) {
        return LegacyFluids.isLava(fluid()) && !level.dimensionType()
            .ultraWarm() ? 2 : 4;
    }

    @Override
    default int getDropOff(World level) {
        return LegacyFluids.isLava(fluid()) && !level.dimensionType()
            .ultraWarm() ? 2 : 1;
    }

    @Override
    default boolean canConvertToSource(World level) {
        return getSource() == Fluids.WATER;
    }

    default float getExplosionResistance() {
        return 100;
    }
}
