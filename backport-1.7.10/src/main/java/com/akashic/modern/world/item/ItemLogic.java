package com.akashic.modern.world.item;

import java.util.List;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.RegistryAccess;
import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.component.ItemComponents;
import com.akashic.modern.ext.ItemExt;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.component.ItemAttributeModifiers;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Métodos que um item do jogo moderno pode sobrescrever. Fica numa interface porque {@link ModernItem},
 * {@link BlockItem}, {@link ArmorItem} e {@link SwordItem} precisam herdar de classes diferentes do 1.7.10.
 */
public interface ItemLogic extends ItemExt, ItemComponents.Defaults {

    ItemProperties properties();

    private Item item() {
        return (Item) this;
    }

    @Override
    default DataComponentMap defaultComponents() {
        return properties().defaults();
    }

    /** Quantos cabem numa pilha como esta. */
    default int getMaxStackSize(ItemStack stack) {
        Integer written = ItemComponents.written(stack, DataComponents.MAX_STACK_SIZE);
        return written == null ? getDefaultMaxStackSize() : written;
    }

    default InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return InteractionResult.PASS;
    }

    default InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    default InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        FoodProperties food = getFoodProperties(stack, player);
        if (food == null) return InteractionResultHolder.pass(stack);
        // Diferente do 1.7.10, quem está no criativo também come.
        if (!player.capabilities.disableDamage && !player.canEat(food.canAlwaysEat()))
            return InteractionResultHolder.fail(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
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

    default boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return false;
    }

    /** @return {@code true} cancela o balanço do braço */
    default boolean onEntitySwing(ItemStack stack, EntityLivingBase entity, InteractionHand hand) {
        return onEntitySwing(stack, entity);
    }

    /** Forma antiga, sem a mão. */
    default boolean onEntitySwing(ItemStack stack, EntityLivingBase entity) {
        return false;
    }

    /** Se o braço desce e sobe de novo quando a pilha na mão muda. */
    default boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !ItemStacks.matches(oldStack, newStack);
    }

    /** Se o item pode ser posto neste lugar do corpo pela tela do inventário. */
    default boolean canEquip(ItemStack stack, EquipmentSlot slot, Entity wearer) {
        return this instanceof Equipable e && e.getEquipmentSlot() == slot;
    }

    default void inventoryTick(ItemStack stack, World level, Entity entity, int slot, boolean selected) {}

    default void onCraftedBy(ItemStack stack, World level, EntityPlayer player) {}

    default boolean onEntityItemUpdate(ItemStack stack, EntityItem entity) {
        return false;
    }

    // Uso prolongado

    default int getUseDuration(ItemStack stack, EntityLivingBase entity) {
        FoodProperties food = getFoodProperties(stack, entity);
        return food == null ? 0 : food.eatDurationTicks();
    }

    default UseAnim getUseAnimation(ItemStack stack) {
        return getFoodProperties(stack, null) == null ? UseAnim.NONE : UseAnim.EAT;
    }

    default void onUseTick(World level, EntityLivingBase entity, ItemStack stack, int remaining) {}

    default void releaseUsing(ItemStack stack, World level, EntityLivingBase entity, int timeLeft) {}

    default ItemStack finishUsingItem(ItemStack stack, World level, EntityLivingBase entity) {
        FoodProperties food = getFoodProperties(stack, entity);
        return food == null ? stack : entity.eat(level, stack, food);
    }

    // Encantamento, conserto e atributos

    @Override
    default boolean isEnchantable(ItemStack stack) {
        return stack.getMaxStackSize() == 1 && item().isDamageable();
    }

    default int getEnchantmentValue() {
        return 0;
    }

    @Override
    default int getEnchantmentValue(ItemStack stack) {
        return getEnchantmentValue();
    }

    @Override
    default boolean isValidRepairItem(ItemStack stack, ItemStack material) {
        return false;
    }

    /** Atributos de fábrica, para o item cujas propriedades não os dizem. */
    default ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return ItemAttributeModifiers.EMPTY;
    }

    // Aparência

    default String getDescriptionId() {
        return item().getUnlocalizedName();
    }

    /** O nome pelo próprio item, mesmo nos que colocam blocos. */
    default String getOrCreateDescriptionId() {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item());
        return "item." + id.getResourceDomain()
            + "."
            + id.getResourcePath()
                .replace('/', '.');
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

    record TooltipContext(World level) implements ItemTooltipContext {

        public static TooltipContext of(World level) {
            return new TooltipContext(level);
        }

        public HolderLookup.Provider registries() {
            return RegistryAccess.GLOBAL;
        }
    }
}
