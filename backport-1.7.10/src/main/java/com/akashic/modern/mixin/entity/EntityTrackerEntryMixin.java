package com.akashic.modern.mixin.entity;

import java.util.List;
import java.util.Set;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.MathHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.world.entity.EntitySync;
import com.akashic.modern.world.entity.PortEntity;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

/** Entrega ao {@link EntitySync} o que o rastreador conta sobre as entidades do port; quem as vê o jogo continua escolhendo. */
@Mixin(EntityTrackerEntry.class)
public abstract class EntityTrackerEntryMixin {

    @Shadow
    public Entity myEntity;

    @Shadow
    public int updateFrequency;

    @Shadow
    public int lastScaledXPosition;

    @Shadow
    public int lastScaledYPosition;

    @Shadow
    public int lastScaledZPosition;

    @Shadow
    private double posX;

    @Shadow
    private double posY;

    @Shadow
    private double posZ;

    @Shadow
    private boolean isDataInitialized;

    @Shadow
    private boolean sendVelocityUpdates;

    @Shadow
    public boolean playerEntitiesUpdated;

    @Shadow
    public Set<EntityPlayerMP> trackingPlayers;

    @Unique
    private EntitySync create$sync;

    @Shadow
    public abstract void sendEventsToPlayers(List<EntityPlayer> players);

    @Shadow
    private void sendMetadataToAllAssociatedPlayers() {}

    @WrapMethod(method = "sendLocationToAllClients")
    private void create$modernSync(List<EntityPlayer> players, Operation<Void> original) {
        if (!(myEntity instanceof PortEntity)) {
            original.call(players);
            return;
        }
        // Serve para o jogo medir a distância até cada jogador.
        lastScaledXPosition = MathHelper.floor_double(myEntity.posX * 32);
        lastScaledYPosition = MathHelper.floor_double(myEntity.posY * 32);
        lastScaledZPosition = MathHelper.floor_double(myEntity.posZ * 32);
        playerEntitiesUpdated = false;
        if (!isDataInitialized || myEntity.getDistanceSq(posX, posY, posZ) > 16) {
            posX = myEntity.posX;
            posY = myEntity.posY;
            posZ = myEntity.posZ;
            isDataInitialized = true;
            playerEntitiesUpdated = true;
            sendEventsToPlayers(players);
        }
        if (create$sync == null)
            create$sync = new EntitySync(myEntity, updateFrequency, sendVelocityUpdates, trackingPlayers);
        create$sync.tick(this::sendMetadataToAllAssociatedPlayers);
    }

    @Inject(
        method = "tryStartWachingThis",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/event/ForgeEventFactory;onStartEntityTracking(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/player/EntityPlayer;)V",
            remap = false))
    private void create$seen(EntityPlayerMP player, CallbackInfo ci) {
        if (myEntity instanceof PortEntity port) port.startSeenByPlayer(player);
    }

    @Inject(
        method = "tryStartWachingThis",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/event/ForgeEventFactory;onStopEntityTracking(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/player/EntityPlayer;)V",
            remap = false))
    private void create$unseen(EntityPlayerMP player, CallbackInfo ci) {
        if (myEntity instanceof PortEntity port) port.stopSeenByPlayer(player);
    }
}
