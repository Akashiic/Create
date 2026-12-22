package com.akashic.modern.world.damagesource;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.DamageSource;
import net.minecraft.world.Explosion;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.resources.ResourceKey;

/** Danos do jogo. Os que o 1.7.10 já tem são os objetos dele, porque o resto do jogo os compara por identidade. */
public final class DamageSources {

    public static final DamageSources INSTANCE = new DamageSources();

    private DamageSources() {}

    public static Holder<DamageType> typeOf(DamageSource source) {
        return source instanceof ModernDamageSource modern ? modern.typeHolder()
            : DamageTypes.ofLegacy(source.damageType);
    }

    public DamageSource source(ResourceKey<DamageType> type) {
        return new ModernDamageSource(BuiltInRegistries.DAMAGE_TYPE.getHolderOrThrow(type));
    }

    public DamageSource source(ResourceKey<DamageType> type, Entity entity) {
        return new ModernDamageSource(BuiltInRegistries.DAMAGE_TYPE.getHolderOrThrow(type), entity);
    }

    public DamageSource source(ResourceKey<DamageType> type, Entity direct, Entity causing) {
        return new ModernDamageSource(BuiltInRegistries.DAMAGE_TYPE.getHolderOrThrow(type), direct, causing);
    }

    public DamageSource inFire() {
        return DamageSource.inFire;
    }

    public DamageSource onFire() {
        return DamageSource.onFire;
    }

    public DamageSource lava() {
        return DamageSource.lava;
    }

    public DamageSource inWall() {
        return DamageSource.inWall;
    }

    public DamageSource cramming() {
        return source(DamageTypes.CRAMMING);
    }

    public DamageSource drown() {
        return DamageSource.drown;
    }

    public DamageSource starve() {
        return DamageSource.starve;
    }

    public DamageSource cactus() {
        return DamageSource.cactus;
    }

    public DamageSource fall() {
        return DamageSource.fall;
    }

    public DamageSource fellOutOfWorld() {
        return DamageSource.outOfWorld;
    }

    public DamageSource generic() {
        return DamageSource.generic;
    }

    /** O 1.7.10 usa o dano do vazio para matar sem exceção. */
    public DamageSource genericKill() {
        return DamageSource.outOfWorld;
    }

    public DamageSource magic() {
        return DamageSource.magic;
    }

    public DamageSource wither() {
        return DamageSource.wither;
    }

    public DamageSource anvil(Entity block) {
        return DamageSource.anvil;
    }

    public DamageSource fallingBlock(Entity block) {
        return DamageSource.fallingBlock;
    }

    public DamageSource mobAttack(EntityLivingBase attacker) {
        return DamageSource.causeMobDamage(attacker);
    }

    public DamageSource playerAttack(EntityPlayer attacker) {
        return DamageSource.causePlayerDamage(attacker);
    }

    public DamageSource arrow(EntityArrow arrow, Entity shooter) {
        return DamageSource.causeArrowDamage(arrow, shooter);
    }

    public DamageSource thrown(Entity projectile, Entity thrower) {
        return DamageSource.causeThrownDamage(projectile, thrower);
    }

    public DamageSource indirectMagic(Entity direct, Entity causing) {
        return DamageSource.causeIndirectMagicDamage(direct, causing);
    }

    public DamageSource thorns(Entity attacker) {
        return DamageSource.causeThornsDamage(attacker);
    }

    public DamageSource explosion(Explosion explosion) {
        return DamageSource.setExplosionSource(explosion);
    }
}
