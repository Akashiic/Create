package com.akashic.modern.world.item;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Métodos que um item do jogo moderno pode sobrescrever. Fica numa interface porque {@link ModernItem} e
 * {@link BlockItem} precisam herdar de classes diferentes do 1.7.10.
 */
public interface ItemLogic extends com.akashic.modern.ext.ItemExt {

    ItemProperties properties();

    private Item item() {
        return (Item) this;
    }

    default InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return InteractionResult.PASS;
    }

    default InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    default InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    default InteractionResult interactLivingEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target,
        InteractionHand hand) {
        return InteractionResult.PASS;
    }

    default boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity target) {
        return false;
    }

    default boolean hurtEnemy(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        return false;
    }

    default boolean mineBlock(ItemStack stack, World level, BlockState state, BlockPos pos, EntityLivingBase miner) {
        return false;
    }

    default boolean canAttackBlock(BlockState state, World level, BlockPos pos, EntityPlayer player) {
        return true;
    }

    default float getDestroySpeed(ItemStack stack, BlockState state) {
        return 1;
    }

    default void inventoryTick(ItemStack stack, World level, Entity entity, int slot, boolean selected) {}

    default void onCraftedBy(ItemStack stack, World level, EntityPlayer player) {}

    default boolean onEntityItemUpdate(ItemStack stack, EntityItem entity) {
        return false;
    }

    // Uso prolongado

    default int getUseDuration(ItemStack stack, EntityLivingBase entity) {
        return 0;
    }

    default UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    default void onUseTick(World level, EntityLivingBase entity, ItemStack stack, int remaining) {}

    default void releaseUsing(ItemStack stack, World level, EntityLivingBase entity, int timeLeft) {}

    default ItemStack finishUsingItem(ItemStack stack, World level, EntityLivingBase entity) {
        return stack;
    }

    // Aparência

    default String getDescriptionId() {
        return item().getUnlocalizedName();
    }

    default String getDescriptionId(ItemStack stack) {
        return getDescriptionId();
    }

    default Component getName(ItemStack stack) {
        return Component.translatable(getDescriptionId(stack));
    }

    default void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {}

    default boolean isFoil(ItemStack stack) {
        return stack.isItemEnchanted();
    }

    default Rarity getItemRarity(ItemStack stack) {
        Rarity base = properties().rarity;
        if (!stack.isItemEnchanted()) return base;
        return switch (base) {
            case COMMON, UNCOMMON -> Rarity.RARE;
            case RARE, EPIC -> Rarity.EPIC;
        };
    }

    default boolean isBarVisible(ItemStack stack) {
        return stack.isItemDamaged();
    }

    /** Comprimento da barra, de 0 a 13 pixels. */
    default int getBarWidth(ItemStack stack) {
        return Math.round(13 - stack.getItemDamage() * 13F / stack.getMaxDamage());
    }

    default int getBarColor(ItemStack stack) {
        float left = Math.max(0, (stack.getMaxDamage() - (float) stack.getItemDamage()) / stack.getMaxDamage());
        return java.awt.Color.HSBtoRGB(left / 3, 1, 1) & 0xFFFFFF;
    }

    // Mundo em que a dica está sendo montada

    record TooltipContext(World level) {}
}
