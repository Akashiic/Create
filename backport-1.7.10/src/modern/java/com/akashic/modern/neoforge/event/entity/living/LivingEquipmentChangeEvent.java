package com.akashic.modern.neoforge.event.entity.living;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.entity.EquipmentSlot;

/** O item de um dos espaços de equipamento mudou desde o último tique. Só no servidor. */
public class LivingEquipmentChangeEvent extends LivingEvent {

    private final EquipmentSlot slot;
    private final ItemStack from;
    private final ItemStack to;

    public LivingEquipmentChangeEvent(EntityLivingBase entity, EquipmentSlot slot, ItemStack from, ItemStack to) {
        super(entity);
        this.slot = slot;
        this.from = from;
        this.to = to;
    }

    public EquipmentSlot getSlot() {
        return slot;
    }

    /** Cópia do item que estava no espaço. */
    public ItemStack getFrom() {
        return from;
    }

    public ItemStack getTo() {
        return to;
    }
}
