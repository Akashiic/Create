package com.akashic.modern.ext;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.IntStream;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.core.Holder;
import com.akashic.modern.neoforge.common.EffectCure;
import com.akashic.modern.neoforge.common.EffectCures;
import com.akashic.modern.neoforge.event.entity.living.LivingKnockBackEvent;
import com.akashic.modern.neoforge.internal.EntityHooks;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.effect.MobEffects;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.entity.HumanoidArm;
import com.akashic.modern.world.entity.ai.attributes.AttributeMap;
import com.akashic.modern.world.entity.ai.attributes.AttributeSupplier;
import com.akashic.modern.world.entity.ai.attributes.Attributes;
import com.akashic.modern.world.entity.ai.attributes.StepHeightInstance;
import com.akashic.modern.world.food.Eating;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.phys.Vec3;

/** Métodos do jogo moderno acrescentados a {@link EntityLivingBase}. Pilhas vazias são {@link ItemStacks#EMPTY}. */
public interface LivingEntityExt extends EntityExt {

    private EntityLivingBase living() {
        return (EntityLivingBase) this;
    }

    /** Sons de cair de pouca e de muita altura. */
    record Fallsounds(SoundEvent small, SoundEvent big) {}

    static AttributeSupplier.Builder createLivingAttributes() {
        return AttributeSupplier.builder()
            .add(Attributes.MAX_HEALTH)
            .add(Attributes.KNOCKBACK_RESISTANCE)
            .add(Attributes.MOVEMENT_SPEED)
            .add(Attributes.STEP_HEIGHT);
    }

