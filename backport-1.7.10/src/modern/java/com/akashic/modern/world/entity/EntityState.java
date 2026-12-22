package com.akashic.modern.world.entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.akashic.modern.neoforge.entity.IEntityWithComplexSpawn;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.syncher.SynchedEntityData;

import io.netty.buffer.ByteBuf;

/** Dados e regras comuns das entidades do port, que não cabem em uma classe mãe porque há duas. */
public final class EntityState {

    /** Se uma entidade aparece para quem está em um ponto. No cliente quem responde é o renderizador dela. */
    @FunctionalInterface
    public interface RenderCheck {

        boolean test(Entity entity, double x, double y, double z);
    }

    public static RenderCheck renderCheck = Entity::shouldRender;
    /** O que o cliente faz quando o servidor diz que alguém montou. */
    public static Consumer<Entity> mounted = rider -> {};

    private final Entity entity;
    private final EntityType<?> type;
    private SynchedEntityData data;
    private EntityDimensions dimensions;
    private Entity.RemovalReason removalReason;
    /** A lista é trocada inteira a cada mudança, para quem a está percorrendo não quebrar. */
    private List<Entity> passengers = List.of();
    private Pose pose = Pose.STANDING;
    /** Verdadeiro enquanto o jogo confere se a entidade caiu do mundo; veja {@code ModernEntity.kill}. */
    boolean belowWorld;
    private boolean inLevel;
    /** No cliente, quem o servidor diz que está montado, na ordem dele. Alguns podem ainda não ter chegado. */
    private int[] expectedPassengers = {};

    EntityState(Entity entity, EntityType<?> type) {
        this.entity = entity;
        this.type = type;
        this.dimensions = type.getDimensions();
    }

    void setData(SynchedEntityData data) {
        this.data = data;
    }

    public EntityType<?> type() {
        return type;
    }

    public SynchedEntityData data() {
        return data;
    }

    public EntityDimensions dimensions() {
        return dimensions;
    }

    /** Muda o tamanho sem mexer na caixa; quem chama reposiciona a entidade. */
    void setDimensions(EntityDimensions value) {
        dimensions = value;
        entity.width = value.width();
        entity.height = value.height();
    }

    public Pose pose() {
        return pose;
    }

    void setPose(Pose value) {
        pose = value;
    }

    public Entity.RemovalReason removalReason() {
        return removalReason;
    }

    void removed(Entity.RemovalReason reason) {
        if (removalReason == null) removalReason = reason;
        if (removalReason.shouldDestroy()) entity.stopRiding();
        for (Entity rider : passengers) rider.stopRiding();
    }

    void unloaded() {
        if (removalReason == null) removalReason = Entity.RemovalReason.UNLOADED_TO_CHUNK;
    }

    void revive() {
        removalReason = null;
    }

    /** Chamado quando o mundo passa a ter a entidade. No cliente isso se repete quando o chunk dela volta. */
    public void joinedLevel() {
        if (inLevel) return;
        inLevel = true;
        ((PortEntity) entity).onAddedToLevel();
    }

    public void leftLevel() {
        if (!inLevel) return;
        inLevel = false;
        ((PortEntity) entity).onRemovedFromLevel();
    }

    public List<Entity> passengers() {
        return passengers;
    }

    void addPassenger(Entity rider) {
        if (rider.ridingEntity != entity)
            throw new IllegalStateException("Use x.startRiding(y), não y.addPassenger(x)");
        List<Entity> all = new ArrayList<>(passengers);
        // Um jogador vai para a frente, porque é o primeiro quem controla o veículo.
        boolean first = !entity.worldObj.isRemote && rider instanceof EntityPlayer
            && !all.isEmpty()
            && !(all.get(0) instanceof EntityPlayer);
        all.add(first ? 0 : all.size(), rider);
        if (entity.worldObj.isRemote) all.sort(Comparator.comparingInt(this::expectedIndex));
        setPassengers(all);
    }

    /** Quem o servidor ainda não citou fica por último. */
    private int expectedIndex(Entity rider) {
        for (int i = 0; i < expectedPassengers.length; i++) if (expectedPassengers[i] == rider.getEntityId()) return i;
        return Integer.MAX_VALUE;
    }

