package com.simibubi.create.api.contraption.storage.item;

import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.Consumer;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import com.mojang.serialization.Codec;
import com.simibubi.create.api.contraption.storage.item.menu.MountedStorageMenus;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.foundation.utility.CreateLang;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.nbt.NbtOps;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.resources.RegistryOps;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.MenuProvider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.items.IItemHandlerModifiable;

public abstract class MountedItemStorage implements IItemHandlerModifiable {
	public static final Codec<MountedItemStorage> CODEC = MountedItemStorageType.CODEC.dispatch(
		storage -> storage.type, type -> type.codec
	);

	@SuppressWarnings("deprecation")
	public static final StreamCodec<RegistryFriendlyByteBuf, MountedItemStorage> STREAM_CODEC = StreamCodec.of(
		(b, t) -> b.writeWithCodec(RegistryOps.create(NbtOps.INSTANCE), CODEC, t),
		b -> b.readWithCodecTrusted(RegistryOps.create(NbtOps.INSTANCE), CODEC)
	);

	public final MountedItemStorageType<? extends MountedItemStorage> type;

	protected MountedItemStorage(MountedItemStorageType<?> type) {
		this.type = Objects.requireNonNull(type);
	}

	/**
	 * Un-mount this storage back into the world. The expected storage type of the target
	 * block has already been checked to make sure it matches this storage's type.
	 */
	public abstract void unmount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be);

	/**
	 * Handle a player clicking on this mounted storage. This is always called on the server.
	 * The default implementation will try to open a generic GUI for standard inventories.
	 * For this to work, this storage must have 1-6 complete rows of 9 slots.
	 * @return true if the interaction was successful
	 */
	public boolean handleInteraction(EntityPlayerMP player, Contraption contraption, StructureBlockInfo info) {
		WorldServer level = player.serverLevel();
		BlockPos localPos = info.pos();
		Vec3 localPosVec = Vec3.atCenterOf(localPos);
		Predicate<EntityPlayer> stillValid = p -> {
			Vec3 currentPos = contraption.entity.toGlobalVector(localPosVec, 0);
			return this.isMenuValid(player, contraption, currentPos);
		};
		Component menuName = this.getMenuName(info, contraption);
		IItemHandlerModifiable handler = this.getHandlerForMenu(info, contraption);
		Consumer<EntityPlayer> onClose = p -> {
			Vec3 newPos = contraption.entity.toGlobalVector(localPosVec, 0);
			this.playClosingSound(level, newPos);
		};

		OptionalInt id = player.openMenu(this.createMenuProvider(menuName, handler, stillValid, onClose));
		if (id.isPresent()) {
			Vec3 globalPos = contraption.entity.toGlobalVector(localPosVec, 0);
			this.playOpeningSound(level, globalPos);
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Get the item handler that will be used by this storage's menu. This is useful for
	 * handling multi-blocks, such as double chests.
	 */
	protected IItemHandlerModifiable getHandlerForMenu(StructureBlockInfo info, Contraption contraption) {
		return this;
	}

	/**
	 * @param player the player who opened the menu
	 * @param pos the center of this storage in-world
	 * @return true if a GUI opened for this storage is still valid
	 */
	protected boolean isMenuValid(EntityPlayerMP player, Contraption contraption, Vec3 pos) {
		return contraption.entity.isAlive() && player.distanceToSqr(pos) < (8 * 8);
	}

	/**
	 * @return the title to be shown in the GUI when this storage is opened
	 */
	protected Component getMenuName(StructureBlockInfo info, Contraption contraption) {
		MutableComponent blockName = info.state().getBlock().getName();
		return CreateLang.translateDirect("contraptions.moving_container", blockName);
	}

	/**
	 * @return a MenuProvider that provides the menu players will see when opening this storage
	 */
	@Nullable
	protected MenuProvider createMenuProvider(Component name, IItemHandlerModifiable handler,
											  Predicate<EntityPlayer> stillValid, Consumer<EntityPlayer> onClose) {
		return MountedStorageMenus.createGeneric(name, handler, stillValid, onClose);
	}

	/**
	 * Play the sound made by opening this storage's GUI.
	 */
	protected void playOpeningSound(WorldServer level, Vec3 pos) {
		level.playSound(
			null, BlockPos.containing(pos),
			SoundEvents.BARREL_OPEN, SoundSource.BLOCKS,
			0.75f, 1f
		);
	}

	/**
	 * Play the sound made by closing this storage's GUI.
	 */
	protected void playClosingSound(WorldServer level, Vec3 pos) {
	}
}
