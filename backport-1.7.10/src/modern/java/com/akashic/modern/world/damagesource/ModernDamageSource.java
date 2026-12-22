package com.akashic.modern.world.damagesource;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;

import com.akashic.modern.core.Holder;
import com.akashic.modern.tags.DamageTypeTags;
import com.akashic.modern.world.phys.Vec3;

/** Dano de um {@link DamageType}, com as opções do 1.7.10 tiradas das tags dele. */
public class ModernDamageSource extends DamageSource {

    private final Holder<DamageType> type;
    private final Entity direct;
    private final Entity causing;
    private final Vec3 position;

    public ModernDamageSource(Holder<DamageType> type) {
        this(type, null, null, null);
    }

    public ModernDamageSource(Holder<DamageType> type, Entity entity) {
        this(type, entity, entity);
    }

    public ModernDamageSource(Holder<DamageType> type, Entity direct, Entity causing) {
        this(type, direct, causing, null);
    }

    public ModernDamageSource(Holder<DamageType> type, Vec3 position) {
        this(type, null, null, position);
    }

    public ModernDamageSource(Holder<DamageType> type, Entity direct, Entity causing, Vec3 position) {
        super(
            type.value()
                .msgId());
        this.type = type;
        this.direct = direct;
        this.causing = causing;
        this.position = position;
        if (type.is(DamageTypeTags.IS_FIRE)) setFireDamage();
        if (type.is(DamageTypeTags.IS_EXPLOSION)) setExplosion();
        if (type.is(DamageTypeTags.IS_PROJECTILE)) setProjectile();
        if (type.is(DamageTypeTags.BYPASSES_ARMOR)) setDamageBypassesArmor();
        if (type.is(DamageTypeTags.BYPASSES_EFFECTS)) setDamageIsAbsolute();
        if (type.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) setDamageAllowedInCreativeMode();
        if (type.is(DamageTypeTags.WITCH_RESISTANT_TO)) setMagicDamage();
    }

    @Override
    public Holder<DamageType> typeHolder() {
        return type;
    }

    @Override
    public Entity getEntity() {
        return causing;
    }

    @Override
    public Entity getSourceOfDamage() {
        return direct;
    }

    @Override
    public Vec3 getSourcePosition() {
        return position != null ? position : super.getSourcePosition();
    }

    @Override
    public float getHungerDamage() {
        return type.value()
            .exhaustion();
    }

    @Override
    public boolean isDifficultyScaled() {
        return switch (type.value()
            .scaling()) {
            case NEVER -> false;
            case WHEN_CAUSED_BY_LIVING_NON_PLAYER -> causing instanceof EntityLivingBase
                && !(causing instanceof EntityPlayer);
            case ALWAYS -> true;
        };
    }

    /** Mensagem de morte: com quem causou, com quem estava lutando com a vítima, ou sozinha. */
    @Override
    public IChatComponent func_151519_b(EntityLivingBase victim) {
        String key = "death.attack." + damageType;
        IChatComponent name = victim.func_145748_c_();
        if (causing == null && direct == null) {
            EntityLivingBase rival = victim.func_94060_bK();
            return rival == null ? new ChatComponentTranslation(key, name)
                : new ChatComponentTranslation(key + ".player", name, rival.func_145748_c_());
        }
        IChatComponent killer = (causing == null ? direct : causing).func_145748_c_();
        ItemStack weapon = causing instanceof EntityLivingBase living ? living.getHeldItem() : null;
        return weapon != null && weapon.hasDisplayName()
            ? new ChatComponentTranslation(key + ".item", name, killer, weapon.func_151000_E())
            : new ChatComponentTranslation(key, name, killer);
    }
}
