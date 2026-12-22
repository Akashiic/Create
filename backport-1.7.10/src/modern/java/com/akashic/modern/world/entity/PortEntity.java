package com.akashic.modern.world.entity;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

import com.akashic.modern.network.syncher.SyncedDataHolder;
import com.akashic.modern.network.syncher.SynchedEntityData;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;

/**
 * O que {@link ModernEntity} e {@link ModernLivingEntity} têm em comum. No jogo moderno vários destes métodos são
 * protegidos; os que começam com {@code port$} são a porta de entrada para o resto da camada chamá-los.
 */
public interface PortEntity extends TypedEntity, SyncedDataHolder, IEntityAdditionalSpawnData {

    /** @return os dados comuns, ou {@code null} enquanto o construtor do jogo ainda está rodando */
    EntityState port$state();

    boolean port$canAddPassenger(Entity rider);

    void port$addPassenger(Entity rider);

    void port$removePassenger(Entity rider);

    void port$positionRider(Entity rider, Entity.MoveFunction move);

    void port$lerpTo(double x, double y, double z, float yaw, float pitch, int steps);

    void port$lerpMotion(double x, double y, double z);

    void setRemoved(Entity.RemovalReason reason);

    void onClientRemoval();

    void onAddedToLevel();

    void onRemovedFromLevel();

    /** Se é este lado do jogo que decide a posição. */
    boolean isControlledByLocalInstance();

    void startSeenByPlayer(EntityPlayerMP player);

    void stopSeenByPlayer(EntityPlayerMP player);

    boolean ignoreExplosion(net.minecraft.world.Explosion explosion);

    default SynchedEntityData getSynchedData() {
        return port$state().data();
    }

    default List<Entity> port$passengers() {
        return port$state().passengers();
    }

    @Override
    default EntityType<?> modernType() {
        EntityState state = port$state();
        return state == null ? null : state.type();
    }
}
