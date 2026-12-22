package com.simibubi.create.content.contraptions.glue;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import net.createmod.catnip.net.base.ServerboundPacketPayload;

import io.netty.buffer.ByteBuf;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.world.entity.ai.attributes.Attributes;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

import java.util.Set;

public record SuperGlueSelectionPacket(BlockPos from, BlockPos to) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, SuperGlueSelectionPacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, SuperGlueSelectionPacket::from,
			BlockPos.STREAM_CODEC, SuperGlueSelectionPacket::to,
			SuperGlueSelectionPacket::new
	);

	@Override
	public void handle(EntityPlayerMP player) {
		if (!player.canInteractWithBlock(to, 2))
			return;
		if (!to.closerThan(from, 25))
			return;

		Set<BlockPos> group = SuperGlueSelectionHelper.searchGlueGroup(player.level(), from, to, false);
		if (group == null)
			return;
		if (!group.contains(to))
			return;
		if (!SuperGlueSelectionHelper.collectGlueFromInventory(player, 1, true))
			return;

		AABB bb = SuperGlueEntity.span(from, to);
		SuperGlueSelectionHelper.collectGlueFromInventory(player, 1, false);
		SuperGlueEntity entity = new SuperGlueEntity(player.level(), bb);
		player.level().addFreshEntity(entity);
		entity.spawnParticles();

		AllAdvancements.SUPER_GLUE.awardTo(player);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.GLUE_IN_AREA;
	}
}
