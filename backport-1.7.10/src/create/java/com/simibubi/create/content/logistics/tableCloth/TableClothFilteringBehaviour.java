package com.simibubi.create.content.logistics.tableCloth;

import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import com.akashic.modern.core.Direction;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.BlockHitResult;

public class TableClothFilteringBehaviour extends FilteringBehaviour {

	public TableClothFilteringBehaviour(TableClothBlockEntity be) {
		super(be, new TableClothFilterSlot(be));
		withPredicate(is -> !(is.getItem() instanceof FilterItem) && !(is.getItem() instanceof ShoppingListItem));
		count = 1;
	}

	@Override
	public void onShortInteract(EntityPlayer player, InteractionHand hand, Direction side, BlockHitResult hitResult) {
		super.onShortInteract(player, hand, side, hitResult);
	}

	@Override
	public float getRenderDistance() {
		return 32;
	}

	private TableClothBlockEntity dbe() {
		return (TableClothBlockEntity) blockEntity;
	}

	@Override
	public boolean mayInteract(EntityPlayer player) {
		return dbe().owner == null || player.getUUID()
			.equals(dbe().owner);
	}

	@Override
	public boolean isSafeNBT() {
		return false;
	}

	@Override
	public MutableComponent getLabel() {
		return CreateLang.translateDirect("table_cloth.price_per_order");
	}

	public boolean isCountVisible() {
		return !filter.isEmpty();
	}

	@Override
	public boolean setFilter(ItemStack stack) {
		int before = count;
		boolean result = super.setFilter(stack);
		count = before;
		return result;
	}

	@Override
	public void setValueSettings(EntityPlayer player, ValueSettings settings, boolean ctrlDown) {
		if (getValueSettings().equals(settings))
			return;
		count = Math.max(1, settings.value());
		blockEntity.setChanged();
		blockEntity.sendData();
		playFeedbackSound(this);
	}

	@Override
	public ValueSettingsBoard createBoard(EntityPlayer player, BlockHitResult hitResult) {
		return new ValueSettingsBoard(getLabel(), 100, 10, CreateLang.translatedOptions("table_cloth", "amount"),
			new ValueSettingsFormatter(this::formatValue));
	}

	public MutableComponent formatValue(ValueSettings value) {
		return Component.literal(String.valueOf(Math.max(1, value.value())));
	}

	@Override
	public MutableComponent getCountLabelForValueBox() {
		return Component.literal(isCountVisible() ? String.valueOf(count) : "");
	}

	@Override
	public boolean isActive() {
		return dbe().isShop();
	}

}
