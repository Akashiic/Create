package net.createmod.catnip.levelWrappers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;

/**
 * Outro mundo com aparência de mundo do cliente. As partículas do 1.7.10 aceitam qualquer mundo, então este não precisa
 * ser um {@code WorldClient}, cuja criação avisaria os outros mods de um mundo novo.
 */
public class WrappedClientLevel extends WrappedLevel {

    private WrappedClientLevel(World level) {
        super(level);
    }

    public static WrappedClientLevel of(World level) {
        return new WrappedClientLevel(level);
    }

    @Override
    public int getMaxLocalRawBrightness(BlockPos pos) {
        return getRawBrightness(pos, skylightSubtracted);
    }

    @Override
    public void addParticle(ParticleOptions particle, double x, double y, double z, double vx, double vy, double vz) {
        level.addParticle(particle, x, y, z, vx, vy, vz);
    }

    @Override
    public void addParticle(ParticleOptions particle, boolean force, double x, double y, double z, double vx,
        double vy, double vz) {
        level.addParticle(particle, force, x, y, z, vx, vy, vz);
    }

    @Override
    public void addAlwaysVisibleParticle(ParticleOptions particle, double x, double y, double z, double vx, double vy,
        double vz) {
        level.addAlwaysVisibleParticle(particle, x, y, z, vx, vy, vz);
    }

    @Override
    public void addAlwaysVisibleParticle(ParticleOptions particle, boolean force, double x, double y, double z,
        double vx, double vy, double vz) {
        level.addAlwaysVisibleParticle(particle, force, x, y, z, vx, vy, vz);
    }

    @Override
    public void playLocalSound(double x, double y, double z, SoundEvent sound, SoundSource source, float volume,
        float pitch, boolean distanceDelay) {
        level.playLocalSound(x, y, z, sound, source, volume, pitch, distanceDelay);
    }

    @Override
    public void playSeededSound(EntityPlayer except, double x, double y, double z, Holder<SoundEvent> sound,
        SoundSource source, float volume, float pitch, long seed) {
        level.playSeededSound(except, x, y, z, sound, source, volume, pitch, seed);
    }

    @Override
    public boolean addFreshEntity(Entity entity) {
        return false;
    }

    public World getWrappedLevel() {
        return level;
    }
}
