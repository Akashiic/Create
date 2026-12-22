package com.akashic.modern.world.level;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

/** Explosão com um dano escolhido por quem a causa. Fora isso, é a do 1.7.10. */
public final class ModernExplosion extends Explosion {

    /** {@code null} para o dano comum de explosão. */
    private final DamageSource damage;

    private ModernExplosion(World level, Entity source, DamageSource damage, double x, double y, double z,
        float radius) {
        super(level, source, x, y, z, radius);
        this.damage = damage;
    }

    /** O dano de {@code explosion}, chamado no lugar de {@link DamageSource#setExplosionSource}. */
    public static DamageSource damageOf(Explosion explosion) {
        return explosion instanceof ModernExplosion modern && modern.damage != null ? modern.damage
            : DamageSource.setExplosionSource(explosion);
    }

    public static Explosion explode(World level, Entity source, DamageSource damage, double x, double y, double z,
        float radius, boolean fire, ExplosionInteraction interaction) {
        ModernExplosion explosion = new ModernExplosion(level, source, damage, x, y, z, radius);
        explosion.isFlaming = fire;
        explosion.isSmoking = switch (interaction) {
            case NONE, TRIGGER -> false;
            case MOB -> level.getGameRules()
                .getGameRuleBooleanValue("mobGriefing");
            case BLOCK, TNT -> true;
        };
        if (ForgeEventFactory.onExplosionStart(level, explosion)) return explosion;
        explosion.doExplosionA();
        explosion.doExplosionB(level.isRemote);
        if (level.isRemote) return explosion;
        if (!explosion.isSmoking) explosion.affectedBlockPositions.clear();
        for (Object o : level.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            if (player instanceof EntityPlayerMP online && player.getDistanceSq(x, y, z) < 4096)
                online.playerNetServerHandler.sendPacket(
                    new S27PacketExplosion(
                        x,
                        y,
                        z,
                        radius,
                        explosion.affectedBlockPositions,
                        (Vec3) explosion.func_77277_b()
                            .get(player)));
        }
        return explosion;
    }
}
