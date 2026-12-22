package com.akashic.modern.world.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.Holder;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResultHolder;
import com.akashic.modern.world.entity.EquipmentSlot;

/** Item que se veste. */
public interface Equipable {

    EquipmentSlot getEquipmentSlot();

    default Holder<SoundEvent> getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_GENERIC;
    }

    /** Troca o item da mão pelo que está vestido. */
    default InteractionResultHolder<ItemStack> swapWithEquipmentSlot(Item item, World level, EntityPlayer player,
        InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        EquipmentSlot slot = getEquipmentSlot();
        ItemStack worn = player.getItemBySlot(slot);
        if (ItemStacks.matches(held, worn)) return InteractionResultHolder.fail(held);

        // Nada pode sumir: quem veste mais de um item de uma pilha fica com o resto na mão, e o que estava vestido vai para
        // o inventário.
        ItemStack equipped = held.copyWithCount(1);
        ItemStack left = held.copyWithCount(held.getCount() - 1);
        if (player.isCreative()) left = held.copy();
        if (!worn.isEmpty()) {
            if (left.isEmpty() || player.isCreative()) left = worn.copy();
            else if (!player.getInventory()
                .addItemStackToInventory(worn.copy())) return InteractionResultHolder.fail(held);
        }
        player.setItemSlot(slot, equipped);
        level.playSound(
            player,
            player,
            getEquipSound().value(),
            SoundSource.PLAYERS,
            1,
            1);
        return InteractionResultHolder.sidedSuccess(left, level.isRemote);
    }

    /** @return {@code null} se o item não se veste */
    static Equipable get(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof Equipable e) return e;
        if (item instanceof ItemArmor armor) {
            EquipmentSlot slot = byLegacyType(armor.armorType);
            return () -> slot;
        }
        if (item != null && (item == Items.skull || item == Item.getItemFromBlock(Blocks.pumpkin)))
            return () -> EquipmentSlot.HEAD;
        return null;
    }

    /** @param type número de {@link ItemArmor#armorType}: 0 é o capacete e 3, as botas */
    static EquipmentSlot byLegacyType(int type) {
        return switch (type) {
            case 0 -> EquipmentSlot.HEAD;
            case 1 -> EquipmentSlot.CHEST;
            case 2 -> EquipmentSlot.LEGS;
            case 3 -> EquipmentSlot.FEET;
            default -> null;
        };
    }
}
