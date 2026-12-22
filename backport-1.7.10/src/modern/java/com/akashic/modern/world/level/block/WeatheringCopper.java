package com.akashic.modern.world.level.block;

import java.util.Map;
import java.util.IdentityHashMap;
import java.util.Optional;

import net.minecraft.block.Block;

import com.akashic.modern.util.StringRepresentable;
import com.akashic.modern.world.level.block.state.BlockState;

/** Cobre que oxida. */
public interface WeatheringCopper extends ChangeOverTimeBlock<WeatheringCopper.WeatherState> {

    /** Próxima fase de cada bloco. No jogo moderno isto vem de um mapa de dados. */
    Map<Block, Block> NEXT = new IdentityHashMap<>();
    /** Versão encerada de cada bloco. No jogo moderno também é um mapa de dados. */
    Map<Block, Block> WAXED = new IdentityHashMap<>();

    static Optional<Block> getPrevious(Block block) {
        for (Map.Entry<Block, Block> e : NEXT.entrySet()) if (e.getValue() == block) return Optional.of(e.getKey());
        return Optional.empty();
    }

    static Optional<BlockState> getPrevious(BlockState state) {
        return getPrevious(state.getBlock()).map(b -> withPropertiesOf(b, state));
    }

    static Block getFirst(Block block) {
        Block first = block;
        for (Optional<Block> b = getPrevious(first); b.isPresent(); b = getPrevious(first)) first = b.get();
        return first;
    }

    static BlockState getFirst(BlockState state) {
        return withPropertiesOf(getFirst(state.getBlock()), state);
    }

    static Optional<Block> getNext(Block block) {
        return Optional.ofNullable(NEXT.get(block));
    }

    private static BlockState withPropertiesOf(Block block, BlockState state) {
        return ((ModernBlock) block).withPropertiesOf(state);
    }

    @Override
    default Optional<BlockState> getNext(BlockState state) {
        return getNext(state.getBlock()).map(b -> withPropertiesOf(b, state));
    }

    @Override
    default float getChanceModifier() {
        return getAge() == WeatherState.UNAFFECTED ? 0.75F : 1;
    }

    enum WeatherState implements StringRepresentable {

        UNAFFECTED("unaffected"),
        EXPOSED("exposed"),
        WEATHERED("weathered"),
        OXIDIZED("oxidized");

        public static final EnumCodec<WeatherState> CODEC = StringRepresentable.fromEnum(WeatherState::values);

        private final String name;

        WeatherState(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
