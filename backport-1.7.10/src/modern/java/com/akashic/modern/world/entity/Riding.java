package com.akashic.modern.world.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.akashic.modern.world.phys.Vec3;

/**
 * Montar e desmontar pelas regras do jogo moderno, em que um veículo leva vários passageiros. Vale para os veículos do
 * port; os do 1.7.10 continuam com um só. Os mixins de {@code mountEntity} chamam estes métodos.
 */
public final class Riding {

    private Riding() {}

    /** @param force ignora a vontade do passageiro e a do veículo */
    public static boolean canMount(Entity rider, Entity vehicle, boolean force) {
        if (vehicle == null || vehicle == rider || vehicle == rider.ridingEntity) return false;
        for (Entity e = vehicle.ridingEntity; e != null; e = e.ridingEntity) if (e == rider) return false;
        if (force) return true;
        boolean willing = rider instanceof ModernEntity own ? own.canRide(vehicle) : wantsToRide(rider);
        return willing && accepts(vehicle, rider);
    }

    /** Resposta comum a todas as entidades: agachado não monta, nem quem acabou de descer. */
    static boolean wantsToRide(Entity rider) {
        return !rider.isSneaking() && rider.port$boardingCooldown() <= 0;
    }

    private static boolean accepts(Entity vehicle, Entity rider) {
        return vehicle instanceof PortEntity port ? port.port$canAddPassenger(rider) : vehicle.riddenByEntity == null;
    }

    public static void setCooldown(Entity rider, int ticks) {
        rider.port$setBoardingCooldown(ticks);
    }

    /** Põe o passageiro em um veículo do port, tirando-o antes do que ele estiver usando. */
    public static void attach(Entity rider, Entity vehicle) {
        if (!canMount(rider, vehicle, true)) return;
        if (rider.ridingEntity != null) rider.mountEntity(null);
        rider.ridingEntity = vehicle;
        ((PortEntity) vehicle).port$addPassenger(rider);
    }

    /** Tira o passageiro de um veículo do port, sem mudar a posição dele. */
    public static void detach(Entity rider) {
        Entity vehicle = rider.ridingEntity;
        rider.ridingEntity = null;
        ((PortEntity) vehicle).port$removePassenger(rider);
    }

    /** Tira uma criatura de um veículo do port e a deixa em um lugar seguro. */
    public static void dismount(EntityLivingBase rider) {
        Entity vehicle = rider.ridingEntity;
        detach(rider);
        if (rider.worldObj.isRemote || rider.ridingEntity == vehicle) return;
        Vec3 spot = rider.isDead ? rider.position()
            : vehicle.isDead ? new Vec3(rider.posX, Math.max(rider.getY(), vehicle.getY()), rider.posZ)
                : vehicle.getDismountLocationForPassenger(rider);
        rider.moveAndSync(spot.x, spot.y, spot.z);
    }

    /** Põe um passageiro no lugar dele no veículo. */
    public static void positionRider(Entity vehicle, Entity rider) {
        if (!(vehicle instanceof PortEntity port)) vehicle.updateRiderPosition();
        else if (vehicle.hasPassenger(rider)) port.port$positionRider(rider, Entity::setPos);
    }

    /** Lugar do passageiro pelos pontos de encaixe dos dois. */
    static void positionByAttachments(Entity vehicle, Entity rider, Entity.MoveFunction move) {
        Vec3 spot = vehicle.getPassengerRidingPosition(rider)
            .subtract(rider.getVehicleAttachmentPoint(vehicle));
        move.accept(rider, spot.x, spot.y, spot.z);
    }

    /** Quanto a entidade é menor ou maior que o normal do tipo dela. */
    public static float sizeFactor(Entity entity) {
        if (entity instanceof EntitySlime slime) return slime.getSlimeSize();
        return entity instanceof EntityLivingBase living && living.isChild() ? 0.5F : 1;
    }

    /** Grava quem está montado, fora os jogadores, que são gravados à parte. */
    public static void savePassengers(Entity vehicle, NBTTagCompound tag) {
        NBTTagList all = new NBTTagList();
        for (Entity rider : vehicle.getPassengers()) {
            NBTTagCompound saved = new NBTTagCompound();
            if (!(rider instanceof EntityPlayer) && rider.saveAsPassenger(saved)) all.appendTag(saved);
        }
        if (all.tagCount() > 0) tag.setTag("Passengers", all);
    }

    /** Onde fica quem desce sem outra indicação: em cima do veículo. */
    public static Vec3 defaultDismountLocation(Entity vehicle) {
        return new Vec3(vehicle.posX, vehicle.boundingBox.maxY, vehicle.posZ);
    }

}
