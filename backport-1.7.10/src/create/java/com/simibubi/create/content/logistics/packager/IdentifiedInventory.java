package com.simibubi.create.content.logistics.packager;

import javax.annotation.Nullable;

import com.simibubi.create.api.packager.InventoryIdentifier;

import com.akashic.modern.neoforge.items.IItemHandler;

/**
 * An item inventory, possibly with an associated InventoryIdentifier.
 */
public record IdentifiedInventory(@Nullable InventoryIdentifier identifier, IItemHandler handler) {
}
