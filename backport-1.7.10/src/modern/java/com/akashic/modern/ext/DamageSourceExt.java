package com.akashic.modern.ext;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

import com.akashic.modern.core.Holder;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.tags.DamageTypeTags;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.world.damagesource.DamageSources;
import com.akashic.modern.world.damagesource.DamageType;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.phys.Vec3;

/** Métodos do jogo moderno acrescentados a {@link DamageSource}. */
public interface DamageSourceExt {

    private DamageSource source() {
        return (DamageSource) this;
    }

    default Holder<DamageType> typeHolder() {
        return DamageSources.typeOf(source());
    }

    default DamageType type() {
        return typeHolder().value();
    }

    default String getMsgId() {
        return source().damageType;
    }

    default boolean is(ResourceKey<DamageType> key) {
        return typeHolder().is(key);
    }

    /** O 1.7.10 guarda parte das tags como opções do próprio dano, e é isso que vale para os danos dele. */
    default boolean is(TagKey<DamageType> tag) {
        DamageSource s = source();
        if (tag == DamageTypeTags.IS_FIRE && s.isFireDamage()) return true;
        if (tag == DamageTypeTags.IS_EXPLOSION && s.isExplosion()) return true;
        if (tag == DamageTypeTags.IS_PROJECTILE && s.isProjectile()) return true;
        if (tag == DamageTypeTags.BYPASSES_INVULNERABILITY && s.canHarmInCreative()) return true;
        if (tag == DamageTypeTags.BYPASSES_ARMOR && s.isUnblockable()) return true;
        if (tag == DamageTypeTags.BYPASSES_EFFECTS && s.isDamageAbsolute()) return true;
        if (tag == DamageTypeTags.WITCH_RESISTANT_TO && s.isMagicDamage()) return true;
        return typeHolder().is(tag);
    }

    /** Quem encostou: a flecha, e não quem atirou. */
    default Entity getDirectEntity() {
        return source().getSourceOfDamage();
    }

    default boolean isDirect() {
        return source().getEntity() == getDirectEntity();
    }

    default ItemStack getWeaponItem() {
        return getDirectEntity() instanceof EntityLivingBase living ? living.getMainHandItem() : ItemStacks.EMPTY;
    }

    default Vec3 getSourcePosition() {
        Entity direct = getDirectEntity();
        return direct == null ? null : direct.position();
    }

    default float getFoodExhaustion() {
        return source().getHungerDamage();
    }

    default boolean scalesWithDifficulty() {
        return source().isDifficultyScaled();
    }

    default boolean isCreativePlayer() {
        return source().getEntity() instanceof EntityPlayer player && player.capabilities.isCreativeMode;
    }
}
