package com.simibubi.create.content.logistics.tableCloth;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.blueprint.BlueprintOverlayRenderer;
import com.simibubi.create.content.logistics.stockTicker.StockTickerBlockEntity;
import com.simibubi.create.content.logistics.stockTicker.StockTickerInteractionHandler;
import com.simibubi.create.content.logistics.tableCloth.ShoppingListItem.ShoppingList;

import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.level.GameType;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.HitResult.Type;

public class TableClothOverlayRenderer {

	public static void tick() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.playerController.getPlayerMode() == GameType.SPECTATOR)
			return;
		HitResult mouseOver = mc.getHitResult();
		if (mouseOver == null)
			return;

		ItemStack heldItem = mc.thePlayer.getMainHandItem();

		if (mouseOver.getType() != Type.ENTITY) {
			if (!(mouseOver instanceof BlockHitResult bhr))
				return;
			if (!(mc.theWorld.getBlockEntity(bhr.getBlockPos()) instanceof TableClothBlockEntity dcbe))
				return;
			if (!dcbe.isShop())
				return;
			if (AllBlocks.CLIPBOARD.isIn(heldItem))
				return;
			if (dcbe.targetsPriceTag(mc.thePlayer, bhr))
				return;

			int alreadyPurchased = 0;
			ShoppingList list = ShoppingListItem.getList(heldItem);
			if (list != null)
				alreadyPurchased = list.getPurchases(dcbe.getBlockPos());

			BlueprintOverlayRenderer.displayClothShop(dcbe, alreadyPurchased, list);
			return;
		}

		EntityHitResult entityRay = (EntityHitResult) mouseOver;
		if (!AllItems.SHOPPING_LIST.isIn(heldItem))
			return;

		ShoppingList list = ShoppingListItem.getList(heldItem);
		BlockPos stockTickerPosition = StockTickerInteractionHandler.getStockTickerPosition(entityRay.getEntity());

		if (list == null || stockTickerPosition == null)
			return;
		if (!(mc.theWorld.getBlockEntity(stockTickerPosition) instanceof StockTickerBlockEntity tickerBE))
			return;
		if (!tickerBE.behaviour.freqId.equals(list.shopNetwork()))
			return;

		BlueprintOverlayRenderer.displayShoppingList(list.bakeEntries(mc.theWorld, null));
		return;

	}

}
