package com.simibubi.create.content.logistics.depot;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.behaviour.interaction.MovingInteractionBehaviour;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.MountedStorageManager;
import com.simibubi.create.content.logistics.depot.storage.DepotMountedStorage;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.Vec3;

public class MountedDepotInteractionBehaviour extends MovingInteractionBehaviour {

	@Override
	public boolean handlePlayerInteraction(EntityPlayer player, InteractionHand activeHand, BlockPos localPos,
		AbstractContraptionEntity contraptionEntity) {
		ItemStack itemInHand = player.getItemInHand(activeHand);
		if (activeHand == InteractionHand.OFF_HAND)
			return false;
		if (player.level().isRemote)
			return true;

		MountedStorageManager manager = contraptionEntity.getContraption().getStorage();

		MountedItemStorage storage = manager.getAllItemStorages().get(localPos);
		if (!(storage instanceof DepotMountedStorage depot))
			return false;

		ItemStack itemOnDepot = depot.getItem();
		if (itemOnDepot.isEmpty() && itemInHand.isEmpty())
			return true;

		depot.setItem(itemInHand.copy());
		player.setItemInHand(activeHand, itemOnDepot.copy());
		AllSoundEvents.DEPOT_PLOP.playOnServer(player.level(),
			BlockPos.containing(contraptionEntity.toGlobalVector(Vec3.atCenterOf(localPos), 0)));

		return true;
	}

}
