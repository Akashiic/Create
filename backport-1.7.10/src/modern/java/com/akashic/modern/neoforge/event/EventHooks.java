package com.akashic.modern.neoforge.event;

import com.akashic.modern.world.entity.Pose;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.neoforge.event.entity.EntityEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforge.common.util.BlockSnapshot;
import com.akashic.modern.neoforge.event.entity.EntityTeleportEvent;
import com.akashic.modern.neoforge.event.level.BlockEvent;
import com.akashic.modern.world.InteractionHand;

import cpw.mods.fml.common.FMLCommonHandler;

/** Avisos que o jogo dá aos mods, para quem imita uma ação dele. */
public final class EventHooks {

    private EventHooks() {}

    /** @return se alguém impediu; o bloco já está no mundo, e quem chamou é que o desfaz */
    public static boolean onBlockPlace(@Nullable Entity entity, BlockSnapshot blockSnapshot, Direction direction) {
        World level = blockSnapshot.getLevel();
        BlockPos against = blockSnapshot.getPos()
            .relative(direction.getOpposite());
        return NeoForge.EVENT_BUS
            .post(new BlockEvent.EntityPlaceEvent(blockSnapshot, level.getBlockState(against), entity))
            .isCanceled();
    }

    public static void onPlayerDestroyItem(EntityPlayer player, ItemStack stack, @Nullable InteractionHand hand) {
        ForgeEventFactory.onPlayerDestroyItem(player, stack);
    }

    public static void firePlayerCraftingEvent(EntityPlayer player, ItemStack crafted, IInventory craftMatrix) {
        FMLCommonHandler.instance()
            .firePlayerCraftingEvent(player, crafted, craftMatrix);
    }

    public static EntityTeleportEvent.ChorusFruit onChorusFruitTeleport(EntityLivingBase entity, double targetX,
        double targetY, double targetZ) {
        return NeoForge.EVENT_BUS.post(new EntityTeleportEvent.ChorusFruit(entity, targetX, targetY, targetZ));
    }

    /** Pergunta aos ouvintes que tamanho a entidade deve ter. */
    public static EntityDimensions getEntitySizeForge(Entity entity, Pose pose, EntityDimensions old,
        EntityDimensions size) {
        return NeoForge.EVENT_BUS.post(new EntityEvent.Size(entity, pose, old == null ? size : old, size))
            .getNewSize();
    }
}
