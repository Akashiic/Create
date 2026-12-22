package com.akashic.modern.world.entity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEndPortal;
import net.minecraft.block.BlockPortal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.world.phys.Vec3;

/**
 * Montar e desmontar pelas regras do jogo moderno, em que um veículo leva vários passageiros. Vale para os veículos do
 * port; os do 1.7.10 continuam com um só. Os mixins de {@code mountEntity} chamam estes métodos.
 */
public final class Riding {

    private static final Logger LOGGER = LogManager.getLogger("Create");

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
            : vehicle.isRemoved() || isInPortal(vehicle)
                ? new Vec3(rider.posX, Math.max(rider.getY(), vehicle.getY()), rider.posZ)
                : vehicle.getDismountLocationForPassenger(rider);
        rider.moveAndSync(spot.x, spot.y, spot.z);
    }

    private static boolean isInPortal(Entity entity) {
        Block block = entity.worldObj.getBlock(entity.getBlockX(), entity.getBlockY(), entity.getBlockZ());
        return block instanceof BlockPortal || block instanceof BlockEndPortal;
    }

    /** Se quem está montado segue as regras do jogo moderno: basta um dos dois ser do port. */
    public static boolean isModern(Entity rider) {
        return rider.ridingEntity != null && (rider instanceof PortEntity || rider.ridingEntity instanceof PortEntity);
    }

    /** Põe um passageiro no lugar dele no veículo. */
    public static void positionRider(Entity vehicle, Entity rider) {
        if (vehicle instanceof PortEntity port) {
            if (vehicle.hasPassenger(rider)) port.port$positionRider(rider, Entity::setPos);
        } else if (rider instanceof PortEntity) positionByAttachments(vehicle, rider, Entity::setPos);
        else vehicle.updateRiderPosition();
    }

    /** Tira da lista quem morreu ou foi parar em outro lugar sem descer, o que o 1.7.10 deixa acontecer. */
    public static void dropMissing(Entity vehicle) {
        if (!(vehicle instanceof PortEntity port)) return;
        for (Entity rider : port.port$passengers()) if (rider.isDead || rider.ridingEntity != vehicle) {
            if (rider.ridingEntity == vehicle) rider.ridingEntity = null;
            port.port$removePassenger(rider);
        }
    }

    /** Solta quem estava em uma entidade que saiu do mundo com o chunk dela. */
    public static void unloaded(PortEntity vehicle) {
        vehicle.port$state()
            .unloaded();
        for (Entity rider : vehicle.port$passengers()) if (rider.ridingEntity == vehicle) detach(rider);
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

    // Disco. O veículo grava os passageiros, ao contrário do 1.7.10, sempre que um dos dois é do port.

    /** Se esta entidade, ou o que a carrega, vai em um veículo do port, que então é quem a grava. */
    public static boolean isSavedByVehicle(Entity rider) {
        for (Entity e = rider; e.ridingEntity != null; e = e.ridingEntity) if (isModern(e)) return true;
        return false;
    }

    /** Grava quem está montado, fora os jogadores, que são gravados à parte. */
    public static void savePassengers(Entity vehicle, NBTTagCompound tag) {
        NBTTagList all = new NBTTagList();
        for (Entity rider : vehicle.getPassengers()) {
            NBTTagCompound saved = new NBTTagCompound();
            if (!(rider instanceof EntityPlayer) && rider.saveAsPassenger(saved)) all.appendTag(saved);
        }
        NBTTagList waiting = vehicle.port$savedPassengers();
        if (waiting != null) for (int i = 0; i < waiting.tagCount(); i++) all.appendTag(
            waiting.getCompoundTagAt(i)
                .copy());
        if (all.tagCount() > 0) tag.setTag("Passengers", all);
    }

    /**
     * Guarda os passageiros gravados com uma entidade que acaba de ser lida. Eles só voltam no primeiro tick dela, quando
     * os chunks em volta já existem.
     */
    public static void rememberPassengers(Entity vehicle, NBTTagCompound tag) {
        NBTTagList saved = tag.getTagList("Passengers", 10);
        if (saved.tagCount() > 0) vehicle.port$setSavedPassengers(saved);
    }

    public static void restorePassengers(Entity vehicle) {
        NBTTagList saved = vehicle.port$savedPassengers();
        if (saved == null || vehicle.worldObj.isRemote) return;
        vehicle.port$setSavedPassengers(null);
        for (int i = 0; i < saved.tagCount(); i++) {
            Entity rider = EntityType.loadEntityRecursive(saved.getCompoundTagAt(i), vehicle.worldObj, e -> e);
            if (rider == null) continue;
            rider.startRiding(vehicle, true);
            spawnAll(rider);
        }
    }

    private static void spawnAll(Entity root) {
        for (Entity e : root.getSelfAndPassengers()) {
            boolean before = e.forceSpawn;
            e.forceSpawn = true;
            e.worldObj.spawnEntityInWorld(e);
            e.forceSpawn = before;
        }
    }

    /**
     * O que sai do mundo com um chunk: os passageiros saem com o veículo, onde quer que estejam, e não saem sem ele.
     *
     * @param leaving o que o 1.7.10 tiraria
     */
    public static List<Entity> unloadedWith(List<Entity> leaving) {
        if (leaving.stream()
            .noneMatch(e -> isModern(e) || e.getPassengers().stream().anyMatch(Riding::isModern))) return leaving;
        Set<Entity> all = new LinkedHashSet<>();
        for (Entity e : leaving) {
            Entity root = e.getRootVehicle();
            boolean stays = isSavedByVehicle(e) && !(root.addedToChunk && root.chunkCoordX == e.chunkCoordX
                && root.chunkCoordZ == e.chunkCoordZ);
            if (stays) {
                e.addedToChunk = false;
                continue;
            }
            all.add(e);
            for (Entity rider : e.getIndirectPassengers())
                if (isSavedByVehicle(rider) && !(rider instanceof EntityPlayer)) all.add(rider);
        }
        return new ArrayList<>(all);
    }

    // Jogador que sai do jogo montado: leva o veículo consigo se ninguém mais está nele.

    public static void saveVehicleWithPlayer(EntityPlayer player, NBTTagCompound tag) {
        if (!isSavedByVehicle(player)) return;
        Entity root = player.getRootVehicle();
        NBTTagCompound saved = new NBTTagCompound();
        if (!hasExactlyOnePlayer(root) || !root.saveAsPassenger(saved)) return;
        NBTTagCompound stored = new NBTTagCompound();
        UUID direct = player.ridingEntity.getUniqueID();
        stored.setLong("AttachMost", direct.getMostSignificantBits());
        stored.setLong("AttachLeast", direct.getLeastSignificantBits());
        stored.setTag("Entity", saved);
        tag.setTag("RootVehicle", stored);
    }

    public static void restoreVehicleWithPlayer(EntityPlayer player, NBTTagCompound tag) {
        if (tag == null || !tag.hasKey("RootVehicle", 10)) return;
        NBTTagCompound stored = tag.getCompoundTag("RootVehicle");
        Entity root = EntityType.loadEntityRecursive(stored.getCompoundTag("Entity"), player.worldObj, e -> e);
        if (root == null) return;
        spawnAll(root);
        UUID direct = new UUID(stored.getLong("AttachMost"), stored.getLong("AttachLeast"));
        for (Entity e : root.getSelfAndPassengers()) if (e.getUniqueID()
            .equals(direct)) {
                player.startRiding(e, true);
                break;
            }
        if (player.ridingEntity != null) return;
        LOGGER.warn("O jogador não pôde voltar ao veículo em que saiu");
        for (Entity e : root.getSelfAndPassengers()) e.discard();
    }

    /** Solta o jogador que está saindo e tira do mundo o que foi gravado com ele. */
    public static void leaveWithPlayer(EntityPlayer player) {
        if (!isSavedByVehicle(player)) return;
        Entity root = player.getRootVehicle();
        boolean takes = hasExactlyOnePlayer(root);
        leaveVehicle(player);
        if (!takes) return;
        List<Entity> all = new ArrayList<>();
        root.getSelfAndPassengers()
            .forEach(all::add);
        for (Entity e : all) {
            if (e instanceof PortEntity port) port.setRemoved(Entity.RemovalReason.UNLOADED_WITH_PLAYER);
            else e.setDead();
        }
    }

    /** Solta quem sai do mundo sem passar pela morte, e não procura um lugar para pôr. */
    public static void leaveVehicle(Entity rider) {
        Entity vehicle = rider.ridingEntity;
        if (vehicle instanceof PortEntity) detach(rider);
        else if (vehicle != null && rider instanceof PortEntity) {
            if (vehicle.riddenByEntity == rider) vehicle.riddenByEntity = null;
            rider.ridingEntity = null;
        }
    }

    public static boolean hasExactlyOnePlayer(Entity root) {
        int players = 0;
        for (Entity e : root.getIndirectPassengers()) if (e instanceof EntityPlayer) players++;
        return players == 1;
    }

    /** Onde fica quem desce sem outra indicação: em cima do veículo. */
    public static Vec3 defaultDismountLocation(Entity vehicle) {
        return new Vec3(vehicle.posX, vehicle.boundingBox.maxY, vehicle.posZ);
    }

}
