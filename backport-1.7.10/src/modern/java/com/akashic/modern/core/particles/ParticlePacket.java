package com.akashic.modern.core.particles;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.LayerNetwork;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.sounds.SoundPlayer;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Partículas que o servidor manda. O pacote do 1.7.10 só leva um nome, e as do jogo moderno têm dados próprios. */
public final class ParticlePacket implements IMessage {

    private static final int RANGE = 32;
    private static final int FORCED_RANGE = 512;

    private ParticleOptions particle;
    private boolean force;
    private double x;
    private double y;
    private double z;
    private int count;
    private float dx;
    private float dy;
    private float dz;
    private float speed;

    /** Usado pelo FML para receber. */
    public ParticlePacket() {}

    public ParticlePacket(ParticleOptions particle, boolean force, double x, double y, double z, int count, double dx,
        double dy, double dz, double speed) {
        this.particle = particle;
        this.force = force;
        this.x = x;
        this.y = y;
        this.z = z;
        this.count = count;
        this.dx = (float) dx;
        this.dy = (float) dy;
        this.dz = (float) dz;
        this.speed = (float) speed;
    }

    /** @return falso se o jogador está longe demais */
    public boolean sendTo(EntityPlayerMP player) {
        double range = force ? FORCED_RANGE : RANGE;
        if (player.getDistanceSq(x, y, z) >= range * range) return false;
        LayerNetwork.CHANNEL.sendTo(this, player);
        return true;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(
            buf,
            BuiltInRegistries.PARTICLE_TYPE.getKey(particle.getType())
                .toString());
        buf.writeBoolean(force);
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
        buf.writeInt(count);
        buf.writeFloat(dx);
        buf.writeFloat(dy);
        buf.writeFloat(dz);
        buf.writeFloat(speed);
        encode(particle, particle.getType(), new RegistryFriendlyByteBuf(buf));
    }

    @SuppressWarnings("unchecked")
    private static <T extends ParticleOptions> void encode(ParticleOptions particle, ParticleType<T> type,
        RegistryFriendlyByteBuf buf) {
        type.streamCodec()
            .encode(buf, (T) particle);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        ParticleType<?> type = BuiltInRegistries.PARTICLE_TYPE.get(new ResourceLocation(ByteBufUtils.readUTF8String(buf)));
        if (type == null) return;
        force = buf.readBoolean();
        x = buf.readDouble();
        y = buf.readDouble();
        z = buf.readDouble();
        count = buf.readInt();
        dx = buf.readFloat();
        dy = buf.readFloat();
        dz = buf.readFloat();
        speed = buf.readFloat();
        particle = type.streamCodec()
            .decode(new RegistryFriendlyByteBuf(buf));
    }

    private void spawn(World level) {
        if (count == 0) {
            level.addParticle(particle, force, x, y, z, speed * dx, speed * dy, speed * dz);
            return;
        }
        Random random = level.rand;
        for (int i = 0; i < count; i++) level.addParticle(
            particle,
            force,
            x + random.nextGaussian() * dx,
            y + random.nextGaussian() * dy,
            z + random.nextGaussian() * dz,
            random.nextGaussian() * speed,
            random.nextGaussian() * speed,
            random.nextGaussian() * speed);
    }

    public static final class Handler implements IMessageHandler<ParticlePacket, IMessage> {

        @Override
        public IMessage onMessage(ParticlePacket packet, MessageContext context) {
            World level = SoundPlayer.get()
                .level();
            if (level != null && packet.particle != null) packet.spawn(level);
            return null;
        }
    }
}
