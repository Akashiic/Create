package com.akashic.modern.mixin.ext;

import java.util.List;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.ext.PotionEntityExt;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** Acrescenta {@link PotionEntityExt} à classe do jogo. */
@Mixin(EntityPotion.class)
public abstract class PotionEntityMixin implements PotionEntityExt {

    @Shadow
    private ItemStack potionDamage;

    @Override
    public ItemStack getItem() {
        // Só depois do primeiro uso o jogo cria a pilha de uma poção que veio sem ela.
        if (potionDamage == null) potionDamage = new ItemStack(Items.potionitem, 1, 0);
        return potionDamage;
    }

    @Override
    public void setItem(ItemStack stack) {
        potionDamage = stack.copy();
        potionDamage.stackSize = 1;
    }

    @ModifyExpressionValue(
        method = "onImpact",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getEntitiesWithinAABB(Ljava/lang/Class;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"))
    private List<EntityLivingBase> create$onlyAffected(List<EntityLivingBase> near) {
        near.removeIf(e -> !e.isAffectedByPotions());
        return near;
    }
}
