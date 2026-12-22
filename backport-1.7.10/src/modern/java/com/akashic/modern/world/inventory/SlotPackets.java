package com.akashic.modern.world.inventory;

import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S2FPacketSetSlot;

import com.akashic.modern.world.item.ItemStacks;

/** Pacotes de espaços de menu montados à mão. */
public final class SlotPackets {

    private SlotPackets() {}

    public static S2FPacketSetSlot setSlot(int menu, int slot, ItemStack stack) {
        return new S2FPacketSetSlot(menu, slot, ItemStacks.unwrap(stack));
    }
}
