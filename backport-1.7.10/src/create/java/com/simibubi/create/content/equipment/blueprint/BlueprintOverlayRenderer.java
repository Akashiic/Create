package com.simibubi.create.content.equipment.blueprint;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.akashic.modern.blaze3d.systems.RenderSystem;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.blueprint.BlueprintEntity.BlueprintCraftingInventory;
import com.simibubi.create.content.equipment.blueprint.BlueprintEntity.BlueprintSection;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.tableCloth.BlueprintOverlayShopContext;
import com.simibubi.create.content.logistics.tableCloth.ShoppingListItem.ShoppingList;
import com.simibubi.create.content.logistics.tableCloth.TableClothBlockEntity;
import com.simibubi.create.content.trains.track.TrackPlacement.PlacementInfo;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.LayeredDraw;
import com.akashic.modern.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import com.akashic.modern.network.chat.Component;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.inventory.CraftingContainer;
import net.minecraft.item.Item;
import com.akashic.modern.world.item.ItemLogic.TooltipContext;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.TooltipFlag;
import com.akashic.modern.world.item.crafting.CraftingRecipe;
import com.akashic.modern.world.item.crafting.RecipeHolder;
import com.akashic.modern.world.item.crafting.RecipeType;
import com.akashic.modern.world.level.GameType;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.HitResult.Type;

import com.akashic.modern.neoforge.items.ItemHandlerHelper;
import com.akashic.modern.neoforge.items.ItemStackHandler;
import com.akashic.modern.world.item.ItemStacks;

// TODO - Split up into specific overlays
public class BlueprintOverlayRenderer {

	public static final LayeredDraw.Layer OVERLAY = BlueprintOverlayRenderer::renderOverlay;

	static boolean active;
	static boolean empty;
	static boolean noOutput;
	static boolean lastSneakState;
	static BlueprintSection lastTargetedSection;
	static BlueprintOverlayShopContext shopContext;

	static Map<ItemStack, ItemStack[]> cachedRenderedFilters = new IdentityHashMap<>();
	static List<Pair<ItemStack, Boolean>> ingredients = new ArrayList<>();
	static List<ItemStack> results = new ArrayList<>();
	static boolean resultCraftable = false;

	public static void tick() {
		Minecraft mc = Minecraft.getMinecraft();

		BlueprintSection last = lastTargetedSection;
		lastTargetedSection = null;
		active = false;
		noOutput = false;
		shopContext = null;

		if (mc.playerController.getPlayerMode() == GameType.SPECTATOR)
			return;

		HitResult mouseOver = mc.getHitResult();
		if (mouseOver == null)
			return;
		if (mouseOver.getType() != Type.ENTITY)
			return;

		EntityHitResult entityRay = (EntityHitResult) mouseOver;
		if (!(entityRay.getEntity() instanceof BlueprintEntity blueprintEntity))
			return;

		BlueprintSection sectionAt = blueprintEntity.getSectionAt(entityRay.getLocation()
			.subtract(blueprintEntity.position()));

		lastTargetedSection = last;
		active = true;

		boolean sneak = mc.thePlayer.isShiftKeyDown();
		if (sectionAt != lastTargetedSection || AnimationTickHolder.getTicks() % 10 == 0 || lastSneakState != sneak)
			rebuild(sectionAt, sneak);

		lastTargetedSection = sectionAt;
		lastSneakState = sneak;
	}

	public static void displayTrackRequirements(PlacementInfo info, ItemStack pavementItem) {
		if (active)
			return;
		prepareCustomOverlay();

		int tracks = info.requiredTracks;
		while (tracks > 0) {
			ingredients.add(
				Pair.of(ItemStacks.of(info.trackMaterial.getBlock(), Math.min(64, tracks)), info.hasRequiredTracks));
			tracks -= 64;
		}

		int pavement = info.requiredPavement;
		while (pavement > 0) {
			ingredients.add(Pair.of(pavementItem.copyWithCount(Math.min(64, pavement)),
				info.hasRequiredPavement));
			pavement -= 64;
		}
	}

