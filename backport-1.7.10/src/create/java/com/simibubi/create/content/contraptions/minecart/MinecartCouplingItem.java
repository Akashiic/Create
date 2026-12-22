package com.simibubi.create.content.contraptions.minecart;

import com.simibubi.create.AllAttachmentTypes;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.contraptions.minecart.capability.MinecartController;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.platform.CatnipServices;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforged.bus.api.EventPriority;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.ModernItem;

@EventBusSubscriber
public class MinecartCouplingItem extends ModernItem {

	public MinecartCouplingItem(ItemProperties p_i48487_1_) {
		super(p_i48487_1_);
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void handleInteractionWithMinecart(PlayerInteractEvent.EntityInteract event) {
		Entity interacted = event.getTarget();
		if (!(interacted instanceof EntityMinecart minecart))
			return;
		EntityPlayer player = event.getEntity();
		if (player == null)
			return;
		MinecartController controller =
			minecart.getData(AllAttachmentTypes.MINECART_CONTROLLER);
		if (controller == MinecartController.EMPTY || !controller.isPresent())
			return;

		ItemStack heldItem = player.getItemInHand(event.getHand());
		if (AllItems.MINECART_COUPLING.isIn(heldItem)) {
			if (!onCouplingInteractOnMinecart(event, minecart, player, controller))
				return;
		} else if (AllItems.WRENCH.isIn(heldItem)) {
			if (!onWrenchInteractOnMinecart(event, minecart, player, controller))
				return;
		} else
			return;

		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.SUCCESS);
	}

	protected static boolean onCouplingInteractOnMinecart(PlayerInteractEvent.EntityInteract event,
														  EntityMinecart minecart, EntityPlayer player, MinecartController controller) {
		World world = event.getLevel();
		if (controller.isFullyCoupled()) {
			if (!world.isRemote)
				CouplingHandler.status(player, "two_couplings_max");
			return true;
		}
		if (world != null && world.isRemote)
			CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> cartClicked(player, minecart));
		return true;
	}

	private static boolean onWrenchInteractOnMinecart(EntityInteract event, EntityMinecart minecart, EntityPlayer player,
													  MinecartController controller) {
		int couplings = (controller.isConnectedToCoupling() ? 1 : 0) + (controller.isLeadingCoupling() ? 1 : 0);
		if (couplings == 0)
			return false;
		if (event.getLevel().isRemote)
			return true;

		for (boolean forward : Iterate.trueAndFalse) {
			if (controller.hasContraptionCoupling(forward))
				couplings--;
		}

		CouplingHandler.status(player, "removed");
		controller.decouple();
		if (!player.isCreative())
			player.getInventory()
				.placeItemBackInInventory(ItemStacks.of(AllItems.MINECART_COUPLING.get(), couplings));
		return true;
	}

	@SideOnly(Side.CLIENT)
	private static void cartClicked(EntityPlayer player, EntityMinecart interacted) {
		CouplingHandlerClient.onCartClicked(player, interacted);
	}

}
