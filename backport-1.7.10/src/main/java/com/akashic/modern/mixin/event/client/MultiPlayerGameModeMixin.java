package com.akashic.modern.mixin.event.client;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.common.CommonHooks;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import com.akashic.modern.neoforge.internal.ClientClicks;
import com.akashic.modern.neoforge.internal.ClientGameMode;
import com.akashic.modern.neoforge.internal.Clicks;
import com.akashic.modern.network.protocol.game.ServerboundPlayerActionPacket;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

/** Cliques em blocos no cliente: avisa os ouvintes do clique esquerdo e obedece ao que responderam sobre os dois. */
@Mixin(PlayerControllerMP.class)
public abstract class MultiPlayerGameModeMixin implements ClientGameMode {

    @Shadow
    @Final
    private Minecraft mc;

    @Shadow
    private void syncCurrentPlayItem() {
        throw new AssertionError();
    }

    @Override
    public void create$syncHeldItem() {
        syncCurrentPlayItem();
    }

    // O Backhand ainda ataca e quebra com a segunda mão depois de o clique ter sido resolvido

    @Inject(method = "clickBlock", at = @At("HEAD"), cancellable = true)
    private void create$clickIsOver(int x, int y, int z, int side, CallbackInfo ci) {
        if (ClientClicks.isOver()) ci.cancel();
    }

    @Inject(method = "attackEntity", at = @At("HEAD"), cancellable = true)
    private void create$attackIsOver(EntityPlayer player, Entity target, CallbackInfo ci) {
        if (ClientClicks.isOver()) ci.cancel();
    }

    // Clique esquerdo

    @WrapWithCondition(
        method = { "clickBlock", "onPlayerDamageBlock" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;clickBlockCreative(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/multiplayer/PlayerControllerMP;IIII)V"))
    private boolean create$breakInCreative(Minecraft minecraft, PlayerControllerMP self, int x, int y, int z,
        int side) {
        return !create$askToBreak(x, y, z, side).isCanceled();
    }

    private LeftClickBlock create$askToBreak(int x, int y, int z, int side) {
        return CommonHooks
            .onLeftClickBlock(mc.thePlayer, new BlockPos(x, y, z), Clicks.face(side), ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
    }

    @Inject(
        method = "clickBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/WorldClient;getBlock(III)Lnet/minecraft/block/Block;"))
    private void create$askToStart(int x, int y, int z, int side, CallbackInfo ci,
        @Share("left") LocalRef<LeftClickBlock> left) {
        left.set(create$askToBreak(x, y, z, side));
    }

    @WrapWithCondition(
        method = "clickBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;onBlockClicked(Lnet/minecraft/world/World;IIILnet/minecraft/entity/player/EntityPlayer;)V"))
    private boolean create$touchBlock(Block block, World world, int x, int y, int z, EntityPlayer player,
        @Share("left") LocalRef<LeftClickBlock> left) {
        return !left.get()
            .getUseBlock()
            .isFalse();
    }

    @Inject(
        method = "clickBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;getPlayerRelativeBlockHardness(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;III)F"),
        cancellable = true)
    private void create$startBreaking(int x, int y, int z, int side, CallbackInfo ci,
        @Share("left") LocalRef<LeftClickBlock> left) {
        if (left.get()
            .getUseItem()
            .isFalse()) ci.cancel();
    }

    @Inject(
        method = "onPlayerDamageBlock",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;stepSoundTickCounter:F",
            opcode = Opcodes.PUTFIELD,
            ordinal = 0,
            shift = At.Shift.AFTER),
        cancellable = true)
    private void create$keepBreaking(int x, int y, int z, int side, CallbackInfo ci) {
        if (CommonHooks.onClientMineHold(mc.thePlayer, new BlockPos(x, y, z), Clicks.face(side))
            .getUseItem()
            .isFalse()) ci.cancel();
    }

    // Clique direito

    /** O jogo moderno faz o clique em duas etapas, e só passa à do 1.7.10 se a do ponto exato não resolver. */
    @Inject(
        method = "interactWithEntitySendPacket",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;syncCurrentPlayItem()V",
            shift = At.Shift.AFTER),
        cancellable = true)
    private void create$interactAt(EntityPlayer player, Entity target, CallbackInfoReturnable<Boolean> cir) {
        if (ClientClicks.isOver(player)) cir.setReturnValue(false);
        else if (ClientClicks.entityAt(player, target)) cir.setReturnValue(true);
    }

    @WrapOperation(
        method = "onPlayerRightClick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;isSneaking()Z"))
    private boolean create$useBlockEvenSneaking(EntityPlayer player, Operation<Boolean> original) {
        Clicks.Click click = ClientClicks.block();
        return (click == null || !click.forcesBlock()) && original.call(player);
    }

    @WrapOperation(
        method = "onPlayerRightClick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/Item;onItemUseFirst(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;IIIIFFF)Z",
            remap = false))
    private boolean create$useItemFirst(Item item, ItemStack stack, EntityPlayer player, World world, int x, int y,
        int z, int side, float hitX, float hitY, float hitZ, Operation<Boolean> original) {
        Clicks.Click click = ClientClicks.block();
        return (click == null || !click.deniesItem())
            && original.call(item, stack, player, world, x, y, z, side, hitX, hitY, hitZ);
    }

    @WrapOperation(
        method = "onPlayerRightClick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;onBlockActivated(Lnet/minecraft/world/World;IIILnet/minecraft/entity/player/EntityPlayer;IFFF)Z"))
    private boolean create$useBlock(Block block, World world, int x, int y, int z, EntityPlayer player, int side,
        float hitX, float hitY, float hitZ, Operation<Boolean> original) {
        Clicks.Click click = ClientClicks.block();
        return (click == null || !click.deniesBlock())
            && original.call(block, world, x, y, z, player, side, hitX, hitY, hitZ);
    }

    @WrapOperation(
        method = "onPlayerRightClick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;tryPlaceItemIntoWorld(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;IIIIFFF)Z"))
    private boolean create$useItem(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, Operation<Boolean> original) {
        Clicks.Click click = ClientClicks.block();
        return (click == null || !click.deniesItem())
            && original.call(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
    }
}
