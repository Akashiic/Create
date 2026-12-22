package com.akashic.modern.world.food;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** O que acontece quando alguém termina de comer. */
public final class Eating {

    private Eating() {}

    /** @return o que fica na mão: o resto da pilha ou, por exemplo, a tigela vazia */
    public static ItemStack eat(EntityLivingBase entity, World level, ItemStack stack, FoodProperties food) {
        EntityPlayer player = entity instanceof EntityPlayer p ? p : null;
        if (player != null) {
            player.getFoodStats()
                .addStats(food.nutrition(), food.saturationModifier());
            level.playSoundAtEntity(player, "random.burp", 0.5F, level.rand.nextFloat() * 0.1F + 0.9F);
        }
        if (!level.isRemote) for (FoodProperties.PossibleEffect e : food.effects())
            if (level.rand.nextFloat() < e.probability()) entity.addPotionEffect(e.effect());

        if (player != null && player.isCreative()) return stack;
        stack.shrink(1);
        if (player == null || food.usingConvertsTo()
            .isEmpty()) return stack;
        ItemStack rest = food.usingConvertsTo()
            .get()
            .copy();
        if (stack.isEmpty()) return rest;
        if (!level.isRemote && !player.inventory.addItemStackToInventory(rest))
            player.dropPlayerItemWithRandomChoice(rest, false);
        return stack;
    }
}
