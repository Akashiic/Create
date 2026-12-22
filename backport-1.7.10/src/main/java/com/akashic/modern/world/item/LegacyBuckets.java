package com.akashic.modern.world.item;

import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.FillBucketEvent;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.dispenser.BlockSource;
import com.akashic.modern.core.dispenser.DefaultDispenseItemBehavior;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.level.ClipContext;
import com.akashic.modern.world.level.block.BucketPickup;
import com.akashic.modern.world.level.block.DispenserBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Ensina os baldes do 1.7.10 a tirar e pôr fluido nos blocos do port, na mão e no ejetor. Fora desses blocos eles
 * continuam fazendo o que sempre fizeram.
 */
public final class LegacyBuckets {

    private LegacyBuckets() {}

    public static void install() {
        MinecraftForge.EVENT_BUS.register(new LegacyBuckets());
        dispenseEmpty();
        dispenseFilled(Items.water_bucket);
        dispenseFilled(Items.lava_bucket);
    }

    // Na mão

    @SubscribeEvent
    public void onUse(FillBucketEvent event) {
        if (event.getResult() != Event.Result.DEFAULT || !(event.current.getItem() instanceof BucketItem bucket)
            || bucket instanceof ModernItem) return;
        ItemStack result = event.current.getItem() == Items.bucket ? fill(event.world, event.entityPlayer, event.current)
            : empty(event.world, event.entityPlayer, event.current, bucket);
        if (result.isEmpty()) return;
        event.result = result;
        event.setResult(Event.Result.ALLOW);
    }

    /** @return o balde cheio, ou a pilha vazia se a mira não está num bloco do port que tenha o que tirar */
    private static ItemStack fill(World level, EntityPlayer player, ItemStack stack) {
        BlockHitResult hit = ModernItem.getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (!mayUse(level, player, stack, hit)) return ItemStacks.EMPTY;
        BlockState state = level.getBlockState(hit.getBlockPos());
        if (!isPickup(state)) return ItemStacks.EMPTY;
        BucketPickup pickup = (BucketPickup) state.getBlock();
        ItemStack filled = pickup.pickupBlock(player, level, hit.getBlockPos(), state);
        if (!filled.isEmpty()) pickup.getPickupSound(state)
            .ifPresent(sound -> level.playSound(player, player, sound, SoundSource.PLAYERS, 1, 1));
        return filled;
    }

    /** @return o balde vazio, ou a pilha vazia se a mira não está num bloco do port que guarde este fluido */
    private static ItemStack empty(World level, EntityPlayer player, ItemStack stack, BucketItem bucket) {
        BlockHitResult hit = ModernItem.getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (bucket.content() == Fluids.EMPTY || !mayUse(level, player, stack, hit)) return ItemStacks.EMPTY;
        BlockPos pos = hit.getBlockPos();
        if (!contains(level, player, pos, bucket)) pos = pos.relative(hit.getDirection());
        if (!contains(level, player, pos, bucket) || !bucket.emptyContents(player, level, pos, null, stack))
            return ItemStacks.EMPTY;
        bucket.checkExtraContent(player, level, stack, pos);
        return new ItemStack(Items.bucket);
    }

    private static boolean mayUse(World level, EntityPlayer player, ItemStack stack, BlockHitResult hit) {
        return hit.getType() == HitResult.Type.BLOCK && level.mayInteract(player, hit.getBlockPos())
            && player.mayUseItemAt(
                hit.getBlockPos()
                    .relative(hit.getDirection()),
                hit.getDirection(),
                stack);
    }

    private static boolean isPickup(BlockState state) {
        return state.getBlock() instanceof ModernBlock && state.getBlock() instanceof BucketPickup;
    }

    private static boolean contains(World level, EntityPlayer player, BlockPos pos, BucketItem bucket) {
        return BucketItem.canBlockContainFluid(player, level, pos, level.getBlockState(pos), bucket.content());
    }

    // No ejetor

    private static BlockPos target(BlockSource source) {
        return source.pos()
            .relative(
                source.state()
                    .getValue(DispenserBlock.FACING));
    }

    private static void dispenseEmpty() {
        IBehaviorDispenseItem game = DispenserBlock.getBehavior(Items.bucket);
        IBehaviorDispenseItem fill = new DefaultDispenseItemBehavior() {

            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                BlockPos pos = target(source);
                BlockState state = source.level()
                    .getBlockState(pos);
                ItemStack filled = ((BucketPickup) state.getBlock()).pickupBlock(null, source.level(), pos, state);
                if (filled.isEmpty()) return super.execute(source, stack);
                stack.shrink(1);
                if (stack.isEmpty()) return filled;
                if (!(source.blockEntity() instanceof TileEntityDispenser dispenser) || dispenser.func_146019_a(filled) < 0)
                    super.execute(source, filled);
                return stack;
            }
        };
        DispenserBlock.registerBehavior(Items.bucket, (source, stack) -> {
            BlockSource at = BlockSource.of(source);
            return (isPickup(
                at.level()
                    .getBlockState(target(at))) ? fill : game).dispense(at, stack);
        });
    }

    private static void dispenseFilled(Item item) {
        IBehaviorDispenseItem game = DispenserBlock.getBehavior(item);
        IBehaviorDispenseItem empty = new DefaultDispenseItemBehavior() {

            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                return ((BucketItem) stack.getItem()).emptyContents(null, source.level(), target(source), null, stack)
                    ? new ItemStack(Items.bucket)
                    : super.execute(source, stack);
            }
        };
        DispenserBlock.registerBehavior(item, (source, stack) -> {
            BlockSource at = BlockSource.of(source);
            return (contains(at.level(), null, target(at), (BucketItem) stack.getItem()) ? empty : game).dispense(at, stack);
        });
    }
}
