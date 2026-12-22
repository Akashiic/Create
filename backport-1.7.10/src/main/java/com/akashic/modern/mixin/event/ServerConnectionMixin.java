package com.akashic.modern.mixin.event;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.server.management.ItemInWorldManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.common.CommonHooks;
import com.akashic.modern.neoforge.internal.Clicks;
import com.akashic.modern.network.protocol.game.ServerboundPlayerActionPacket.Action;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;

/** O fim e a desistência de quebrar um bloco, que o Forge 1.7.10 não avisa. */
@Mixin(NetHandlerPlayServer.class)
public abstract class ServerConnectionMixin {

    @Shadow
    public EntityPlayerMP playerEntity;

    @WrapWithCondition(
        method = "processPlayerDigging",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/management/ItemInWorldManager;uncheckedTryHarvestBlock(III)V"))
    private boolean create$askToFinish(ItemInWorldManager mode, int x, int y, int z,
        @Local(argsOnly = true) C07PacketPlayerDigging packet) {
        return create$ask(x, y, z, packet, Action.STOP_DESTROY_BLOCK);
    }

    @WrapWithCondition(
        method = "processPlayerDigging",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/management/ItemInWorldManager;cancelDestroyingBlock(III)V"))
    private boolean create$askToAbort(ItemInWorldManager mode, int x, int y, int z,
        @Local(argsOnly = true) C07PacketPlayerDigging packet) {
        return create$ask(x, y, z, packet, Action.ABORT_DESTROY_BLOCK);
    }

    @Unique
    private boolean create$ask(int x, int y, int z, C07PacketPlayerDigging packet, Action action) {
        return !CommonHooks
            .onLeftClickBlock(playerEntity, new BlockPos(x, y, z), Clicks.face(packet.func_149501_f()), action)
            .isCanceled();
    }
}