    void removePassenger(Entity rider) {
        if (rider.ridingEntity == entity)
            throw new IllegalStateException("Use x.stopRiding(y), não y.removePassenger(x)");
        List<Entity> all = new ArrayList<>(passengers);
        all.remove(rider);
        setPassengers(all);
        Riding.setCooldown(rider, 60);
    }

    /** O campo do 1.7.10 mostra só o primeiro, para o código do jogo saber que há alguém montado. */
    private void setPassengers(List<Entity> all) {
        passengers = List.copyOf(all);
        entity.riddenByEntity = passengers.isEmpty() ? null : passengers.get(0);
    }

    boolean hasExactlyOnePlayerPassenger() {
        return Riding.hasExactlyOnePlayer(entity);
    }

    boolean shouldBeSaved() {
        if (removalReason != null && !removalReason.shouldSave()) return false;
        if (entity.ridingEntity != null) return false;
        return passengers.isEmpty() || !hasExactlyOnePlayerPassenger();
    }

    void writeSpawnData(ByteBuf raw) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(raw);
        buffer.writeVarInt(entity.getEntityId());
        buffer.writeUUID(entity.getUniqueID());
        buffer.writeDouble(entity.posX);
        buffer.writeDouble(entity.posY);
        buffer.writeDouble(entity.posZ);
        buffer.writeFloat(entity.rotationYaw);
        buffer.writeFloat(entity.rotationPitch);
        buffer.writeFloat(entity instanceof EntityLivingBase living ? living.rotationYawHead : entity.rotationYaw);
        buffer.writeDouble(entity.motionX);
        buffer.writeDouble(entity.motionY);
        buffer.writeDouble(entity.motionZ);
        buffer.writeVarInt(entity.ridingEntity == null ? -1 : entity.ridingEntity.getEntityId());
        buffer.writeVarIntArray(
            passengers.stream()
                .mapToInt(Entity::getEntityId)
                .toArray());
        SynchedEntityData.write(buffer, data.getNonDefaultValues());
        if (entity instanceof IEntityWithComplexSpawn complex) complex.writeSpawnData(buffer);
    }

    void readSpawnData(ByteBuf raw) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(raw);
        entity.setEntityId(buffer.readVarInt());
        entity.setUUID(buffer.readUUID());
        double x = buffer.readDouble();
        double y = buffer.readDouble();
        double z = buffer.readDouble();
        float yaw = buffer.readFloat();
        entity.moveTo(x, y, z, yaw, buffer.readFloat());
        entity.prevRotationYaw = entity.rotationYaw;
        entity.prevRotationPitch = entity.rotationPitch;
        float head = buffer.readFloat();
        if (entity instanceof EntityLivingBase living) {
            living.rotationYawHead = living.prevRotationYawHead = head;
            living.renderYawOffset = living.prevRenderYawOffset = head;
        }
        entity.setDeltaMovement(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        int vehicle = buffer.readVarInt();
        expectedPassengers = buffer.readVarIntArray();
        data.assignValues(data.read(buffer));
        if (entity instanceof IEntityWithComplexSpawn complex) complex.readSpawnData(buffer);
        World level = entity.worldObj;
        if (vehicle >= 0) {
            Entity found = level.getEntityByID(vehicle);
            if (found != null) entity.startRiding(found, true);
        }
        mountExpected();
    }

    /** Deixa montado no cliente exatamente quem o servidor diz, na mesma ordem. */
    void setExpectedPassengers(int[] ids) {
        expectedPassengers = ids;
        for (Entity rider : passengers) if (expectedIndex(rider) == Integer.MAX_VALUE) rider.stopRiding();
        mountExpected();
        List<Entity> all = new ArrayList<>(passengers);
        all.sort(Comparator.comparingInt(this::expectedIndex));
        setPassengers(all);
    }

    /** Monta quem já chegou ao cliente. Quem chegar depois traz o número do veículo consigo. */
    private void mountExpected() {
        for (int id : expectedPassengers) {
            Entity rider = entity.worldObj.getEntityByID(id);
            if (rider == null || rider.ridingEntity == entity) continue;
            rider.startRiding(entity, true);
            if (rider.ridingEntity == entity) mounted.accept(rider);
        }
    }
}
