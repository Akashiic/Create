package com.akashic.modern.world.item;

import java.util.Random;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;

import com.akashic.modern.neoforge.common.util.TriState;

/** Item que troca as migalhas e o som de quem o está usando. */
public interface UseEffects {

    /** Se os efeitos saem neste tique. {@code DEFAULT} segue o ritmo do jogo. */
    default TriState useEffectsNow(ItemStack stack, EntityLivingBase entity) {
        return TriState.DEFAULT;
    }

    /** @return {@code true} se o item já fez os efeitos dele e os do jogo não devem sair */
    boolean triggerUseEffects(ItemStack stack, EntityLivingBase entity, int count, Random random);

    /** Migalhas do item saindo da boca de quem o usa. Só aparecem no cliente. */
    static void spawnItemParticles(EntityLivingBase entity, ItemStack stack, int count) {
        Random random = entity.getRNG();
        String name = "iconcrack_" + Item.getIdFromItem(stack.getItem())
            + (stack.getHasSubtypes() ? "_" + stack.getItemDamage() : "");
        float pitch = -entity.rotationPitch * (float) Math.PI / 180, yaw = -entity.rotationYaw * (float) Math.PI / 180;
        for (int i = 0; i < count; i++) {
            Vec3 speed = Vec3.createVectorHelper((random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0);
            speed.rotateAroundX(pitch);
            speed.rotateAroundY(yaw);
            Vec3 at = Vec3.createVectorHelper((random.nextFloat() - 0.5) * 0.3, -random.nextFloat() * 0.6 - 0.3, 0.6);
            at.rotateAroundX(pitch);
            at.rotateAroundY(yaw);
            // No cliente a altura do próprio jogador já é a dos olhos.
            double eyes = entity.posY + entity.getEyeHeight();
            entity.worldObj.spawnParticle(
                name,
                entity.posX + at.xCoord,
                eyes + at.yCoord,
                entity.posZ + at.zCoord,
                speed.xCoord,
                speed.yCoord + 0.05,
                speed.zCoord);
        }
    }
}
