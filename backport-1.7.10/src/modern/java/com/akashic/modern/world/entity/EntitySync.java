package com.akashic.modern.world.entity;

import java.util.List;
import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S19PacketEntityHeadLook;
import net.minecraft.network.play.server.S1BPacketEntityAttach;

import com.akashic.modern.network.LayerNetwork;
import com.akashic.modern.network.syncher.SynchedEntityData.DataValue;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.common.network.simpleimpl.IMessage;

/**
 * Conta a quem vê uma entidade do port o que mudou nela, com as regras do jogo moderno. O rastreador do 1.7.10 arredonda
 * a posição para 1/32 de bloco e só conhece um passageiro.
 */
public final class EntitySync {

    private static final double MIN_MOVE = 7.6293945E-6;
    private static final int FULL_UPDATE = 60;

    private final Entity entity;
    private final PortEntity port;
    private final int interval;
    private final boolean trackVelocity;
    private final Set<EntityPlayerMP> watching;

    private Vec3 sentPosition;
    private Vec3 sentVelocity;
    private int sentYaw;
    private int sentPitch;
    private int sentHead;
    private boolean sentOnGround;
    private boolean wasRiding;
    private Entity sentVehicle;
    private List<Entity> sentPassengers = List.of();
    private int ticks;

    public EntitySync(Entity entity, int interval, boolean trackVelocity, Set<EntityPlayerMP> watching) {
        this.entity = entity;
        this.port = (PortEntity) entity;
        this.interval = interval;
        this.trackVelocity = trackVelocity;
        this.watching = watching;
        sentPosition = entity.position();
        sentVelocity = entity.getDeltaMovement();
        sentYaw = pack(entity.rotationYaw);
        sentPitch = pack(entity.rotationPitch);
        sentHead = pack(entity.getRotationYawHead());
        sentOnGround = entity.onGround;
    }

    private static int pack(float degrees) {
        return Mth.floor(degrees * 256 / 360);
    }

    /** @param legacyData manda o que a entidade guarda à moda do 1.7.10, como a vida e os atributos */
    public void tick(Runnable legacyData) {
        List<Entity> passengers = port.port$passengers();
        if (!passengers.equals(sentPassengers)) {
            send(new EntityPackets.Passengers(entity, passengers));
            sentPassengers = passengers;
        }
        if (sentVehicle != entity.ridingEntity || entity.ridingEntity != null && ticks % FULL_UPDATE == 0) {
            sentVehicle = entity.ridingEntity;
            send(new S1BPacketEntityAttach(0, entity, sentVehicle));
        }
        if (ticks % interval == 0 || entity.isAirBorne
            || port.getSynchedData()
                .isDirty()
            || entity.getDataWatcher()
                .hasChanges()) {
            boolean velocity = trackVelocity || entity.isAirBorne;
            if (entity.ridingEntity == null) move(velocity);
            else turnOnly();
            sendData();
            legacyData.run();
            int head = pack(entity.getRotationYawHead());
            if (entity instanceof EntityLivingBase && head != sentHead) {
                send(new S19PacketEntityHeadLook(entity, (byte) head));
                sentHead = head;
            }
            entity.isAirBorne = false;
        }
        ticks++;
        if (entity.velocityChanged) {
            entity.velocityChanged = false;
            send(new S12PacketEntityVelocity(entity));
        }
    }

    private void move(boolean velocity) {
        Vec3 position = entity.position();
        int yaw = pack(entity.rotationYaw), pitch = pack(entity.rotationPitch);
        boolean moved = position.subtract(sentPosition)
            .lengthSqr() >= MIN_MOVE || ticks % FULL_UPDATE == 0;
        boolean turned = yaw != sentYaw || pitch != sentPitch;
        if (ticks > 0 && (moved || turned || wasRiding || sentOnGround != entity.onGround)) {
            send(new EntityPackets.Move(entity, true));
            sentPosition = position;
            sentYaw = yaw;
            sentPitch = pitch;
            sentOnGround = entity.onGround;
        }
        if (velocity && ticks > 0) {
            Vec3 now = entity.getDeltaMovement();
            double change = now.distanceToSqr(sentVelocity);
            if (change > 1.0E-7 || change > 0 && now.lengthSqr() == 0) {
                sentVelocity = now;
                send(new S12PacketEntityVelocity(entity));
            }
        }
        wasRiding = false;
    }

    private void turnOnly() {
        int yaw = pack(entity.rotationYaw), pitch = pack(entity.rotationPitch);
        if (yaw != sentYaw || pitch != sentPitch) {
            send(new EntityPackets.Move(entity, false));
            sentYaw = yaw;
            sentPitch = pitch;
        }
        sentPosition = entity.position();
        wasRiding = true;
    }

    private void sendData() {
        List<DataValue<?>> changed = port.getSynchedData()
            .packDirty();
        if (changed != null) send(new EntityPackets.Data(entity, changed));
    }

    private void send(IMessage message) {
        for (EntityPlayerMP player : watching) LayerNetwork.CHANNEL.sendTo(message, player);
    }

    private void send(Packet packet) {
        for (EntityPlayerMP player : watching) player.playerNetServerHandler.sendPacket(packet);
    }
}
