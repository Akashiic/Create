package com.simibubi.create.content.fluids;

import com.simibubi.create.Create;

import net.createmod.catnip.registry.RegisteredObjectsHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.tags.FluidTags;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.BottleItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.level.ClipContext;
import net.minecraft.world.World;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;

@EventBusSubscriber
public class FluidBottleItemHook extends ModernItem {

	private FluidBottleItemHook(ItemProperties p) {
		super(p);
	}

	@SubscribeEvent
	public static void preventWaterBottlesFromCreatesFluids(PlayerInteractEvent.RightClickItem event) {
		ItemStack itemStack = event.getItemStack();
		if (itemStack.isEmpty())
			return;
		if (!(itemStack.getItem() instanceof BottleItem))
			return;

		World world = event.getLevel();
		EntityPlayer player = event.getEntity();
		HitResult raytraceresult = getPlayerPOVHitResult(world, player, ClipContext.Fluid.SOURCE_ONLY);
		if (raytraceresult.getType() != HitResult.Type.BLOCK)
			return;
		BlockPos blockpos = ((BlockHitResult) raytraceresult).getBlockPos();
		if (!world.mayInteract(player, blockpos))
			return;

		FluidState fluidState = world.getFluidState(blockpos);
		if (fluidState.is(FluidTags.WATER) && RegisteredObjectsHelper.getKeyOrThrow(fluidState.getType())
			.getNamespace()
			.equals(Create.ID)) {
			event.setCancellationResult(InteractionResult.PASS);
			event.setCanceled(true);
			return;
		}

		return;
	}

}
