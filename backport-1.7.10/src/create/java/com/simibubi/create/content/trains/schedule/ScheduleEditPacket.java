package com.simibubi.create.content.trains.schedule;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ServerboundPacketPayload;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

public record ScheduleEditPacket(Schedule schedule) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, ScheduleEditPacket> STREAM_CODEC = Schedule.STREAM_CODEC.map(
			ScheduleEditPacket::new, ScheduleEditPacket::schedule
	);

	@Override
	public void handle(EntityPlayerMP sender) {
		ItemStack mainHandItem = sender.getMainHandItem();
		if (!AllItems.SCHEDULE.isIn(mainHandItem))
			return;

		if (schedule.entries.isEmpty()) {
			mainHandItem.remove(AllDataComponents.TRAIN_SCHEDULE);
		} else
			mainHandItem.set(AllDataComponents.TRAIN_SCHEDULE, schedule.write());

		sender.getCooldowns()
				.addCooldown(mainHandItem.getItem(), 5);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_SCHEDULE;
	}
}
