package com.akashic.modern.sounds;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import com.akashic.modern.network.LayerNetwork;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * Som mandado aos jogadores por perto. O pacote do 1.7.10 não diz a categoria, que no jogo moderno é de quem toca e não
 * do som, nem consegue prender o som a uma entidade.
 */
public final class SoundPacket implements IMessage {

    private static final SoundSource[] SOURCES = SoundSource.values();
    private static final int NO_ENTITY = -1;

    private SoundEvent sound;
    private SoundSource source;
    private float volume;
    private float pitch;
    private double x;
    private double y;
    private double z;
    private int entity = NO_ENTITY;

    /** Usado pelo FML para receber. */
    public SoundPacket() {}

    private SoundPacket(SoundEvent sound, SoundSource source, float volume, float pitch) {
        this.sound = sound;
        this.source = source;
        this.volume = volume;
        this.pitch = pitch;
    }

    static void sendTo(World level, EntityPlayer except, double x, double y, double z, SoundPacket packet) {
        MinecraftServer.getServer()
            .getConfigurationManager()
            .sendToAllNearExcept(
                except,
                x,
                y,
                z,
                packet.sound.getRange(packet.volume),
                level.provider.dimensionId,
                LayerNetwork.CHANNEL.getPacketFrom(packet));
    }

    public static void send(World level, EntityPlayer except, double x, double y, double z, SoundEvent sound,
        SoundSource source, float volume, float pitch) {
        SoundPacket packet = new SoundPacket(sound, source, volume, pitch);
        packet.x = x;
        packet.y = y;
        packet.z = z;
        sendTo(level, except, x, y, z, packet);
    }

    public static void send(EntityPlayer except, Entity entity, SoundEvent sound, SoundSource source, float volume,
        float pitch) {
        SoundPacket packet = new SoundPacket(sound, source, volume, pitch);
        packet.entity = entity.getEntityId();
        sendTo(entity.worldObj, except, entity.posX, entity.posY, entity.posZ, packet);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(
            buf,
            sound.location()
                .toString());
        buf.writeByte(source.ordinal());
        buf.writeFloat(volume);
        buf.writeFloat(pitch);
        buf.writeInt(entity);
        if (entity != NO_ENTITY) return;
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        sound = new SoundEvent(new ResourceLocation(ByteBufUtils.readUTF8String(buf)));
        source = SOURCES[buf.readByte()];
        volume = buf.readFloat();
        pitch = buf.readFloat();
        entity = buf.readInt();
        if (entity != NO_ENTITY) return;
        x = buf.readDouble();
        y = buf.readDouble();
        z = buf.readDouble();
    }

    public static final class Handler implements IMessageHandler<SoundPacket, IMessage> {

        @Override
        public IMessage onMessage(SoundPacket packet, MessageContext context) {
            SoundPlayer player = SoundPlayer.get();
            World level = player.level();
            if (level == null) return null;
            if (packet.entity == NO_ENTITY) player.play(
                level,
                packet.x,
                packet.y,
                packet.z,
                packet.sound,
                packet.source,
                packet.volume,
                packet.pitch,
                false);
            else {
                Entity entity = level.getEntityByID(packet.entity);
                if (entity != null) player.play(entity, packet.sound, packet.source, packet.volume, packet.pitch);
            }
            return null;
        }
    }
}
