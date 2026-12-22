package com.akashic.modern.world.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.phys.Vec3;

/**
 * Usa qualquer item, do port ou de outro mod, do jeito que o jogo moderno pede. É o que as máquinas que imitam um
 * jogador chamam. O 1.7.10 só responde se o uso deu certo ou não.
 */
public final class ItemUses {

    private ItemUses() {}

    /** Passa pela pilha, e não pelo item, para que os mods de proteção possam desfazer o que foi posto. */
    public static InteractionResult useOn(ItemStack stack, UseOnContext context) {
        BlockPos pos = context.getClickedPos();
        Vec3 hit = context.getClickLocation();
        return result(
            stack.tryPlaceItemIntoWorld(
                context.getPlayer(),
                context.getLevel(),
                pos.getX(),
                pos.getY(),
                pos.getZ(),
                context.getClickedFace()
                    .get3DDataValue(),
                (float) (hit.x - pos.getX()),
                (float) (hit.y - pos.getY()),
                (float) (hit.z - pos.getZ())));
    }

    public static InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (stack.isEmpty()) return InteractionResult.PASS;
        if (stack.getItem() instanceof ItemLogic item) return item.onItemUseFirst(stack, context);
        BlockPos pos = context.getClickedPos();
        Vec3 hit = context.getClickLocation();
        return result(
            stack.getItem()
                .onItemUseFirst(
                    stack,
                    context.getPlayer(),
                    context.getLevel(),
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    context.getClickedFace()
                        .get3DDataValue(),
                    (float) (hit.x - pos.getX()),
                    (float) (hit.y - pos.getY()),
                    (float) (hit.z - pos.getZ())));
    }

    public static InteractionResult interactLivingEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target,
        InteractionHand hand) {
        if (stack.isEmpty()) return InteractionResult.PASS;
        if (stack.getItem() instanceof ItemLogic item) return item.interactLivingEntity(stack, player, target, hand);
        return result(stack.interactWithEntity(player, target));
    }

    public static InteractionResultHolder<ItemStack> use(Item item, World level, EntityPlayer player,
        InteractionHand hand) {
        if (item instanceof ItemLogic own) return own.use(level, player, hand);
        ItemStack stack = player.getItemInHand(hand);
        int count = stack.stackSize;
        int damage = stack.getItemDamage();
        ItemStack left = item.onItemRightClick(stack, level, player);
        boolean used = left != stack || left.stackSize != count
            || left.getItemDamage() != damage
            || player.isUsingItem();
        return new InteractionResultHolder<>(result(used), ItemStacks.wrap(left));
    }

    private static InteractionResult result(boolean used) {
        return used ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
}
