package com.akashic.modern.neoforge.client.extensions.common;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.akashic.modern.client.renderer.BlockEntityWithoutLevelRenderer;

/** O que o cliente sabe de um item: por enquanto, quem o desenha por código. */
public interface IClientItemExtensions {

    IClientItemExtensions DEFAULT = new IClientItemExtensions() {};
    Map<Item, IClientItemExtensions> REGISTERED = new IdentityHashMap<>();

    static void register(IClientItemExtensions extensions, Item... items) {
        for (Item item : items) REGISTERED.put(item, extensions);
    }

    static IClientItemExtensions of(ItemStack stack) {
        return of(stack.getItem());
    }

    static IClientItemExtensions of(Item item) {
        IClientItemExtensions known = REGISTERED.get(item);
        if (known != null) return known;
        REGISTERED.put(item, DEFAULT);
        item.initializeClient(extensions -> REGISTERED.put(item, extensions));
        return REGISTERED.get(item);
    }

    default BlockEntityWithoutLevelRenderer getCustomRenderer() {
        throw new IllegalStateException("O item não tem desenho por código");
    }

    /** Cobre a tela de quem veste o item na cabeça, em primeira pessoa. O tamanho é o da interface. */
    default void renderHelmetOverlay(ItemStack stack, EntityPlayer player, int width, int height, float partialTick) {}
}
