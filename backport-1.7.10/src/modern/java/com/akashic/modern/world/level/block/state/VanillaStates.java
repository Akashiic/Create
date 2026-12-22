package com.akashic.modern.world.level.block.state;

import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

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
 * Leitura de blocos que não são do port (do jogo ou de outros mods) como estados com propriedades. Sem um
 * {@link Adapter} registrado, o bloco simplesmente não tem propriedades.
 */
public final class VanillaStates {

    /** Traduz o metadata de um bloco do 1.7.10 para as propriedades que o jogo moderno daria a ele. */
    public interface Adapter {

        Collection<Property<?>> properties(BlockState state);

        Object read(BlockState state, Property<?> property);

        /** Metadata com o valor trocado. */
        int write(BlockState state, Property<?> property, Object value);

        default BlockState rotate(BlockState state, Rotation rotation) {
            return state;
        }

        default BlockState mirror(BlockState state, Mirror mirror) {
            return state;
        }
    }

    private static final Map<Block, Adapter> ADAPTERS = new IdentityHashMap<>();

    private VanillaStates() {}

    public static void register(Block block, Adapter adapter) {
        ADAPTERS.put(block, adapter);
    }

    static Collection<Property<?>> properties(BlockState state) {
        Adapter adapter = ADAPTERS.get(state.getBlock());
        return adapter == null ? List.of() : adapter.properties(state);
    }

    static boolean has(BlockState state, Property<?> property) {
        return properties(state).contains(property);
    }

    @SuppressWarnings("unchecked")
    static <T extends Comparable<T>> T read(BlockState state, Property<T> property) {
        if (!has(state, property)) throw missing(state, property);
        return (T) ADAPTERS.get(state.getBlock()).read(state, property);
    }

    static BlockState write(BlockState state, Property<?> property, Object value) {
        if (!has(state, property)) throw missing(state, property);
        return BlockState.of(state.getBlock(), ADAPTERS.get(state.getBlock()).write(state, property, value));
    }

    private static IllegalArgumentException missing(BlockState state, Property<?> property) {
        return new IllegalArgumentException("Propriedade " + property + " não existe em " + state);
    }

    static BlockState rotate(BlockState state, Rotation rotation) {
        Adapter adapter = ADAPTERS.get(state.getBlock());
        return adapter == null ? state : adapter.rotate(state, rotation);
    }

    static BlockState mirror(BlockState state, Mirror mirror) {
        Adapter adapter = ADAPTERS.get(state.getBlock());
        return adapter == null ? state : adapter.mirror(state, mirror);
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
