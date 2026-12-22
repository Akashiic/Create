package com.akashic.modern.world.level.block.state;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.Mirror;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/**
 * Leitura de blocos que não são do port (do jogo ou de outros mods) como estados com propriedades. Vale o
 * {@link Adapter} registrado para o bloco; na falta dele, o {@link VanillaLayouts} da classe do bloco. Sem nenhum dos
 * dois, o bloco simplesmente não tem propriedades.
 */
public final class VanillaStates {

    /** Traduz o metadata de um bloco do 1.7.10 para as propriedades que o jogo moderno daria a ele. */
    public interface Adapter {

        Collection<Property<?>> properties(BlockState state);

        /** Metadata do estado que o jogo moderno usa como padrão. */
        default int defaultMeta() {
            return 0;
        }

        /** Se a propriedade existe em algum metadata do bloco, mesmo que não neste. */
        default boolean knows(BlockState state, Property<?> property) {
            return properties(state).contains(property);
        }

        Object read(BlockState state, Property<?> property);

        /** Metadata com o valor trocado. */
        int write(BlockState state, Property<?> property, Object value);

        /** O estado com o valor trocado, que pode ser de outro bloco. */
        default BlockState with(BlockState state, Property<?> property, Object value) {
            return BlockState.of(state.getBlock(), write(state, property, value));
        }

        /** Troca vários valores de uma vez. O que o 1.7.10 não tem como guardar fica de fora. */
        default BlockState withNamed(BlockState state, Function<Property<?>, Object> values) {
            BlockState result = state;
            for (Property<?> property : List.copyOf(properties(state))) {
                Object value = values.apply(property);
                if (value != null) result = with(result, property, value);
            }
            return result;
        }

        default BlockState rotate(BlockState state, Rotation rotation) {
            return state;
        }

        default BlockState mirror(BlockState state, Mirror mirror) {
            return state;
        }
    }

    /** Para os blocos sem propriedades. */
    private static final Adapter NONE = new Adapter() {

        @Override
        public Collection<Property<?>> properties(BlockState state) {
            return List.of();
        }

        @Override
        public Object read(BlockState state, Property<?> property) {
            throw missing(state, property);
        }

        @Override
        public int write(BlockState state, Property<?> property, Object value) {
            return state.getMeta();
        }
    };

    private static final Map<Block, Adapter> ADAPTERS = new ConcurrentHashMap<>();

    private VanillaStates() {}

    public static void register(Block block, Adapter adapter) {
        ADAPTERS.put(block, adapter);
    }

    private static Adapter adapter(Block block) {
        return ADAPTERS.computeIfAbsent(block, b -> {
            Adapter known = VanillaLayouts.of(b);
            return known != null ? known : NONE;
        });
    }

    /** O estado com que o jogo moderno criaria este bloco. */
    public static BlockState defaultState(Block block) {
        return BlockState.of(block, adapter(block).defaultMeta());
    }

    /**
     * Troca de uma vez os valores que {@code values} der para as propriedades do bloco; {@code null} deixa como está. É
     * o jeito de montar um estado lido de arquivo, porque no 1.7.10 uma propriedade pode só existir junto de outra.
     */
    public static BlockState withNamed(BlockState state, Function<Property<?>, Object> values) {
        return adapter(state.getBlock()).withNamed(state, values);
    }

    static Collection<Property<?>> properties(BlockState state) {
        return adapter(state.getBlock()).properties(state);
    }

    static boolean has(BlockState state, Property<?> property) {
        return properties(state).contains(property);
    }

    @SuppressWarnings("unchecked")
    static <T extends Comparable<T>> T read(BlockState state, Property<T> property) {
        if (!has(state, property)) throw missing(state, property);
        return (T) adapter(state.getBlock()).read(state, property);
    }

    static BlockState write(BlockState state, Property<?> property, Object value) {
        Adapter adapter = adapter(state.getBlock());
        if (!adapter.knows(state, property)) throw missing(state, property);
        return adapter.with(state, property, value);
    }

    private static IllegalArgumentException missing(BlockState state, Property<?> property) {
        return new IllegalArgumentException("Propriedade " + property + " não existe em " + state);
    }

    static BlockState rotate(BlockState state, Rotation rotation) {
        return adapter(state.getBlock()).rotate(state, rotation);
    }

    static BlockState mirror(BlockState state, Mirror mirror) {
        return adapter(state.getBlock()).mirror(state, mirror);
    }

    static VoxelShape shape(BlockState state, IBlockAccess level, BlockPos pos) {
        Block b = state.getBlock();
        if (state.isAir()) return Shapes.empty();
        b.setBlockBoundsBasedOnState(level, pos.getX(), pos.getY(), pos.getZ());
        return Shapes.create(
            b.getBlockBoundsMinX(),
            b.getBlockBoundsMinY(),
            b.getBlockBoundsMinZ(),
            b.getBlockBoundsMaxX(),
            b.getBlockBoundsMaxY(),
            b.getBlockBoundsMaxZ());
    }

    static VoxelShape collision(BlockState state, World level, BlockPos pos) {
        List<AxisAlignedBB> boxes = new ArrayList<>();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        // Margem de um bloco para apanhar formas maiores que o cubo, como cercas.
        AxisAlignedBB mask = AxisAlignedBB.getBoundingBox(x - 1, y - 1, z - 1, x + 2, y + 2, z + 2);
        state.getBlock().addCollisionBoxesToList(level, x, y, z, mask, boxes, null);
        VoxelShape shape = Shapes.empty();
        for (AxisAlignedBB box : boxes)
            shape = Shapes.or(
                shape,
                Shapes.create(box.minX - x, box.minY - y, box.minZ - z, box.maxX - x, box.maxY - y, box.maxZ - z));
        return shape;
    }
}
