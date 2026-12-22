package com.akashic.modern.world.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.EtFuturum;
import com.akashic.modern.neoforge.common.ItemAbilities;
import com.akashic.modern.neoforge.common.ToolStates;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.block.LevelEvent;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * O machado raspa a oxidação e a cera dos blocos de cobre do port, e o favo de mel os encera. No jogo moderno isso está
 * nesses itens, que aqui são do 1.7.10, do Et Futurum e de outros mods.
 */
public final class CopperTools {

    private CopperTools() {}

    public static void install() {
        MinecraftForge.EVENT_BUS.register(new CopperTools());
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onUse(PlayerInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack stack = player.getCurrentEquippedItem();
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || event.useItem == Event.Result.DENY
            || stack == null
            || !(event.world.getBlock(event.x, event.y, event.z) instanceof ModernBlock)) return;
        BlockPos pos = new BlockPos(event.x, event.y, event.z);
        Direction side = Direction.from3DDataValue(event.face);
        if (!player.mayUseItemAt(pos.relative(side), side, stack) || !use(event.world, player, stack, pos, side)) return;
        // Cancelar no cliente impediria o clique de chegar ao servidor. Lá só o braço balança.
        if (event.world.isRemote) player.swingItem();
        else event.setCanceled(true);
    }

    private static boolean use(World level, EntityPlayer player, ItemStack stack, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos);
        if (EtFuturum.isWax(stack)) {
            BlockState waxed = HoneycombItem.getWaxed(state)
                .orElse(null);
            if (waxed == null) return false;
            if (level.isRemote) return true;
            level.setBlock(pos, waxed, 11);
            level.levelEvent(null, LevelEvent.PARTICLES_AND_SOUND_WAX_ON, pos, 0);
            if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) player.destroyCurrentEquippedItem();
            return true;
        }
        if (!isAxe(stack)) return false;
        UseOnContext context = new UseOnContext(
            level,
            player,
            InteractionHand.MAIN_HAND,
            stack,
            new BlockHitResult(pos.getCenter(), side, pos, false));
        BlockState next = ToolStates.modified(state, context, ItemAbilities.AXE_SCRAPE, level.isRemote);
        SoundEvent sound = SoundEvents.AXE_SCRAPE;
        int particles = LevelEvent.PARTICLES_SCRAPE;
        if (next == null) {
            next = ToolStates.modified(state, context, ItemAbilities.AXE_WAX_OFF, level.isRemote);
            sound = SoundEvents.AXE_WAX_OFF;
            particles = LevelEvent.PARTICLES_WAX_OFF;
        }
        if (next == null) return false;
        if (level.isRemote) return true;
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1, 1);
        level.levelEvent(null, particles, pos, 0);
        level.setBlock(pos, next, 11);
        stack.damageItem(1, player);
        if (stack.stackSize <= 0) player.destroyCurrentEquippedItem();
        return true;
    }

    private static boolean isAxe(ItemStack stack) {
        return stack.getItem() instanceof ItemAxe || stack.getItem()
            .getToolClasses(stack)
            .contains("axe");
    }
}
