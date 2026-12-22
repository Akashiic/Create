package com.simibubi.create.content.schematics.packet;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.schematics.SchematicPrinter;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.net.base.ServerboundPacketPayload;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public record SchematicPlacePacket(ItemStack stack) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, SchematicPlacePacket> STREAM_CODEC = ItemStack.STREAM_CODEC.map(
			SchematicPlacePacket::new, SchematicPlacePacket::stack
	);

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PLACE_SCHEMATIC;
	}

	@Override
	public void handle(EntityPlayerMP player) {
		if (player == null) {
			return;
		}
		if (!player.isCreative()) {
			return;
		}

		World level = player.level();
		SchematicPrinter printer = new SchematicPrinter();
		printer.loadSchematic(this.stack, level, !player.canUseGameMasterBlocks());
		if (!printer.isLoaded() || printer.isErrored()) {
			return;
		}

		boolean includeAir = AllConfigs.server().schematics.creativePrintIncludesAir.get();

		while (printer.advanceCurrentPos()) {
			if (!printer.shouldPlaceCurrent(level)) {
				continue;
			}

			printer.handleCurrentTarget((pos, state, blockEntity) -> {
				boolean placingAir = state.isAir();
				if (placingAir && !includeAir) {
					return;
				}

				NBTTagCompound data = BlockHelper.prepareBlockEntityData(level, state, blockEntity);
				BlockHelper.placeSchematicBlock(level, state, pos, null, data);
			}, (pos, entity) -> {
				level.addFreshEntity(entity);
			});
		}
	}
}
