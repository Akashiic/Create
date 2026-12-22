package com.akashic.modern.world.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResultHolder;
import com.akashic.modern.world.level.ClipContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;

import cpw.mods.fml.common.eventhandler.Event;

/** Balde cheio de um fluido do port. Quem o liga ao fluido, para os outros mods, é {@code BaseFlowingFluid.linkToForge}. */
public class ModernBucketItem extends ModernItem implements BucketItem {

    private final Fluid content;

    public ModernBucketItem(Fluid content, ItemProperties properties) {
        super(properties);
        this.content = content.getSource();
    }

    @Override
    public final Fluid content() {
        return content;
    }

    @Override
    public final boolean isPlain() {
        return getClass() == ModernBucketItem.class;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(stack);

        // Os mods de proteção de terreno do 1.7.10 vigiam os baldes por este evento.
        FillBucketEvent event = new FillBucketEvent(player, stack, level, hit.toLegacy());
        if (MinecraftForge.EVENT_BUS.post(event)) return InteractionResultHolder.fail(stack);
        if (event.getResult() == Event.Result.ALLOW)
            return InteractionResultHolder.sidedSuccess(emptied(stack, event.result, player), level.isRemote);

        BlockPos pos = hit.getBlockPos();
        BlockPos beside = pos.relative(hit.getDirection());
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(beside, hit.getDirection(), stack))
            return InteractionResultHolder.fail(stack);
        BlockState state = level.getBlockState(pos);
        BlockPos target = BucketItem.canBlockContainFluid(player, level, pos, state, content) ? pos : beside;
        if (!emptyContents(player, level, target, hit, stack)) return InteractionResultHolder.fail(stack);
        checkExtraContent(player, level, stack, target);
        return InteractionResultHolder.sidedSuccess(emptied(stack, new ItemStack(Items.bucket), player), level.isRemote);
    }

    /** No criativo o balde continua cheio. */
    private static ItemStack emptied(ItemStack stack, ItemStack empty, EntityPlayer player) {
        if (player.capabilities.isCreativeMode) return stack;
        stack.shrink(1);
        if (stack.isEmpty()) return empty;
        player.inventory.placeItemBackInInventory(empty);
        return stack;
    }
}
