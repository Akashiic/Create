package com.simibubi.create.content.logistics.stockTicker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.equipment.goggles.IHaveHoveringInformation;
import com.simibubi.create.compat.Mods;
import com.simibubi.create.compat.computercraft.AbstractComputerBehaviour;
import com.simibubi.create.compat.computercraft.ComputerCraftProxy;
import com.simibubi.create.content.contraptions.actors.seat.SeatEntity;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.WiFiParticle;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.item.SmartInventory;
import com.simibubi.create.foundation.utility.CreateLang;

import dan200.computercraft.api.peripheral.PeripheralCapability;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.nbt.NBTHelper;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTBase;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.Clearable;
import com.akashic.modern.world.Containers;
import com.akashic.modern.world.MenuProvider;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforge.capabilities.Capabilities;
import com.akashic.modern.neoforge.capabilities.RegisterCapabilitiesEvent;
import com.akashic.modern.neoforge.items.IItemHandler;

public class StockTickerBlockEntity extends StockCheckingBlockEntity implements IHaveHoveringInformation, Clearable {
	public AbstractComputerBehaviour computerBehaviour;

	// EntityPlayer-interface Feature
	protected List<List<BigItemStack>> lastClientsideStockSnapshot;
	protected InventorySummary lastClientsideStockSnapshotAsSummary;
	protected List<BigItemStack> newlyReceivedStockSnapshot;
	protected String previouslyUsedAddress;
	protected int activeLinks;
	protected int ticksSinceLastUpdate;
	protected List<ItemStack> categories;
	protected Map<UUID, List<Integer>> hiddenCategoriesByPlayer;

	// Shop feature
	protected SmartInventory receivedPayments;

	public StockTickerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		previouslyUsedAddress = "";
		receivedPayments = new SmartInventory(27, this, 64, false);
		categories = new ArrayList<>();
		hiddenCategoriesByPlayer = new HashMap<>();
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(
			Capabilities.ItemHandler.BLOCK,
			AllBlockEntityTypes.STOCK_TICKER.get(),
			(be, context) -> be.receivedPayments
		);

