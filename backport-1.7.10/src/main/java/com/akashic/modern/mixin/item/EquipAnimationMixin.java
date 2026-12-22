package com.akashic.modern.mixin.item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.world.item.ItemLogic;

/** Deixa o item do port dizer se o braço desce e sobe quando a pilha na mão muda, por exemplo ao gastar ar ou durabilidade. */
@Mixin(ItemRenderer.class)
public abstract class EquipAnimationMixin {

    @Shadow
    private Minecraft mc;

    @Shadow
    private ItemStack itemToRender;

    @Shadow
    private float equippedProgress;

    @Shadow
    private int equippedItemSlot;

    /** A pilha antiga, enquanto o braço desce com ela. */
    @Unique
    private ItemStack create$lowering;

    @Inject(method = "updateEquippedItem", at = @At("HEAD"))
    private void create$askItem(CallbackInfo ci) {
        create$lowering = null;
        InventoryPlayer inventory = mc.thePlayer.inventory;
        ItemStack held = inventory.getCurrentItem();
        if (held == null || itemToRender == null || !(itemToRender.getItem() instanceof ItemLogic item)) return;
        boolean slotChanged = equippedItemSlot != inventory.currentItem;
        if (held == itemToRender && !slotChanged) return;
        if (item.shouldCauseReequipAnimation(itemToRender, held, slotChanged)) create$lowering = itemToRender;
        else {
            itemToRender = held;
            equippedItemSlot = inventory.currentItem;
        }
    }

    @ModifyVariable(method = "updateEquippedItem", at = @At("STORE"), ordinal = 1)
    private float create$lower(float target) {
        return create$lowering == null ? target : 0;
    }

    @Inject(method = "updateEquippedItem", at = @At("RETURN"))
    private void create$keepOld(CallbackInfo ci) {
        // O 1.7.10 já troca a pilha quando só os dados mudam; aqui ela espera o braço chegar embaixo.
        if (create$lowering != null && equippedProgress >= 0.1F) itemToRender = create$lowering;
    }
}
