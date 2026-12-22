package com.akashic.modern.neoforge.capabilities;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;

/** Capacidade de blocos. */
public final class BlockCapability<T, C> extends BaseCapability<T, C> {

    private static final Known<BlockCapability<?, ?>> KNOWN = new Known<>(BlockCapability::new);

    private final Map<Block, List<IBlockCapabilityProvider<T, C>>> providers = new IdentityHashMap<>();
    private final List<IBlockCapabilityProvider<T, C>> fallbacks = new ArrayList<>();

    @SuppressWarnings("unchecked")
    private BlockCapability(ResourceLocation name, Class<?> typeClass, Class<?> contextClass) {
        super(name, (Class<T>) typeClass, (Class<C>) contextClass);
    }

    @SuppressWarnings("unchecked")
    public static <T, C> BlockCapability<T, C> create(ResourceLocation name, Class<T> typeClass,
        Class<C> contextClass) {
        return (BlockCapability<T, C>) KNOWN.get(name, typeClass, contextClass);
    }

    public static <T> BlockCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass) {
        return create(name, typeClass, Void.class);
    }

    /** O contexto é o lado do bloco de onde se pergunta, ou {@code null} para o bloco inteiro. */
    public static <T> BlockCapability<T, Direction> createSided(ResourceLocation name, Class<T> typeClass) {
        return create(name, typeClass, Direction.class);
    }

    public static List<BlockCapability<?, ?>> getAll() {
        return KNOWN.all();
    }

    void register(Block block, IBlockCapabilityProvider<T, C> provider) {
        providers.computeIfAbsent(block, b -> new ArrayList<>())
            .add(provider);
    }

    /** Perguntado para qualquer bloco depois de todos os outros. É por aqui que entram os blocos do 1.7.10. */
    void registerFallback(IBlockCapabilityProvider<T, C> provider) {
        fallbacks.add(provider);
    }

    boolean isRegistered(Block block) {
        return providers.containsKey(block);
    }

    /** @param state e {@code be} podem ser {@code null} quando quem chama não os tem */
    public T getCapability(World level, BlockPos pos, BlockState state, TileEntity be, C context) {
        pos = pos.immutable();
        if (state == null) state = be == null ? level.getBlockState(pos) : be.getBlockState();
        if (be == null) be = level.getBlockEntity(pos);
        for (IBlockCapabilityProvider<T, C> provider : providers.getOrDefault(state.getBlock(), List.of())) {
            T found = provider.getCapability(level, pos, state, be, context);
            if (found != null) return found;
        }
        for (IBlockCapabilityProvider<T, C> provider : fallbacks) {
            T found = provider.getCapability(level, pos, state, be, context);
            if (found != null) return found;
        }
        return null;
    }
}
