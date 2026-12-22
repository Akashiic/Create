package com.akashic.modern.world.entity;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.syncher.SynchedEntityData;
import com.akashic.modern.sounds.SoundPlayer;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** O que o servidor conta sobre as entidades do port depois que elas já apareceram. */
public final class EntityPackets {

    private EntityPackets() {}

    abstract static class Message implements IMessage {

        int id;

        Message() {}

        Message(Entity entity) {
            id = entity.getEntityId();
        }

        @Override
        public final void toBytes(ByteBuf raw) {
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(raw);
            buffer.writeVarInt(id);
            write(buffer);
        }

        @Override
        public final void fromBytes(ByteBuf raw) {
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(raw);
            id = buffer.readVarInt();
            read(buffer);
        }

        abstract void write(RegistryFriendlyByteBuf buffer);

        abstract void read(RegistryFriendlyByteBuf buffer);

        abstract void apply(Entity entity, PortEntity port);
    }

    /** Aplica a mensagem se a entidade ainda existir no cliente. */
    abstract static class Handler<T extends Message> implements IMessageHandler<T, IMessage> {

        @Override
        public final IMessage onMessage(T message, MessageContext context) {
            World level = SoundPlayer.get()
                .level();
            if (level != null && level.getEntityByID(message.id) instanceof PortEntity port)
                message.apply((Entity) port, port);
            return null;
        }
    }

    /** Quem está montado, na ordem. */
    public static final class Passengers extends Message {

        private int[] riders;

        public Passengers() {}

        Passengers(Entity vehicle, List<Entity> riders) {
            super(vehicle);
            this.riders = riders.stream()
                .mapToInt(Entity::getEntityId)
                .toArray();
        }

        @Override
        void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeVarIntArray(riders);
        }

        @Override
        void read(RegistryFriendlyByteBuf buffer) {
            riders = buffer.readVarIntArray();
        }

        @Override
        void apply(Entity vehicle, PortEntity port) {
            port.port$state()
                .setExpectedPassengers(riders);
        }

        public static final class Receiver extends Handler<Passengers> {}
    }

    /** Posição exata e direção. De quem está montado vai só a direção. */
    public static final class Move extends Message {

        private static final int STEPS = 3;

        private boolean hasPosition;
        private double x;
        private double y;
        private double z;
        private byte yaw;
        private byte pitch;
        private boolean onGround;

        public Move() {}

        Move(Entity entity, boolean hasPosition) {
            super(entity);
            this.hasPosition = hasPosition;
            x = entity.getX();
            y = entity.getY();
            z = entity.getZ();
            yaw = (byte) Math.floor(entity.rotationYaw * 256 / 360);
            pitch = (byte) Math.floor(entity.rotationPitch * 256 / 360);
            onGround = entity.onGround;
        }

        @Override
        void write(RegistryFriendlyByteBuf buffer) {
            buffer.writeBoolean(hasPosition);
            if (hasPosition) {
                buffer.writeDouble(x);
                buffer.writeDouble(y);
                buffer.writeDouble(z);
            }
            buffer.writeByte(yaw);
            buffer.writeByte(pitch);
            buffer.writeBoolean(onGround);
        }

        @Override
        void read(RegistryFriendlyByteBuf buffer) {
            hasPosition = buffer.readBoolean();
            if (hasPosition) {
                x = buffer.readDouble();
                y = buffer.readDouble();
                z = buffer.readDouble();
            }
            yaw = buffer.readByte();
            pitch = buffer.readByte();
            onGround = buffer.readBoolean();
        }

        @Override
        void apply(Entity entity, PortEntity port) {
            if (port.isControlledByLocalInstance()) return;
            port.port$lerpTo(
                hasPosition ? x : entity.getX(),
                hasPosition ? y : entity.getY(),
                hasPosition ? z : entity.getZ(),
                yaw * 360 / 256F,
                pitch * 360 / 256F,
                STEPS);
            entity.onGround = onGround;
        }

        public static final class Receiver extends Handler<Move> {}
    }

    /** Valores sincronizados que mudaram. */
    public static final class Data extends Message {

        private List<SynchedEntityData.DataValue<?>> values;
        /** Só a entidade sabe ler os valores, então eles esperam por ela. */
        private RegistryFriendlyByteBuf unread;

        public Data() {}

        Data(Entity entity, List<SynchedEntityData.DataValue<?>> values) {
            super(entity);
            this.values = values;
        }

        @Override
        void write(RegistryFriendlyByteBuf buffer) {
            SynchedEntityData.write(buffer, values);
        }

        @Override
        void read(RegistryFriendlyByteBuf buffer) {
            unread = new RegistryFriendlyByteBuf(buffer.copy());
        }

        @Override
        void apply(Entity entity, PortEntity port) {
            SynchedEntityData data = port.getSynchedData();
            data.assignValues(data.read(unread));
        }

        public static final class Receiver extends Handler<Data> {}
    }
}