	public static void displayChainRequirements(Item chainItem, int count, boolean fulfilled) {
		if (active)
			return;
		prepareCustomOverlay();

		int chains = count;
		while (chains > 0) {
			ingredients.add(Pair.of(ItemStacks.of(chainItem, Math.min(64, chains)), fulfilled));
			chains -= 64;
		}
	}

	public static void displayClothShop(TableClothBlockEntity dce, int alreadyPurchased, ShoppingList list) {
		if (active)
			return;
		prepareCustomOverlay();
		noOutput = false;

		shopContext = new BlueprintOverlayShopContext(false, dce.getStockLevelForTrade(list), alreadyPurchased);

		ingredients.add(Pair.of(dce.getPaymentItem()
				.copyWithCount(dce.getPaymentAmount()),
			!dce.getPaymentItem()
				.isEmpty() && shopContext.stockLevel() > shopContext.purchases()));
		for (BigItemStack entry : dce.requestData.encodedRequest().stacks())
			results.add(entry.stack.copyWithCount(entry.count));
	}

	public static void displayShoppingList(Couple<InventorySummary> bakedList) {
		if (active || bakedList == null)
			return;
		Minecraft mc = Minecraft.getMinecraft();
		prepareCustomOverlay();
		noOutput = false;

		shopContext = new BlueprintOverlayShopContext(true, 1, 0);

		for (BigItemStack entry : bakedList.getSecond()
			.getStacksByCount()) {
			ingredients.add(Pair.of(entry.stack.copyWithCount(entry.count), canAfford(mc.thePlayer, entry)));
		}

		for (BigItemStack entry : bakedList.getFirst()
			.getStacksByCount())
			results.add(entry.stack.copyWithCount(entry.count));
	}

	private static boolean canAfford(EntityPlayer player, BigItemStack entry) {
		int itemsPresent = 0;
		for (int i = 0; i < player.getInventory().items.size(); i++) {
			ItemStack item = player.getInventory()
				.getItem(i);
			if (item.isEmpty() || !ItemStacks.isSameItemSameComponents(item, entry.stack))
				continue;
			itemsPresent += item.getCount();
		}
		return itemsPresent >= entry.count;
	}

	private static void prepareCustomOverlay() {
		active = true;
		empty = false;
		noOutput = true;
		ingredients.clear();
		results.clear();
		shopContext = null;
	}

