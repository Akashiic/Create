package com.akashic.modern.world.item;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.block.BlockDispenser;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.ISpecialArmor;

import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.entity.EquipmentSlotGroup;
import com.akashic.modern.world.entity.ai.attributes.AttributeModifier;
import com.akashic.modern.world.entity.ai.attributes.Attributes;
import com.akashic.modern.world.item.component.ItemAttributeModifiers;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

import com.google.common.collect.Multimap;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Peça de armadura. A proteção segue a conta do 1.7.10, que não tem resistência ({@code toughness}): os pontos de armadura
 * dos materiais são os do jogo moderno.
 */
public class ArmorItem extends ItemArmor implements ItemLogic, ArmorSlots, Equipable, ISpecialArmor {

    /** Faz o ejetor vestir o item em quem estiver na frente dele. */
    public static final IBehaviorDispenseItem DISPENSE_ITEM_BEHAVIOR = new BehaviorDefaultDispenseItem() {

        @Override
        protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
            return dispenseArmor(source, stack) ? stack : super.dispenseStack(source, stack);
        }
    };

    // O nome completo é necessário: dentro desta classe, "ArmorMaterial" é o de ItemArmor.
    private final ItemProperties properties;
    private final Holder<com.akashic.modern.world.item.ArmorMaterial> material;
    private final Type type;
    private final ItemAttributeModifiers attributes;

    public ArmorItem(Holder<com.akashic.modern.world.item.ArmorMaterial> material, Type type, ItemProperties properties) {
        // O desenho no corpo sai de getArmorTexture; o segundo número só escolheria uma das texturas do jogo.
        super(ArmorMaterials.toLegacy(material), 0, type.getLegacyType());
        this.properties = properties;
        this.material = material;
        this.type = type;
        setCreativeTab(null);
        properties.apply(this);

        float resistance = material.value()
            .knockbackResistance();
        attributes = resistance <= 0 ? ItemAttributeModifiers.EMPTY
            : ItemAttributeModifiers.builder()
                .add(
                    Attributes.KNOCKBACK_RESISTANCE,
                    new AttributeModifier(
                        new ResourceLocation("armor." + type.getName()),
                        resistance,
                        AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.bySlot(type.getSlot()))
                .build();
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

    public static boolean dispenseArmor(IBlockSource source, ItemStack stack) {
        Equipable equipable = Equipable.get(stack);
        if (equipable == null) return false;
        EquipmentSlot slot = equipable.getEquipmentSlot();
        EnumFacing facing = BlockDispenser.func_149937_b(source.getBlockMetadata());
        int x = source.getXInt() + facing.getFrontOffsetX();
        int y = source.getYInt() + facing.getFrontOffsetY();
        int z = source.getZInt() + facing.getFrontOffsetZ();
        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1);
        for (Object found : source.getWorld()
            .getEntitiesWithinAABB(EntityLivingBase.class, area)) {
            EntityLivingBase entity = (EntityLivingBase) found;
            boolean canWear = entity instanceof EntityPlayer || entity instanceof EntityLiving mob && mob.canPickUpLoot();
            if (!canWear || !entity.isEntityAlive() || entity.hasItemInSlot(slot)) continue;
            entity.setItemSlot(slot, stack.splitStack(1));
            if (entity instanceof EntityLiving mob) {
                mob.setEquipmentDropChance(slot.getLegacyIndex(), 2);
                mob.func_110163_bv();
            }
            return true;
        }
        return false;
    }

    public Type getType() {
        return type;
    }

    public Holder<com.akashic.modern.world.item.ArmorMaterial> getMaterial() {
        return material;
    }

    public int getDefense() {
        return damageReduceAmount;
    }

    public float getToughness() {
        return material.value()
            .toughness();
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return type.getSlot();
    }

    @Override
    public Holder<SoundEvent> getEquipSound() {
        return material.value()
            .equipSound();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        return swapWithEquipmentSlot(this, level, player, hand);
    }

    @Override
    public int getEnchantmentValue() {
        return material.value()
            .enchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return material.value()
            .repairIngredient()
            .get()
            .test(repair);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return attributes;
    }

    /** @return {@code null} para usar a textura da camada */
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
        com.akashic.modern.world.item.ArmorMaterial.Layer layer, boolean innerModel) {
        return null;
    }

    @Override
    public final String getArmorTexture(ItemStack stack, Entity entity, int armorType, String overlay) {
        List<com.akashic.modern.world.item.ArmorMaterial.Layer> layers = material.value()
            .layers();
        if (layers.isEmpty()) return null;
        boolean innerModel = type == Type.LEGGINGS;
        com.akashic.modern.world.item.ArmorMaterial.Layer layer = layers.get(0);
        ResourceLocation texture = getArmorTexture(
            stack,
            entity,
            Equipable.byLegacyType(armorType),
            layer,
            innerModel);
        return (texture != null ? texture : layer.texture(innerModel)).toString();
    }

    // Sem isto, uma armadura que não gasta quase não protegeria: o 1.7.10 limita a proteção ao que resta de durabilidade.

    @Override
    public ArmorProperties getProperties(EntityLivingBase wearer, ItemStack stack, DamageSource source, double damage,
        int slot) {
        if (source.isUnblockable()) return new ArmorProperties(0, 0, 0);
        int left = stack.isItemStackDamageable() ? stack.getMaxDamage() + 1 - stack.getItemDamage() : Integer.MAX_VALUE;
        return new ArmorProperties(0, damageReduceAmount / 25D, left);
    }

    @Override
    public int getArmorDisplay(EntityPlayer player, ItemStack stack, int slot) {
        return damageReduceAmount;
    }

    @Override
    public void damageArmor(EntityLivingBase wearer, ItemStack stack, DamageSource source, int damage, int slot) {
        if (source.isFireDamage() && stack.has(DataComponents.FIRE_RESISTANT)) return;
        stack.damageItem(damage, wearer);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final void renderHelmetOverlay(ItemStack stack, EntityPlayer player, ScaledResolution resolution,
        float partialTick, boolean hasScreen, int mouseX, int mouseY) {
        IClientItemExtensions.of(stack)
            .renderHelmetOverlay(
                stack,
                player,
                resolution.getScaledWidth(),
                resolution.getScaledHeight(),
                partialTick);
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
