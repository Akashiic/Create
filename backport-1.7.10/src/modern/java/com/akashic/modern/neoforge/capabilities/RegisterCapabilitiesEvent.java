package com.akashic.modern.neoforge.capabilities;

import java.util.Objects;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.world.level.ItemLike;
import com.akashic.modern.world.level.block.entity.BlockEntityType;

/**
 * Hora de dizer quem oferece cada capacidade. Quando há vários para o mesmo objeto, vale o primeiro que responder, na
 * ordem em que foram registrados.
 */
public class RegisterCapabilitiesEvent extends Event implements IModBusEvent {

    public <T, C> void registerBlock(BlockCapability<T, C> capability, IBlockCapabilityProvider<T, C> provider,
        Block... blocks) {
        Objects.requireNonNull(provider);
        if (blocks.length == 0) throw new IllegalArgumentException("Nenhum bloco para " + capability);
        for (Block block : blocks) capability.register(Objects.requireNonNull(block), provider);
    }

    /** Registra em todos os blocos que podem ter este tipo de entidade. */
    @SuppressWarnings("unchecked")
    public <T, C, BE extends TileEntity> void registerBlockEntity(BlockCapability<T, C> capability,
        BlockEntityType<BE> type, ICapabilityProvider<? super BE, C, T> provider) {
        Objects.requireNonNull(provider);
        IBlockCapabilityProvider<T, C> adapted = (level, pos, state, be, context) -> be != null && be.getType() == type
            ? provider.getCapability((BE) be, context)
            : null;
        for (Block block : type.getValidBlocks()) capability.register(Objects.requireNonNull(block), adapted);
    }

    public <T, C, E extends Entity> void registerEntity(EntityCapability<T, C> capability, Class<E> type,
        ICapabilityProvider<? super E, C, T> provider) {
        Objects.requireNonNull(provider);
        capability.register(type, (entity, context) -> provider.getCapability(type.cast(entity), context));
    }

    public <T, C> void registerItem(ItemCapability<T, C> capability, ICapabilityProvider<ItemStack, C, T> provider,
        ItemLike... items) {
        Objects.requireNonNull(provider);
        if (items.length == 0) throw new IllegalArgumentException("Nenhum item para " + capability);
        for (ItemLike item : items) registerItem(capability, provider, item.asItem());
    }

    public <T, C> void registerItem(ItemCapability<T, C> capability, ICapabilityProvider<ItemStack, C, T> provider,
        Item item) {
        capability.register(Objects.requireNonNull(item), provider);
    }

    public boolean isBlockRegistered(BlockCapability<?, ?> capability, Block block) {
        return capability.isRegistered(block);
    }

    public boolean isEntityRegistered(EntityCapability<?, ?> capability, Class<? extends Entity> type) {
        return capability.isRegistered(type);
    }

    public boolean isItemRegistered(ItemCapability<?, ?> capability, Item item) {
        return capability.isRegistered(item);
    }
}
