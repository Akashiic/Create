package com.simibubi.create.content.equipment.clipboard;

import java.util.List;
import java.util.UUID;

import com.mojang.datafixers.util.Pair;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.AddressEditBoxHelper;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.component.DataComponentMap;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.nbt.NbtOps;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.core.RegistryAccess;

public class ClipboardBlockEntity extends SmartBlockEntity {
	private UUID lastEdit;

	public ClipboardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void initialize() {
		super.initialize();
		updateWrittenState();
	}

	public void onEditedBy(EntityPlayer player) {
		lastEdit = player.getUUID();
		notifyUpdate();
		updateWrittenState();
	}

	@Override
	public void lazyTick() {
		super.lazyTick();
		if (level.isRemote)
			CatnipServices.PLATFORM.executeOnClientOnly(() -> this::advertiseToAddressHelper);
	}

	public void updateWrittenState() {
		BlockState blockState = getBlockState();
		if (!AllBlocks.CLIPBOARD.has(blockState))
			return;
		if (level.isRemote)
			return;
		boolean isWritten = blockState.getValue(ClipboardBlock.WRITTEN);
		boolean shouldBeWritten = components().has(AllDataComponents.CLIPBOARD_CONTENT);
		if (isWritten == shouldBeWritten)
			return;
		level.setBlockAndUpdate(worldPosition, blockState.setValue(ClipboardBlock.WRITTEN, shouldBeWritten));
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

	@Override
	protected void write(NBTTagCompound tag, boolean clientPacket) {
		super.write(tag, clientPacket);

		if (clientPacket) {
			DataComponentMap.CODEC.encodeStart(RegistryAccess.GLOBAL.createSerializationContext(NbtOps.INSTANCE), components())
				.result()
				.ifPresent(encoded -> tag.put("components", encoded));

			if (lastEdit != null)
				tag.putUUID("LastEdit", lastEdit);
		}
	}

	@Override
	protected void read(NBTTagCompound tag, boolean clientPacket) {
		super.read(tag, clientPacket);

		if (clientPacket) {
			if (tag.contains("components"))
				DataComponentMap.CODEC.decode(RegistryAccess.GLOBAL.createSerializationContext(NbtOps.INSTANCE), tag.getCompound("components"))
					.result()
					.map(Pair::getFirst)
					.ifPresent(this::setComponents);

			CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> readClientSide(tag));
		}
	}

	@SideOnly(Side.CLIENT)
	private void readClientSide(NBTTagCompound tag) {
		Minecraft mc = Minecraft.getMinecraft();
		if (!(mc.currentScreen instanceof ClipboardScreen cs))
			return;
		if (tag.contains("LastEdit") && tag.getUUID("LastEdit")
			.equals(mc.thePlayer.getUUID()))
			return;
		if (!worldPosition.equals(cs.targetedBlock))
			return;
		cs.reopenWith(components().getOrDefault(AllDataComponents.CLIPBOARD_CONTENT, ClipboardContent.EMPTY));
	}

	@SideOnly(Side.CLIENT)
	private void advertiseToAddressHelper() {
		AddressEditBoxHelper.advertiseClipboard(this);
	}

	@Override
	public void setComponents(DataComponentMap components) {
		super.setComponents(components);
	}
}
