package com.akashic.modern.world.level.material;

import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Fluido que ocupa espaço no mundo. O jogo moderno separa a fonte do fluido correndo em dois objetos; o 1.7.10 só tem a
 * fonte, e o outro é criado pelo port ({@link Fluid#getFlowing()}).
 * <p>
 * Todo {@link Fluid} é um destes, inclusive a água, a lava e os de outros mods.
 */
public interface FlowingFluid {

    Fluid getSource();

    Fluid getFlowing();

    default FluidState getSource(boolean falling) {
        return new FluidState(getSource(), 8, falling);
    }

    default FluidState getFlowing(int amount, boolean falling) {
        return new FluidState(getFlowing(), amount, falling);
    }

    /** Ticks entre um passo e o outro. */
    int getTickDelay(World level);

    /** Até que distância procura uma queda antes de escolher para onde correr. */
    int getSlopeFindDistance(World level);

    /** Quanto o nível cai a cada bloco. */
    int getDropOff(World level);

    /** Diz se duas fontes vizinhas criam outra, como a água. */
    boolean canConvertToSource(World level);

    /** O que este fluido deixaria em {@code pos}, olhando só os vizinhos. */
    default FluidState getNewLiquid(World level, BlockPos pos, BlockState state) {
        return FluidFlow.newLiquid(level, pos, state, getSource());
    }

    /** Nome que o Create dá a {@link #getNewLiquid}, que no jogo original não é público. */
    default FluidState create$getNewLiquid(World level, BlockPos pos, BlockState state) {
        return getNewLiquid(level, pos, state);
    }
}
