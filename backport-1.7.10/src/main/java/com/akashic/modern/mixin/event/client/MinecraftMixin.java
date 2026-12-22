package com.akashic.modern.mixin.event.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.neoforge.client.ClientHooks;
import com.akashic.modern.neoforge.client.event.ClientPlayerNetworkEvent;
import com.akashic.modern.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.event.tick.LevelTickEvent;
import com.akashic.modern.neoforge.internal.ClientClicks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;

/**
 * Pergunta aos ouvintes antes de cada clique e avisa dos tiques do mundo e da saída. O Backhand troca o corpo inteiro
 * do clique direito, então nele só o começo e o fim podem ser usados.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow
    private int leftClickCounter;
    @Shadow
    private int rightClickDelayTimer;
    @Shadow
    public EntityClientPlayerMP thePlayer;
    @Shadow
    public WorldClient theWorld;
    @Shadow
    public PlayerControllerMP playerController;
    @Shadow
    public MovingObjectPosition objectMouseOver;

    // Usar

    @Inject(method = "func_147121_ag", at = @At("HEAD"), cancellable = true)
    private void create$beginUse(CallbackInfo ci) {
        if (ClientClicks.beginUse()) return;
        rightClickDelayTimer = 4;
        ci.cancel();
    }

    @Inject(method = "func_147121_ag", at = @At("RETURN"))
    private void create$endUse(CallbackInfo ci) {
        ClientClicks.endUse();
    }

    // Atacar

    @Inject(method = "func_147116_af", at = @At("HEAD"), cancellable = true)
    private void create$askToAttack(CallbackInfo ci, @Share("still") LocalBooleanRef still) {
        if (leftClickCounter > 0 || objectMouseOver == null) return;
        InteractionKeyMappingTriggered event = ClientClicks.askToAttack();
        if (event.isCanceled()) {
            if (event.shouldSwingHand()) thePlayer.swingItem();
            ci.cancel();
            return;
        }
        still.set(!event.shouldSwingHand());
        if (objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.MISS)
            ClientHooks.onEmptyLeftClick(thePlayer);
    }

    @WrapWithCondition(
        method = "func_147116_af",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;swingItem()V"))
    private boolean create$swingWhileAttacking(EntityClientPlayerMP player, @Share("still") LocalBooleanRef still) {
        return !still.get();
    }

    @Inject(
        method = "func_147115_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;onPlayerDamageBlock(IIII)V"),
        cancellable = true)
    private void create$askToKeepBreaking(boolean pressed, CallbackInfo ci, @Share("still") LocalBooleanRef still) {
        InteractionKeyMappingTriggered event = ClientClicks.askToAttack();
        still.set(!event.shouldSwingHand());
        if (!event.isCanceled()) return;
        if (event.shouldSwingHand()) {
            Minecraft.getMinecraft().effectRenderer.addBlockHitEffects(
                objectMouseOver.blockX,
                objectMouseOver.blockY,
                objectMouseOver.blockZ,
                objectMouseOver);
            thePlayer.swingItem();
        }
        ci.cancel();
    }

    @ModifyExpressionValue(
        method = "func_147115_a",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;isCurrentToolAdventureModeExempt(III)Z"))
    private boolean create$swingWhileBreaking(boolean original, @Share("still") LocalBooleanRef still) {
        return original && !still.get();
    }

    // Escolher o bloco

    @Inject(method = "func_147112_ai", at = @At("HEAD"), cancellable = true)
    private void create$askToPick(CallbackInfo ci) {
        if (!ClientClicks.askToPick()) ci.cancel();
    }

    // Mundo

    @WrapOperation(
        method = "runTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;tick()V"))
    private void create$tickWorld(WorldClient world, Operation<Void> original) {
        NeoForge.EVENT_BUS.post(new LevelTickEvent.Pre(() -> true, world));
        original.call(world);
        NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(() -> true, world));
    }

    @Inject(
        method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
        at = @At("HEAD"))
    private void create$leave(WorldClient world, String message, CallbackInfo ci) {
        if (world != null || theWorld == null) return;
        NeoForge.EVENT_BUS.post(
            new ClientPlayerNetworkEvent.LoggingOut(
                playerController,
                thePlayer,
                thePlayer == null ? null : thePlayer.sendQueue.getNetworkManager()));
    }
}
