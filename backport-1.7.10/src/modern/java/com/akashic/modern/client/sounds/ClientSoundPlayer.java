package com.akashic.modern.client.sounds;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.akashic.modern.client.resources.sounds.EntityBoundSoundInstance;
import com.akashic.modern.client.resources.sounds.SimpleSoundInstance;
import com.akashic.modern.client.resources.sounds.SoundInstance;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundPlayer;
import com.akashic.modern.sounds.SoundSource;

public final class ClientSoundPlayer implements SoundPlayer {

    /** Blocos que o som anda por segundo, quando demora a chegar. */
    private static final double SPEED = 40;

    private final Minecraft minecraft = Minecraft.getMinecraft();

    private SoundManager manager() {
        return SoundManager.of(minecraft.getSoundHandler());
    }

    @Override
    public World level() {
        return minecraft.theWorld;
    }

    @Override
    public boolean isLocalPlayer(EntityPlayer player) {
        return player != null && player == minecraft.thePlayer;
    }

    @Override
    public void play(World level, double x, double y, double z, SoundEvent sound, SoundSource source, float volume,
        float pitch, boolean distanceDelay) {
        // Mundos que não são o do jogador, como o das cenas do Ponder, não fazem barulho por aqui.
        if (level != minecraft.theWorld) return;
        SoundInstance instance = new SimpleSoundInstance(
            sound,
            source,
            volume,
            pitch,
            SoundInstance.createUnseededRandom(),
            x,
            y,
            z);
        double distance = minecraft.renderViewEntity == null ? 0 : minecraft.renderViewEntity.getDistanceSq(x, y, z);
        if (distanceDelay && distance > 100) manager().playDelayed(instance, (int) (Math.sqrt(distance) / SPEED * 20));
        else manager().play(instance);
    }

    @Override
    public void play(Entity entity, SoundEvent sound, SoundSource source, float volume, float pitch) {
        if (entity.worldObj == minecraft.theWorld)
            manager().play(new EntityBoundSoundInstance(sound, source, volume, pitch, entity));
    }
}