	public static void rebuild(BlueprintSection sectionAt, boolean sneak) {
		cachedRenderedFilters.clear();
		ItemStackHandler items = sectionAt.getItems();
		boolean empty = true;
		for (int i = 0; i < 9; i++) {
			if (!items.getStackInSlot(i)
				.isEmpty()) {
				empty = false;
				break;
			}
		}

		BlueprintOverlayRenderer.empty = empty;
		BlueprintOverlayRenderer.results.clear();

		if (empty)
			return;

		boolean firstPass = true;
		boolean success = true;
		Minecraft mc = Minecraft.getMinecraft();
		ItemStackHandler playerInv = new ItemStackHandler(mc.thePlayer.getInventory()
			.getContainerSize());
		for (int i = 0; i < playerInv.getSlots(); i++)
			playerInv.setStackInSlot(i, mc.thePlayer.getInventory()
				.getItem(i)
				.copy());

		int amountCrafted = 0;
		Optional<RecipeHolder<CraftingRecipe>> recipe = Optional.empty();
		Map<Integer, ItemStack> craftingGrid = new HashMap<>();
		ingredients.clear();
		ItemStackHandler missingItems = new ItemStackHandler(64);
		ItemStackHandler availableItems = new ItemStackHandler(64);
		List<ItemStack> newlyAdded = new ArrayList<>();
		List<ItemStack> newlyMissing = new ArrayList<>();
		boolean invalid = false;

		do {
			craftingGrid.clear();
			newlyAdded.clear();
			newlyMissing.clear();

			Search:
			for (int i = 0; i < 9; i++) {
				FilterItemStack requestedItem = FilterItemStack.of(items.getStackInSlot(i));
				if (requestedItem.isEmpty()) {
					craftingGrid.put(i, ItemStacks.EMPTY);
					continue;
				}

				for (int slot = 0; slot < playerInv.getSlots(); slot++) {
					if (!requestedItem.test(mc.theWorld, playerInv.getStackInSlot(slot)))
						continue;
					ItemStack currentItem = playerInv.extractItem(slot, 1, false);
					craftingGrid.put(i, currentItem);
					newlyAdded.add(currentItem);
					continue Search;
				}

				success = false;
				newlyMissing.add(requestedItem.item());
			}

			if (success) {
				CraftingContainer craftingInventory = new BlueprintCraftingInventory(craftingGrid);
				if (!recipe.isPresent())
					recipe = mc.theWorld.getRecipeManager()
						.getRecipeFor(RecipeType.CRAFTING, craftingInventory.asCraftInput(), mc.theWorld);
				ItemStack resultFromRecipe = recipe.filter(r -> r.value().matches(craftingInventory.asCraftInput(), mc.theWorld))
					.map(r -> r.value().assemble(craftingInventory.asCraftInput(), mc.theWorld.registryAccess()))
					.orElse(ItemStacks.EMPTY);

				if (resultFromRecipe.isEmpty()) {
					if (!recipe.isPresent())
						invalid = true;
					success = false;
				} else if (resultFromRecipe.getCount() + amountCrafted > 64) {
					success = false;
				} else {
					amountCrafted += resultFromRecipe.getCount();
					if (results.isEmpty())
						results.add(resultFromRecipe.copy());
					else
						results.get(0)
							.grow(resultFromRecipe.getCount());
					resultCraftable = true;
					firstPass = false;
				}
			}

			if (success || firstPass) {
				newlyAdded.forEach(s -> ItemHandlerHelper.insertItemStacked(availableItems, s, false));
				newlyMissing.forEach(s -> ItemHandlerHelper.insertItemStacked(missingItems, s, false));
			}

			if (!success) {
				if (firstPass) {
					results.clear();
					if (!invalid)
						results.add(items.getStackInSlot(9));
					resultCraftable = false;
				}
				break;
			}

			if (!sneak)
				break;

		} while (success);

		for (int i = 0; i < 9; i++) {
			ItemStack available = availableItems.getStackInSlot(i);
			if (available.isEmpty())
				continue;
			ingredients.add(Pair.of(available, true));
		}
		for (int i = 0; i < 9; i++) {
			ItemStack missing = missingItems.getStackInSlot(i);
			if (missing.isEmpty())
				continue;
			ingredients.add(Pair.of(missing, false));
		}
	}

