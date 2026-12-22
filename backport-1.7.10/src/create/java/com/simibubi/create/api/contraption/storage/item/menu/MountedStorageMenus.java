package com.simibubi.create.api.contraption.storage.item.menu;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.akashic.modern.network.chat.Component;
import net.minecraft.inventory.IInventory;
import com.akashic.modern.world.MenuProvider;
import com.akashic.modern.world.SimpleMenuProvider;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.inventory.ChestMenu;
import com.akashic.modern.world.inventory.DispenserMenu;
import com.akashic.modern.world.inventory.MenuConstructor;
import com.akashic.modern.world.inventory.MenuType;

import com.akashic.modern.neoforge.items.IItemHandlerModifiable;

/**
 * Methods for creating generic menus usable by mounted storages.
 */
public class MountedStorageMenus {
	public static final List<MenuType<?>> GENERIC_CHEST_MENUS = List.of(
		MenuType.GENERIC_9x1, MenuType.GENERIC_9x2, MenuType.GENERIC_9x3,
		MenuType.GENERIC_9x4, MenuType.GENERIC_9x5, MenuType.GENERIC_9x6
	);

	@Nullable
	public static MenuProvider createGeneric(Component menuName, IItemHandlerModifiable handler,
											 Predicate<EntityPlayer> stillValid, Consumer<EntityPlayer> onClose) {
		int rows = handler.getSlots() / 9;
		if (rows < 1 || rows > 6)
			return null;

		// make sure rows are full
		if (handler.getSlots() % 9 != 0)
			return null;

		MenuType<?> type = GENERIC_CHEST_MENUS.get(rows - 1);
		IInventory wrapper = new StorageInteractionWrapper(handler, stillValid, onClose);
		MenuConstructor constructor = (id, inv, player) -> new ChestMenu(type, id, inv, wrapper, rows);
		return new SimpleMenuProvider(constructor, menuName);
	}

	@Nullable
	public static MenuProvider createGeneric9x9(Component name, IItemHandlerModifiable handler,
												Predicate<EntityPlayer> stillValid, Consumer<EntityPlayer> onClose) {
		if (handler.getSlots() != 9)
			return null;

		IInventory wrapper = new StorageInteractionWrapper(handler, stillValid, onClose);
		MenuConstructor constructor = (id, inv, player) -> new DispenserMenu(id, inv, wrapper);
		return new SimpleMenuProvider(constructor, name);
	}
}
