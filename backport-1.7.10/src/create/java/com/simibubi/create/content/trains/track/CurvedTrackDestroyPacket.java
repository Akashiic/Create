package com.simibubi.create.content.trains.track;

import com.simibubi.create.AllPackets;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import com.simibubi.create.infrastructure.config.AllConfigs;

import io.netty.buffer.ByteBuf;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.sounds.SoundSource;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.level.block.state.BlockState;

public class CurvedTrackDestroyPacket extends BlockEntityConfigurationPacket<TrackBlockEntity> {
	public static final StreamCodec<ByteBuf, CurvedTrackDestroyPacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, packet -> packet.pos,
			BlockPos.STREAM_CODEC, packet -> packet.targetPos,
			BlockPos.STREAM_CODEC, packet -> packet.soundSource,
			ByteBufCodecs.BOOL, packet -> packet.wrench,
			CurvedTrackDestroyPacket::new
	);

	private final BlockPos targetPos;
	private final BlockPos soundSource;
	private final boolean wrench;

	public CurvedTrackDestroyPacket(BlockPos pos, BlockPos targetPos, BlockPos soundSource, boolean wrench) {
		super(pos);
		this.targetPos = targetPos;
		this.soundSource = soundSource;
		this.wrench = wrench;
	}

	@Override
	protected void applySettings(EntityPlayerMP player, TrackBlockEntity be) {
		int verifyDistance = AllConfigs.server().trains.maxTrackPlacementLength.get() * 4;
		if (!player.canInteractWithBlock(be.getBlockPos(), verifyDistance)) {
			Create.LOGGER.warn("{} too far away from destroyed Curve track", player.getScoreboardName());
			return;
		}

		World level = be.getLevel();
		BezierConnection bezierConnection = be.getConnections()
			.get(targetPos);

		be.removeConnection(targetPos);
		if (level.getBlockEntity(targetPos)instanceof TrackBlockEntity other)
			other.removeConnection(pos);

		BlockState blockState = be.getBlockState();
		TrackPropagator.onRailRemoved(level, pos, blockState);

		if (wrench) {
			AllSoundEvents.WRENCH_REMOVE.playOnServer(player.level(), soundSource, 1,
				level.rand.nextFloat() * .5f + .5f);
			if (!player.isCreative() && bezierConnection != null)
				bezierConnection.addItemsToPlayer(player);
		} else if (!player.isCreative() && bezierConnection != null)
			bezierConnection.spawnItems(level);

		bezierConnection.spawnDestroyParticles(level);
		com.akashic.modern.world.level.block.SoundType soundtype = blockState.getSoundType(level, pos, player);
		if (soundtype == null)
			return;

		level.playSound(null, soundSource, soundtype.breakSound(), SoundSource.BLOCKS,
			(soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);
	}

	@Override
	protected int maxRange() {
		return AllConfigs.server().trains.maxTrackPlacementLength.get() + 16;
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.DESTROY_CURVED_TRACK;
	}
}
