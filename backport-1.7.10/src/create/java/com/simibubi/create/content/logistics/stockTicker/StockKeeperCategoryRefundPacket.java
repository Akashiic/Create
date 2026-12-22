package com.simibubi.create.content.logistics.stockTicker;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

public class StockKeeperCategoryRefundPacket extends BlockEntityConfigurationPacket<StockTickerBlockEntity> {
	public static final StreamCodec<RegistryFriendlyByteBuf, StockKeeperCategoryRefundPacket> STREAM_CODEC = StreamCodec.composite(
	    BlockPos.STREAM_CODEC, p -> p.pos,
	    ItemStack.STREAM_CODEC, p -> p.filter,
	    StockKeeperCategoryRefundPacket::new
	);

	private final ItemStack filter;

	public StockKeeperCategoryRefundPacket(BlockPos pos, ItemStack filter) {
		super(pos);
		this.filter = filter;
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.REFUND_STOCK_KEEPER_CATEGORY;
	}

	@Override
	protected void applySettings(EntityPlayerMP player, StockTickerBlockEntity be) {
		if (!filter.isEmpty() && filter.getItem() instanceof FilterItem)
			player.getInventory()
				.placeItemBackInInventory(filter);
	}

}
