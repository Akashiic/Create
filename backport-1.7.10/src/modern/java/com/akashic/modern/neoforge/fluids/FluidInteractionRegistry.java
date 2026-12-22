package com.akashic.modern.neoforge.fluids;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.LevelEvent;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;

/** O que acontece quando um fluido encosta em outra coisa, como a lava que vira pedra ao tocar na água. */
public final class FluidInteractionRegistry {

    /** Lados que reagem. O de baixo fica de fora: o fluido cai por cima sem reagir. */
    private static final Direction[] SIDES = { Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST,
        Direction.EAST };

    private static final Map<FluidType, List<InteractionInformation>> INTERACTIONS = new ConcurrentHashMap<>();

    static {
        FluidType lava = Fluids.LAVA.getFluidType();
        addInteraction(
            lava,
            new InteractionInformation(
                Fluids.WATER.getFluidType(),
                state -> (state.isSource() ? Blocks.OBSIDIAN : Blocks.COBBLESTONE).defaultBlockState()));
        addInteraction(
            lava,
            new InteractionInformation(
                (level, pos, neighbor, state) -> level.getBlockState(pos.below())
                    .is(Blocks.SOUL_SOIL) && level.getBlockState(neighbor)
                        .is(Blocks.BLUE_ICE),
                state -> Blocks.BASALT.defaultBlockState()));
    }

    private FluidInteractionRegistry() {}

    public static synchronized void addInteraction(FluidType source, InteractionInformation interaction) {
        // Lista nova a cada vez, para quem estiver percorrendo a antiga no outro lado (cliente e servidor juntos).
        List<InteractionInformation> all = new ArrayList<>(INTERACTIONS.getOrDefault(source, List.of()));
        all.add(interaction);
        INTERACTIONS.put(source, List.copyOf(all));
    }

    public static Map<FluidType, List<InteractionInformation>> getInteractions() {
        return INTERACTIONS;
    }

    /** Faz a reação do fluido em {@code pos}, se houver. O nome é o do NeoForge, apesar de não ser só uma pergunta. */
    public static boolean canInteract(World level, BlockPos pos) {
        FluidState state = level.getFluidState(pos);
        List<InteractionInformation> all = INTERACTIONS.get(state.getFluidType());
        if (all == null) return false;
        for (Direction side : SIDES) {
            BlockPos neighbor = pos.relative(side);
            for (InteractionInformation information : all)
                if (information.predicate.test(level, pos, neighbor, state)) {
                    information.interaction.interact(level, pos, neighbor, state);
                    return true;
                }
        }
        return false;
    }

    public record InteractionInformation(HasFluidInteraction predicate, FluidInteraction interaction) {

        public InteractionInformation(FluidType type, BlockState result) {
            this(type, state -> result);
        }

        public InteractionInformation(HasFluidInteraction predicate, BlockState result) {
            this(predicate, state -> result);
        }

        public InteractionInformation(FluidType type, Function<FluidState, BlockState> result) {
            this(
                (level, pos, neighbor, state) -> level.getFluidState(neighbor)
                    .getFluidType() == type,
                result);
        }

        public InteractionInformation(HasFluidInteraction predicate, Function<FluidState, BlockState> result) {
            this(predicate, (level, pos, neighbor, state) -> {
                level.setBlockAndUpdate(pos, result.apply(state));
                level.levelEvent(LevelEvent.LAVA_FIZZ, pos, 0);
            });
        }
    }

    @FunctionalInterface
    public interface HasFluidInteraction {

        boolean test(World level, BlockPos pos, BlockPos neighbor, FluidState state);
    }

    @FunctionalInterface
    public interface FluidInteraction {

        void interact(World level, BlockPos pos, BlockPos neighbor, FluidState state);
    }
}