	public static void renderOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.gameSettings.hideGui || mc.currentScreen != null)
			return;

		if (!active || empty)
			return;

		boolean invalidShop = shopContext != null && (ingredients.isEmpty() || ingredients.get(0)
			.getFirst()
			.isEmpty() || shopContext.stockLevel() == 0);

		int w = 21 * ingredients.size();

		if (!noOutput) {
			w += 21 * results.size();
			w += 30;
		}

		int x = (guiGraphics.guiWidth() - w) / 2;
		int y = guiGraphics.guiHeight() - 100;

		if (shopContext != null) {
			TooltipRenderUtil.renderTooltipBackground(guiGraphics, x - 2, y + 1, w + 4, 19, 0, 0x55_000000, 0x55_000000, 0,
				0);

			AllGuiTextures.TRADE_OVERLAY.render(guiGraphics, guiGraphics.guiWidth() / 2 - 48, y - 19);
			if (shopContext.purchases() > 0) {
				guiGraphics.renderItem(AllItems.SHOPPING_LIST.asStack(), guiGraphics.guiWidth() / 2 + 20, y - 20);
				guiGraphics.drawString(mc.fontRenderer, Component.literal("x" + shopContext.purchases()), guiGraphics.guiWidth() / 2 + 20 + 16,
					y - 20 + 4, 0xff_eeeeee, true);
			}
		}

		// Ingredients
		for (Pair<ItemStack, Boolean> pair : ingredients) {
			RenderSystem.enableBlend();
			(pair.getSecond() ? AllGuiTextures.HOTSLOT_ACTIVE : AllGuiTextures.HOTSLOT).render(guiGraphics, x, y);
			ItemStack itemStack = pair.getFirst();
			String count = shopContext != null && !shopContext.checkout() || pair.getSecond() ? null
				: EnumChatFormatting.GOLD.toString() + itemStack.getCount();
			drawItemStack(guiGraphics, mc, x, y, itemStack, count);
			x += 21;
		}

		if (noOutput)
			return;

		// Arrow
		x += 5;
		RenderSystem.enableBlend();
		if (invalidShop)
			AllGuiTextures.HOTSLOT_ARROW_BAD.render(guiGraphics, x, y + 4);
		else
			AllGuiTextures.HOTSLOT_ARROW.render(guiGraphics, x, y + 4);
		x += 25;

		// Outputs
		if (results.isEmpty()) {
			AllGuiTextures.HOTSLOT.render(guiGraphics, x, y);
			GuiGameElement.of(Items.BARRIER)
				.at(x + 3, y + 3)
				.render(guiGraphics);
		} else {
			for (ItemStack result : results) {
				AllGuiTextures slot = resultCraftable ? AllGuiTextures.HOTSLOT_SUPER_ACTIVE : AllGuiTextures.HOTSLOT;
				if (!invalidShop && shopContext != null && shopContext.stockLevel() > shopContext.purchases())
					slot = AllGuiTextures.HOTSLOT_ACTIVE;
				slot.render(guiGraphics, resultCraftable ? x - 1 : x, resultCraftable ? y - 1 : y);
				drawItemStack(guiGraphics, mc, x, y, result, null);
				x += 21;
			}
		}

		if (shopContext != null && !shopContext.checkout()) {
			int cycle = 0;
			for (boolean count : Iterate.trueAndFalse)
				for (int i = 0; i < results.size(); i++) {
					ItemStack result = results.get(i);
					List<Component> tooltipLines = result.getTooltipLines(TooltipContext.of(mc.theWorld), mc.thePlayer, TooltipFlag.NORMAL);
					if (tooltipLines.size() <= 1)
						continue;
					if (count) {
						cycle++;
						continue;
					}
					if ((mc.gui.getGuiTicks() / 40) % cycle != i)
						continue;
					guiGraphics.renderComponentTooltip(mc.gui.getFont(), tooltipLines, mc.getWindow()
							.getGuiScaledWidth(),
						mc.getWindow()
							.getGuiScaledHeight());
				}
		}

		RenderSystem.disableBlend();
	}

	public static void drawItemStack(GuiGraphics graphics, Minecraft mc, int x, int y, ItemStack itemStack,
									 String count) {
		if (itemStack.getItem() instanceof FilterItem) {
			int step = AnimationTickHolder.getTicks(mc.theWorld) / 10;
			ItemStack[] itemsMatchingFilter = getItemsMatchingFilter(itemStack);
			if (itemsMatchingFilter.length > 0)
				itemStack = itemsMatchingFilter[step % itemsMatchingFilter.length];
		}

		GuiGameElement.of(itemStack)
			.at(x + 3, y + 3)
			.render(graphics);
		graphics.renderItemDecorations(mc.fontRenderer, itemStack, x + 3, y + 3, count);
	}

	private static ItemStack[] getItemsMatchingFilter(ItemStack filter) {
		return cachedRenderedFilters.computeIfAbsent(filter, itemStack -> {
			if (itemStack.getItem() instanceof FilterItem filterItem) {
				return filterItem.getFilterItems(itemStack);
			}

			return new ItemStack[0];
		});
	}

}
