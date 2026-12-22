package com.akashic.modern.neoforge.capabilities;

import java.util.function.BooleanSupplier;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;

/**
 * Guarda a capacidade de um bloco para quem a usa todo tick, até ela mudar.
 * <p>
 * No jogo moderno todo bloco avisa quando muda. Os blocos dos outros mods do 1.7.10 não avisam, então além dos avisos
 * a guardada também confere, a cada uso, se o bloco e a entidade dele ainda são os mesmos.
 */
public final class BlockCapabilityCache<T, C> {

    private final BlockCapability<T, C> capability;
    private final WorldServer level;
    private final BlockPos pos;
    private final C context;
    private final BooleanSupplier isValid;
    private final Runnable invalidationListener;
    /** Fica num campo porque a lista de ouvintes só guarda referências fracas. */
    private final ICapabilityInvalidationListener listener = this::onInvalidate;

    private boolean cached;
    private boolean canQuery = true;
    private T value;
    private Block block;
    private TileEntity be;

    private BlockCapabilityCache(BlockCapability<T, C> capability, WorldServer level, BlockPos pos, C context,
        BooleanSupplier isValid, Runnable invalidationListener) {
        this.capability = capability;
        this.level = level;
        this.pos = pos.immutable();
        this.context = context;
        this.isValid = isValid;
        this.invalidationListener = invalidationListener;
    }

    public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, WorldServer level,
        BlockPos pos, C context) {
        return create(capability, level, pos, context, () -> true, () -> {});
    }

    /**
     * @param isValid              enquanto disser {@code false}, os avisos deixam de chegar
     * @param invalidationListener chamado quando o valor guardado deixa de valer
     */
    public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, WorldServer level,
        BlockPos pos, C context, BooleanSupplier isValid, Runnable invalidationListener) {
        BlockCapabilityCache<T, C> cache = new BlockCapabilityCache<>(
            capability,
            level,
            pos,
            context,
            isValid,
            invalidationListener);
        CapabilityListeners.of(level)
            .add(cache.pos, cache.listener);
        return cache;
    }

    private boolean onInvalidate() {
        if (!cached) return isValid.getAsBoolean();
        // Quem é avisado pode olhar o mundo, mas ainda no meio da mudança; perguntar de novo aqui daria o valor velho.
        canQuery = false;
        forget();
        boolean keep = isValid.getAsBoolean();
        if (keep) invalidationListener.run();
        canQuery = true;
        return keep;
    }

    private void forget() {
        cached = false;
        value = null;
        block = null;
        be = null;
    }

    public WorldServer level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public C context() {
        return context;
    }

    /** @return {@code null} se o bloco não oferece a capacidade ou não está carregado */
    public T getCapability() {
        if (!canQuery) throw new IllegalStateException(
            "A capacidade não pode ser consultada durante o aviso de que ela mudou. Adie para o próximo tick.");
        if (cached && changed()) {
            forget();
            if (isValid.getAsBoolean()) invalidationListener.run();
        }
        if (!cached) {
            if (level.isLoaded(pos)) {
                block = ((World) level).getBlock(pos.getX(), pos.getY(), pos.getZ());
                be = level.getBlockEntity(pos);
                value = level.getCapability(capability, pos, context);
            }
            cached = true;
        }
        return value;
    }

    private boolean changed() {
        if (!level.isLoaded(pos)) return block != null;
        return ((World) level).getBlock(pos.getX(), pos.getY(), pos.getZ()) != block
            || level.getBlockEntity(pos) != be
            || be != null && be.isInvalid();
    }
}