		if (Mods.COMPUTERCRAFT.isLoaded()) {
			event.registerBlockEntity(
				PeripheralCapability.get(),
				AllBlockEntityTypes.STOCK_TICKER.get(),
				(be, context) -> be.computerBehaviour.getPeripheralCapability()
			);
		}
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		super.addBehaviours(behaviours);
		behaviours.add(computerBehaviour = ComputerCraftProxy.behaviour(this));
	}

	@Override
	public void onInvalidated() {
		super.onInvalidated();
		computerBehaviour.removePeripheral();
	}

	public void refreshClientStockSnapshot() {
		ticksSinceLastUpdate = 0;
		CatnipServices.NETWORK.sendToServer(new LogisticalStockRequestPacket(worldPosition));
	}

	public IItemHandler getReceivedPaymentsHandler() {
		return receivedPayments;
	}

	public List<List<BigItemStack>> getClientStockSnapshot() {
		return lastClientsideStockSnapshot;
	}

	public InventorySummary getLastClientsideStockSnapshotAsSummary() {
		return lastClientsideStockSnapshotAsSummary;
	}

	public int getTicksSinceLastUpdate() {
		return ticksSinceLastUpdate;
	}

	@Override
	public boolean broadcastPackageRequest(RequestType type, PackageOrderWithCrafts order, IdentifiedInventory ignoredHandler, String address) {
		boolean result = super.broadcastPackageRequest(type, order, ignoredHandler, address);
		previouslyUsedAddress = address;
		notifyUpdate();
		return result;
	}

	@Override
	public InventorySummary getRecentSummary() {
		InventorySummary recentSummary = super.getRecentSummary();
		int contributingLinks = recentSummary.contributingLinks;
		if (activeLinks != contributingLinks && !isRemoved()) {
			activeLinks = contributingLinks;
			sendData();
		}
		return recentSummary;
	}

	@Override
	public void tick() {
		super.tick();
		if (level.isRemote) {
			if (ticksSinceLastUpdate < 100)
				ticksSinceLastUpdate += 1;
			return;
		}
	}

	@Override
	protected void write(NBTTagCompound tag, boolean clientPacket) {
		super.write(tag, clientPacket);
		tag.putString("PreviousAddress", previouslyUsedAddress);
		tag.put("ReceivedPayments", receivedPayments.serializeNBT());
		tag.put("Categories", NBTHelper.writeItemList(categories));
		tag.put("HiddenCategories", NBTHelper.writeCompoundList(hiddenCategoriesByPlayer.entrySet(), e -> {
			NBTTagCompound c = new NBTTagCompound();
			c.putUUID("Id", e.getKey());
			c.putIntArray("Indices", e.getValue());
			return c;
		}));

		if (clientPacket)
			tag.putInt("ActiveLinks", activeLinks);
	}

	@Override
	protected void read(NBTTagCompound tag, boolean clientPacket) {
		super.read(tag, clientPacket);
		previouslyUsedAddress = tag.getString("PreviousAddress");
		receivedPayments.deserializeNBT(tag.getCompound("ReceivedPayments"));
		categories = NBTHelper.readItemList(tag.getList("Categories", NBTBase.TAG_COMPOUND));
		categories.removeIf(stack -> !stack.isEmpty() && !(stack.getItem() instanceof FilterItem));
		hiddenCategoriesByPlayer.clear();

		NBTHelper.iterateCompoundList(tag.getList("HiddenCategories", NBTBase.TAG_COMPOUND),
			c -> hiddenCategoriesByPlayer.put(c.getUUID("Id"), IntStream.of(c.getIntArray("Indices"))
				.boxed()
				.toList()));

		if (clientPacket)
			activeLinks = tag.getInt("ActiveLinks");
	}

	public void receiveStockPacket(List<BigItemStack> stacks, boolean endOfTransmission) {
		if (newlyReceivedStockSnapshot == null)
			newlyReceivedStockSnapshot = new ArrayList<>();
		newlyReceivedStockSnapshot.addAll(stacks);

		if (!endOfTransmission)
			return;

		lastClientsideStockSnapshotAsSummary = new InventorySummary();
		lastClientsideStockSnapshot = new ArrayList<>();

		for (BigItemStack bigStack : newlyReceivedStockSnapshot)
			lastClientsideStockSnapshotAsSummary.add(bigStack);

		for (ItemStack filter : categories) {
			List<BigItemStack> inCategory = new ArrayList<>();
			if (!filter.isEmpty()) {
				FilterItemStack filterItemStack = FilterItemStack.of(filter);
				for (Iterator<BigItemStack> iterator = newlyReceivedStockSnapshot.iterator(); iterator.hasNext(); ) {
					BigItemStack bigStack = iterator.next();
					if (!filterItemStack.test(level, bigStack.stack))
						continue;
					inCategory.add(bigStack);
					iterator.remove();
				}
			}
			lastClientsideStockSnapshot.add(inCategory);
		}

		List<BigItemStack> unsorted = new ArrayList<>(newlyReceivedStockSnapshot);
		lastClientsideStockSnapshot.add(unsorted);
		newlyReceivedStockSnapshot = null;
	}

	public boolean isKeeperPresent() {
		for (int yOffset : Iterate.zeroAndOne) {
			for (Direction side : Iterate.horizontalDirections) {
				BlockPos seatPos = worldPosition.below(yOffset)
					.relative(side);
				for (SeatEntity seatEntity : level.getEntitiesOfClass(SeatEntity.class, new AABB(seatPos)))
					if (seatEntity.isVehicle())
						return true;
				if (yOffset == 0 && AllBlockEntityTypes.HEATER.is(level.getBlockEntity(seatPos)))
					return true;
			}
		}
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean addToTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		if (receivedPayments.isEmpty())
			return false;
		if (!behaviour.mayAdministrate(Minecraft.getMinecraft().thePlayer))
			return false;

		CreateLang.translate("stock_ticker.contains_payments")
			.style(EnumChatFormatting.WHITE)
			.forGoggles(tooltip);

		InventorySummary summary = new InventorySummary();
		for (int i = 0; i < receivedPayments.getSlots(); i++)
			summary.add(receivedPayments.getStackInSlot(i));
		for (BigItemStack entry : summary.getStacksByCount())
			CreateLang.builder()
				.text(Component.translatable(entry.stack.getDescriptionId())
					.getString() + " x" + entry.count)
				.style(EnumChatFormatting.GREEN)
				.forGoggles(tooltip);

		CreateLang.translate("stock_ticker.click_to_retrieve")
			.style(EnumChatFormatting.GRAY)
			.forGoggles(tooltip);
		return true;
	}

	@Override
	public void clearContent() {
		categories.clear();
		receivedPayments.clearContent();
	}

	@Override
	public void destroy() {
		ItemHelper.dropContents(level, worldPosition, receivedPayments);
		for (ItemStack filter : categories)
			if (!filter.isEmpty() && filter.getItem() instanceof FilterItem)
				Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
					filter);
		super.destroy();
	}

	public void playEffect() {
		AllSoundEvents.STOCK_LINK.playAt(level, worldPosition, 1.0f, 1.0f, false);
		Vec3 vec3 = Vec3.atCenterOf(worldPosition);
		level.addParticle(new WiFiParticle.Data(), vec3.x, vec3.y, vec3.z, 1, 1, 1);
	}

	public class CategoryMenuProvider implements MenuProvider {
		@Override
		public Container createMenu(int pContainerId, InventoryPlayer pPlayerInventory, EntityPlayer pPlayer) {
			return StockKeeperCategoryMenu.create(pContainerId, pPlayerInventory, StockTickerBlockEntity.this);
		}

		@Override
		public Component getDisplayName() {
			return Component.empty();
		}
	}

	public class RequestMenuProvider implements MenuProvider {
		@Override
		public Container createMenu(int pContainerId, InventoryPlayer pPlayerInventory, EntityPlayer pPlayer) {
			return StockKeeperRequestMenu.create(pContainerId, pPlayerInventory, StockTickerBlockEntity.this);
		}

		@Override
		public Component getDisplayName() {
			return Component.empty();
		}
	}
}
