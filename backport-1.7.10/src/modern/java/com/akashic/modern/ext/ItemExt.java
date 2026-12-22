package com.akashic.modern.ext;

import java.awt.Color;
import java.util.Set;
import java.util.function.Consumer;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;
import com.akashic.modern.neoforge.common.ItemAbilities;
import com.akashic.modern.neoforge.common.ItemAbility;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.tags.DamageTypeTags;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.item.enchantment.ItemEnchantments;
import com.akashic.modern.world.level.ItemLike;

/** Métodos do jogo moderno acrescentados a {@link Item}. */
public interface ItemExt extends ItemLike {

    @Override
    default Item asItem() {
        return (Item) this;
    }

    default ItemStack getDefaultInstance() {
        return ItemStacks.of(this);
    }

    default Component getDescription() {
        return Component.translatable(getDescriptionId());
    }

    default String getDescriptionId() {
        return ((Item) this).getUnlocalizedName() + ".name";
    }

    default Component getName(ItemStack stack) {
        return Component.literal(((Item) this).getItemStackDisplayName(stack));
    }

    default Holder<Item> builtInRegistryHolder() {
        return BuiltInRegistries.ITEM.wrapAsHolder((Item) this);
    }

    default boolean canFitInsideContainerItems() {
        return true;
    }

    default SoundEvent getEatingSound() {
        return SoundEvents.GENERIC_EAT;
    }

    default SoundEvent getDrinkingSound() {
        return SoundEvents.GENERIC_DRINK;
    }

    default int getDefaultMaxStackSize() {
        return ((Item) this).getItemStackLimit();
    }

    default ItemStack getCraftingRemainingItem(ItemStack stack) {
        return ItemStacks.wrap(((Item) this).getContainerItem(stack));
    }

    default boolean hasCraftingRemainingItem(ItemStack stack) {
        return ((Item) this).hasContainerItem(stack);
    }

    default boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.value()
            .canEnchant(stack);
    }

    default int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        return stack.getEnchantments()
            .getLevel(enchantment);
    }

    default ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        return stack.getEnchantments();
    }

    default boolean isEnchantable(ItemStack stack) {
        return ((Item) this).isItemTool(stack);
    }

    default int getEnchantmentValue(ItemStack stack) {
        return ((Item) this).getItemEnchantability(stack);
    }

    default boolean isValidRepairItem(ItemStack stack, ItemStack material) {
        return ((Item) this).getIsRepairable(stack, material);
    }

    /** @return {@code null} se não for comida */
    default FoodProperties getFoodProperties(ItemStack stack, EntityLivingBase eater) {
        return stack.get(DataComponents.FOOD);
    }

    /** Se quem segura o item agachado ainda usa o bloco em que clicou. */
    default boolean doesSneakBypassUse(ItemStack stack, World level, BlockPos pos, EntityPlayer player) {
        return ((Item) this).doesSneakBypassUse(level, pos.getX(), pos.getY(), pos.getZ(), player);
    }

    /** As ferramentas do 1.7.10 fazem o que as do mesmo tipo fazem no jogo moderno. */
    default boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        return ItemAbilities.legacyToolCan((Item) this, stack, ability);
    }

    /** Quem devolve o que sobrou é o jogo, que no 1.7.10 só conhece jogadores comendo. */
    default ItemStack finishUsingItem(ItemStack stack, World level, EntityLivingBase entity) {
        return entity instanceof EntityPlayer player ? ItemStacks.wrap(((Item) this).onEaten(stack, level, player)) : stack;
    }

    default int getUseDuration(ItemStack stack, EntityLivingBase entity) {
        return ((Item) this).getMaxItemUseDuration(stack);
    }

    default boolean isBarVisible(ItemStack stack) {
        return ((Item) this).showDurabilityBar(stack);
    }

    /** Comprimento da barra, de 0 a 13 pixels. */
    default int getBarWidth(ItemStack stack) {
        return (int) Math.round(13 - ((Item) this).getDurabilityForDisplay(stack) * 13);
    }

    default int getBarColor(ItemStack stack) {
        float left = (float) Math.max(0, 1 - ((Item) this).getDurabilityForDisplay(stack));
        return Color.HSBtoRGB(left / 3, 1, 1) & 0xFFFFFF;
    }

    /** Se o dano destrói o item largado no chão. */
    default boolean canBeHurtBy(ItemStack stack, DamageSource source) {
        return !stack.has(DataComponents.FIRE_RESISTANT) || !source.is(DamageTypeTags.IS_FIRE);
    }

    /**
     * Mod que criou o item. Um livro com um encantamento só é de quem criou o encantamento.
     *
     * @return {@code null} se o item não está registrado
     */
    default String getCreatorModId(ItemStack stack) {
        if (this == Items.enchanted_book) {
            Set<Holder<Enchantment>> stored = stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
                .keySet();
            if (stored.size() == 1) return stored.iterator()
                .next()
                .unwrapKey()
                .map(
                    key -> key.location()
                        .getResourceDomain())
                .orElse(null);
        }
        String name = Item.itemRegistry.getNameForObject(this);
        return name == null ? null : new ResourceLocation(name).getResourceDomain();
    }

    /** Entrega ao cliente o desenho próprio do item. Pedido uma vez, na primeira vez em que ele aparece. */
    default void initializeClient(Consumer<IClientItemExtensions> consumer) {}
}