    static EquipmentSlot getSlotForHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
    }

    // Efeitos

    /** Se poções arremessadas fazem algo nela. */
    default boolean isAffectedByPotions() {
        return true;
    }

    default boolean hasEffect(Holder<Potion> effect) {
        return living().isPotionActive(effect.value().id);
    }

    default PotionEffect getEffect(Holder<Potion> effect) {
        return living().getActivePotionEffect(effect.value());
    }

    @SuppressWarnings("unchecked")
    default Collection<PotionEffect> getActiveEffects() {
        return living().getActivePotionEffects();
    }

    default boolean addEffect(PotionEffect effect) {
        return addEffect(effect, null);
    }

    /** @return se o efeito passou a valer, ou ficou mais forte ou mais longo */
    default boolean addEffect(PotionEffect effect, Entity source) {
        if (!living().isPotionApplicable(effect)) return false;
        PotionEffect old = living().getActivePotionEffect(Potion.potionTypes[effect.getPotionID()]);
        boolean improves = old == null || effect.getAmplifier() > old.getAmplifier()
            || effect.getAmplifier() == old.getAmplifier() && effect.getDuration() > old.getDuration();
        living().addPotionEffect(effect);
        return improves;
    }

    default boolean removeEffect(Holder<Potion> effect) {
        boolean had = hasEffect(effect);
        living().removePotionEffect(effect.value().id);
        return had;
    }

    /** O 1.7.10 cura mostrando a cada efeito o item que o tira. */
    default boolean removeEffectsCuredBy(EffectCure cure) {
        int before = getActiveEffects().size();
        if (cure == EffectCures.MILK) living().curePotionEffects(new ItemStack(Items.milk_bucket));
        else if (cure == EffectCures.HONEY) living().removePotionEffect(Potion.poison.id);
        return getActiveEffects().size() < before;
    }

    default boolean removeAllEffects() {
        boolean any = !getActiveEffects().isEmpty();
        living().clearActivePotions();
        return any;
    }

    // Atributos

    /** @return o atributo da criatura, ou {@code null} se ela não o tiver */
    default IAttributeInstance getAttribute(Holder<IAttribute> attribute) {
        if (attribute.value() == Attributes.STEP_HEIGHT.value()) return new StepHeightInstance(living());
        return living().getEntityAttribute(attribute.value());
    }

    /** Valor do atributo; o padrão dele em quem não o tem, como o alcance de uma criatura que não é jogador. */
    default double getAttributeValue(Holder<IAttribute> attribute) {
        IAttributeInstance instance = getAttribute(attribute);
        return instance == null ? attribute.value()
            .getDefaultValue() : instance.getAttributeValue();
    }

    default double getAttributeBaseValue(Holder<IAttribute> attribute) {
        IAttributeInstance instance = getAttribute(attribute);
        return instance == null ? attribute.value()
            .getDefaultValue() : instance.getBaseValue();
    }

    default AttributeMap getAttributes() {
        return new AttributeMap(living());
    }

    // Itens

    default ItemStack getItemBySlot(EquipmentSlot slot) {
        if (slot == EquipmentSlot.OFFHAND) return getOffhandItem();
        return ItemStacks.wrap(living().getEquipmentInSlot(slot.getLegacyIndex()));
    }

    default void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        if (slot == EquipmentSlot.OFFHAND) setItemInHand(InteractionHand.OFF_HAND, stack);
        else living().setCurrentItemOrArmor(slot.getLegacyIndex(), ItemStacks.unwrap(stack));
    }

    default boolean hasItemInSlot(EquipmentSlot slot) {
        return !getItemBySlot(slot).isEmpty();
    }

    /** As peças de armadura, dos pés para a cabeça. */
    default Iterable<ItemStack> getArmorSlots() {
        return IntStream.rangeClosed(1, 4)
            .mapToObj(i -> ItemStacks.wrap(living().getEquipmentInSlot(i)))
            .toList();
    }

    default Iterable<ItemStack> getHandSlots() {
        return List.of(getMainHandItem(), getOffhandItem());
    }

    default ItemStack getMainHandItem() {
        return ItemStacks.wrap(living().getHeldItem());
    }

    default ItemStack getOffhandItem() {
        return ItemStacks.EMPTY;
    }

    default ItemStack getItemInHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? getMainHandItem() : getOffhandItem();
    }

    default void setItemInHand(InteractionHand hand, ItemStack stack) {
        if (hand == InteractionHand.MAIN_HAND) living().setCurrentItemOrArmor(0, ItemStacks.unwrap(stack));
    }

    default boolean isHolding(Item item) {
        return isHolding(stack -> stack.getItem() == item);
    }

    default boolean isHolding(Predicate<ItemStack> test) {
        return test.test(getMainHandItem()) || test.test(getOffhandItem());
    }

    default HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    default ItemStack getUseItem() {
        return ItemStacks.EMPTY;
    }

    default int getUseItemRemainingTicks() {
        return 0;
    }

    default int getTicksUsingItem() {
        return isUsingItem() ? getUseItem().getMaxItemUseDuration() - getUseItemRemainingTicks() : 0;
    }

    /** Só o jogador usa itens aos poucos no 1.7.10. Quem anda com arco ou espada erguida é animado de outro jeito. */
    default boolean isUsingItem() {
        return !getUseItem().isEmpty();
    }

    default InteractionHand getUsedItemHand() {
        return InteractionHand.MAIN_HAND;
    }

    default void swing(InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND) living().swingItem();
    }

    // Vida e combate

    default boolean isDeadOrDying() {
        return living().getHealth() <= 0;
    }

    default boolean isBaby() {
        return living().isChild();
    }

    default int getArmorValue() {
        return living().getTotalArmorValue();
    }

    /**
     * Empurra para o lado contrário de {@code (x, z)}. O knockBack do 1.7.10 ignora a força, levanta até quem está no ar
     * e trata a resistência como sorte, por isso a conta aqui é a do jogo moderno.
     */
    default void knockback(double strength, double x, double z) {
        EntityLivingBase e = living();
        LivingKnockBackEvent event = EntityHooks.knockBack(e, (float) strength, x, z);
        if (event.isCanceled()) return;
        x = event.getRatioX();
        z = event.getRatioZ();
        double force = event.getStrength() * (1 - getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        if (force <= 0) return;
        e.isAirBorne = true;
        while (x * x + z * z < 1e-5) {
            x = (Math.random() - Math.random()) * 0.01;
            z = (Math.random() - Math.random()) * 0.01;
        }
        double scale = force / Math.sqrt(x * x + z * z);
        e.motionX = e.motionX / 2 - x * scale;
        if (e.onGround) e.motionY = Math.min(0.4, e.motionY / 2 + force);
        e.motionZ = e.motionZ / 2 - z * scale;
    }

    default EntityLivingBase getLastHurtByMob() {
        return living().getAITarget();
    }

    /** Quem a criatura persegue. As antigas guardam o alvo em outro lugar, fora das tarefas. */
    default EntityLivingBase getTarget() {
        if (!(living() instanceof EntityLiving mob)) return null;
        EntityLivingBase target = mob.getAttackTarget();
        return target == null && mob instanceof EntityCreature old
            && old.getEntityToAttack() instanceof EntityLivingBase other ? other : target;
    }

    default void setTarget(EntityLivingBase target) {
        if (!(living() instanceof EntityLiving mob)) return;
        mob.setAttackTarget(target);
        if (mob instanceof EntityCreature old) old.setTarget((Entity) target);
    }

    default void setLastHurtByMob(EntityLivingBase attacker) {
        living().setRevengeTarget(attacker);
    }

    default void setLastHurtMob(Entity target) {
        living().setLastAttacker(target);
    }

    /** Quem ganha a experiência e os itens de jogador se a criatura morrer logo. */
    default void setLastHurtByPlayer(EntityPlayer player) {
        throw new AssertionError();
    }

    /** Há quantos ticks a criatura está parada, conta usada para ela sumir. */
    default void setNoActionTime(int ticks) {
        throw new AssertionError();
    }

    default int getNoActionTime() {
        return living().getAge();
    }

    // Movimento

    /** Tamanho em relação ao normal. O 1.7.10 não muda o tamanho das criaturas por atributo. */
    default float getScale() {
        return 1;
    }

    default void travel(Vec3 input) {
        living().moveEntityWithHeading((float) input.x, (float) input.z);
    }

    /** Se quer pular, ou subir dentro de um líquido. */
    default boolean isJumping() {
        throw new AssertionError();
    }

    default float getSpeed() {
        return living().getAIMoveSpeed();
    }

    default void setYBodyRot(float yaw) {
        living().renderYawOffset = yaw;
    }

    default float getYHeadRot() {
        return living().getRotationYawHead();
    }

    default void setYHeadRot(float yaw) {
        living().setRotationYawHead(yaw);
    }

    default void lerpHeadTo(float yaw, int steps) {
        setYHeadRot(yaw);
    }

    default boolean onClimbable() {
        return living().isOnLadder();
    }

    default boolean isFallFlying() {
        return false;
    }

    default boolean isVisuallySwimming() {
        return false;
    }

    default boolean isSleeping() {
        return living().isPlayerSleeping();
    }

    default boolean hasLineOfSight(Entity target) {
        return living().canEntityBeSeen(target);
    }

    default boolean isCurrentlyGlowing() {
        return hasEffect(MobEffects.GLOWING);
    }

    default SoundEvent getEatingSound(ItemStack stack) {
        return stack.getEatingSound();
    }

    default SoundEvent getDrinkingSound(ItemStack stack) {
        return stack.getDrinkingSound();
    }

    /** @return o que fica na mão depois de comer */
    default ItemStack eat(World level, ItemStack stack, FoodProperties food) {
        return Eating.eat(living(), level, stack, food);
    }

    default boolean canDrownInFluidType(FluidType type) {
        return !living().canBreatheUnderwater() && type.canDrownIn(living());
    }
}
