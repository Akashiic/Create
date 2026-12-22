package com.akashic.modern.world.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.ClipContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

import com.google.common.collect.Multimap;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Item com a interface do jogo moderno sobre o {@link Item} do 1.7.10. Sobrescreva os métodos de {@link ItemLogic}. */
public class ModernItem extends Item implements ItemLogic {

    private final ItemProperties properties;

    public ModernItem(ItemProperties properties) {
        this.properties = properties;
        properties.apply(this);
    }

    @Override
    public final ItemProperties properties() {
        return properties;
    }

    @Override
    public final String getUnlocalizedName() {
        // O 1.7.10 poria "item." na frente do que o registro gravou, que já é a chave moderna completa.
        String raw = super.getUnlocalizedName();
        return raw.startsWith("item.item.") ? raw.substring(5) : raw;
    }

    /** O que está na mira do jogador, até onde o braço alcança. */
    public static BlockHitResult getPlayerPOVHitResult(World level, EntityPlayer player, ClipContext.Fluid fluids) {
        Vec3 from = player.getEyePosition();
        Vec3 to = from.add(
            player.getLookAngle()
                .scale(player.blockInteractionRange()));
        return level.clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, fluids, player));
    }

    // Encaminhamento do 1.7.10. Precisa ser igual em ArmorItem, BlockItem, ModernItem e SwordItem; há um teste disso.

    @Override
    public final int getItemStackLimit(ItemStack stack) {
        return getMaxStackSize(stack);
    }

    @Override
    public final boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World level, int x, int y, int z,
        int side, float hitX, float hitY, float hitZ) {
        UseOnContext context = context(stack, player, level, x, y, z, side, hitX, hitY, hitZ);
        if (onItemUseFirst(stack, context) == InteractionResult.PASS) return false;
        // O cliente do 1.7.10 não avisa o servidor quando o uso termina aqui.
        if (level.isRemote) ClientItemUse.send(context);
        return true;
    }

    @Override
    public final boolean onItemUse(ItemStack stack, EntityPlayer player, World level, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        return useOn(context(stack, player, level, x, y, z, side, hitX, hitY, hitZ)).consumesAction();
    }

    @Override
    public final ItemStack onItemRightClick(ItemStack stack, World level, EntityPlayer player) {
        InteractionResultHolder<ItemStack> used = use(level, player, Hands.using(player, stack));
        // No jogo moderno o braço balança em todo uso que dá certo, e quem começa é o cliente.
        if (level.isRemote && used.getResult()
            .shouldSwing()) player.swingItem();
        return handBack(stack, used.getObject());
    }

    @Override
    public final boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
        return interactLivingEntity(stack, player, target, Hands.using(player, stack)).consumesAction();
    }

    @Override
    public final boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        return hurtEnemy(stack, target, attacker);
    }

    @Override
    public final boolean onBlockDestroyed(ItemStack stack, World level, Block block, int x, int y, int z,
        EntityLivingBase miner) {
        BlockPos pos = new BlockPos(x, y, z);
        return mineBlock(stack, level, level.getBlockState(pos), pos, miner);
    }

    @Override
    public final boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
        BlockPos pos = new BlockPos(x, y, z);
        return !canAttackBlock(player.worldObj.getBlockState(pos), player.worldObj, pos, player);
    }

    @Override
    public final float getDigSpeed(ItemStack stack, Block block, int meta) {
        return getDestroySpeed(stack, BlockState.of(block, meta));
    }

    @Override
    public final void onUpdate(ItemStack stack, World level, Entity entity, int slot, boolean selected) {
        inventoryTick(stack, level, entity, slot, selected);
    }

    @Override
    public final void onCreated(ItemStack stack, World level, EntityPlayer player) {
        onCraftedBy(stack, level, player);
    }

    @Override
    public final boolean onEntityItemUpdate(EntityItem entity) {
        return onEntityItemUpdate(entity.getEntityItem(), entity);
    }

    @Override
    public final int getMaxItemUseDuration(ItemStack stack) {
        return getUseDuration(stack, null);
    }

    @Override
    public final EnumAction getItemUseAction(ItemStack stack) {
        return getUseAnimation(stack).toLegacy();
    }

    @Override
    public final void onUsingTick(ItemStack stack, EntityPlayer player, int remaining) {
        onUseTick(player.worldObj, player, stack, remaining);
    }

    @Override
    public final void onPlayerStoppedUsing(ItemStack stack, World level, EntityPlayer player, int timeLeft) {
        releaseUsing(stack, level, player, timeLeft);
    }

    @Override
    public final ItemStack onEaten(ItemStack stack, World level, EntityPlayer player) {
        return handBack(stack, finishUsingItem(stack, level, player));
    }

    @Override
    public final String getUnlocalizedName(ItemStack stack) {
        return getDescriptionId(stack);
    }

    @Override
    public final String getItemStackDisplayName(ItemStack stack) {
        return getName(stack).getString();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        List<Component> lines = new ArrayList<>();
        TooltipFlag flag = advanced ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL;
        appendHoverText(stack, new TooltipContext(player == null ? null : player.worldObj), lines, flag);
        for (Component line : lines) tooltip.add(line.getLegacy());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final boolean hasEffect(ItemStack stack, int pass) {
        return isFoil(stack);
    }

    @Override
    public final EnumRarity getRarity(ItemStack stack) {
        return getItemRarity(stack).toLegacy();
    }

    @Override
    public final boolean showDurabilityBar(ItemStack stack) {
        return isBarVisible(stack);
    }

    @Override
    public final double getDurabilityForDisplay(ItemStack stack) {
        return 1 - getBarWidth(stack) / 13D;
    }

    @Override
    public final boolean isItemTool(ItemStack stack) {
        return isEnchantable(stack);
    }

    @Override
    public final int getItemEnchantability() {
        return getEnchantmentValue();
    }

    @Override
    public final int getItemEnchantability(ItemStack stack) {
        return getEnchantmentValue(stack);
    }

    @Override
    public final boolean getIsRepairable(ItemStack stack, ItemStack material) {
        return isValidRepairItem(stack, material);
    }

    @Override
    public final Multimap getAttributeModifiers(ItemStack stack) {
        return stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, getDefaultAttributeModifiers(stack))
            .toLegacy();
    }

    @Override
    public final boolean canHarvestBlock(Block block, ItemStack stack) {
        return isCorrectToolForDrops(stack, BlockState.of(block, 0));
    }

    @Override
    public final boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
        InteractionHand hand = entity instanceof EntityPlayer p ? Hands.using(p, stack) : InteractionHand.MAIN_HAND;
        return onEntitySwing(stack, entity, hand);
    }

    @Override
    public final boolean isValidArmor(ItemStack stack, int armorType, Entity wearer) {
        return canEquip(stack, Equipable.byLegacyType(armorType), wearer);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final void getSubItems(Item item, CreativeTabs tab, List list) {
        CreativeModeTabs.addSubItems(item, tab, list);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final void registerIcons(IIconRegister register) {
        // O item é desenhado pelo modelo. O ícone fica para as migalhas e para os mods que desenham por conta própria.
        String texture = ModelManager.INSTANCE.getItemTexture(this);
        itemIcon = texture == null ? null : register.registerIcon(texture);
    }

    /** O 1.7.10 espera a pilha usada com quantidade zero, e não uma pilha vazia. */
    private static ItemStack handBack(ItemStack used, ItemStack result) {
        if (!result.isEmpty()) return result;
        used.stackSize = 0;
        return used;
    }

    private static UseOnContext context(ItemStack stack, EntityPlayer player, World level, int x, int y, int z,
        int side, float hitX, float hitY, float hitZ) {
        Vec3 at = new Vec3(x + hitX, y + hitY, z + hitZ);
        BlockHitResult hit = new BlockHitResult(at, Direction.from3DDataValue(side), new BlockPos(x, y, z), false);
        return new UseOnContext(level, player, Hands.using(player, stack), stack, hit);
    }
}
