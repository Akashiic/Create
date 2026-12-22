package com.akashic.modern.mixin.event;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.internal.Clicks;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.item.Hands;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

/** Clique direito em um bloco, no servidor: diz ao evento onde ele acertou e obedece ao que o port respondeu. */
@Mixin(ItemInWorldManager.class)
public abstract class GameModeMixin {

    @WrapOperation(
        method = "activateBlockOrUseItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/event/ForgeEventFactory;onPlayerInteract(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraftforge/event/entity/player/PlayerInteractEvent$Action;IIIILnet/minecraft/world/World;)Lnet/minecraftforge/event/entity/player/PlayerInteractEvent;",
            remap = false))
    private PlayerInteractEvent create$askToUse(EntityPlayer player, PlayerInteractEvent.Action action, int x, int y,
        int z, int side, World world, Operation<PlayerInteractEvent> original,
        @Local(argsOnly = true, ordinal = 0) float hitX, @Local(argsOnly = true, ordinal = 1) float hitY,
        @Local(argsOnly = true, ordinal = 2) float hitZ, @Share("click") LocalRef<Clicks.Click> shared) {
        InteractionHand hand = Hands.acting(player);
        Clicks.Click click = Clicks.begin(
            hand,
            new BlockHitResult(
                new Vec3(x + hitX, y + hitY, z + hitZ),
                Clicks.face(side),
                new BlockPos(x, y, z),
                false));
        shared.set(click);
        PlayerInteractEvent event;
        try {
            event = original.call(player, action, x, y, z, side, world);
        } finally {
            Clicks.end();
        }
        if (click.isCanceled() && click.getResult()
            .shouldSwing()) player.swing(hand, true);
        return event;
    }

    @WrapOperation(
        method = "activateBlockOrUseItem",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;isSneaking()Z"))
    private boolean create$useBlockEvenSneaking(EntityPlayer player, Operation<Boolean> original,
        @Share("click") LocalRef<Clicks.Click> click) {
        return !click.get()
            .forcesBlock() && original.call(player);
    }

    @WrapOperation(
        method = "activateBlockOrUseItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/Item;onItemUseFirst(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;IIIIFFF)Z",
            remap = false))
    private boolean create$useItemFirst(Item item, ItemStack stack, EntityPlayer player, World world, int x, int y,
        int z, int side, float hitX, float hitY, float hitZ, Operation<Boolean> original,
        @Share("click") LocalRef<Clicks.Click> click) {
        return !click.get()
            .deniesItem() && original.call(item, stack, player, world, x, y, z, side, hitX, hitY, hitZ);
    }
}
