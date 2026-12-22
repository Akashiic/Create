package com.simibubi.create.content.contraptions;

import java.lang.ref.WeakReference;
import java.util.Collection;

import org.apache.commons.lang3.mutable.MutableObject;
import javax.annotation.Nullable;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.contraptions.sync.ContraptionInteractionPacket;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.TrainRelocator;
import com.simibubi.create.foundation.utility.RaycastHelper;
import com.simibubi.create.foundation.utility.RaycastHelper.PredicateTraceResult;

import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.VoxelShape;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.client.event.InputEvent;
import com.akashic.modern.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(Side.CLIENT)
public class ContraptionHandlerClient {

	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void preventRemotePlayersWalkingAnimations(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof EntityOtherPlayerMP remotePlayer))
			return;

		NBTTagCompound data = remotePlayer.getPersistentData();
		if (!data.contains("LastOverrideLimbSwingUpdate"))
			return;

		int lastOverride = data.getInt("LastOverrideLimbSwingUpdate");
		data.putInt("LastOverrideLimbSwingUpdate", lastOverride + 1);
		if (lastOverride > 5) {
			data.remove("LastOverrideLimbSwingUpdate");
			data.remove("OverrideLimbSwing");
			return;
		}

		float limbSwing = data.getFloat("OverrideLimbSwing");
		remotePlayer.prevPosX = remotePlayer.getX() - (limbSwing / 4);
		remotePlayer.prevPosZ = remotePlayer.getZ();
	}

	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void rightClickingOnContraptionsGetsHandledLocally(InputEvent.InteractionKeyMappingTriggered event) {
		Minecraft mc = Minecraft.getMinecraft();
		EntityClientPlayerMP player = mc.thePlayer;

		if (player == null)
			return;
		if (player.isSpectator())
			return;
		if (mc.theWorld == null)
			return;
		if (!event.isUseItem())
			return;

		Couple<Vec3> rayInputs = getRayInputs(player);
		Vec3 origin = rayInputs.getFirst();
		Vec3 target = rayInputs.getSecond();
		AABB aabb = new AABB(origin, target).inflate(16);

		Collection<WeakReference<AbstractContraptionEntity>> contraptions =
			ContraptionHandler.loadedContraptions.get(mc.theWorld)
				.values();

		double bestDistance = Double.MAX_VALUE;
		BlockHitResult bestResult = null;
		AbstractContraptionEntity bestEntity = null;

		for (WeakReference<AbstractContraptionEntity> ref : contraptions) {
			AbstractContraptionEntity contraptionEntity = ref.get();
			if (contraptionEntity == null)
				continue;
			if (!contraptionEntity.getBoundingBoxAABB()
				.intersects(aabb))
				continue;

			BlockHitResult rayTraceResult = rayTraceContraption(origin, target, contraptionEntity);
			if (rayTraceResult == null)
				continue;

			double distance = contraptionEntity.toGlobalVector(rayTraceResult.getLocation(), 1).distanceTo(origin);
			if (distance > bestDistance)
				continue;

			bestResult = rayTraceResult;
			bestDistance = distance;
			bestEntity = contraptionEntity;
		}

		if (bestResult == null)
			return;

		InteractionHand hand = event.getHand();
		Direction face = bestResult.getDirection();
		BlockPos pos = bestResult.getBlockPos();

		if (bestEntity.handlePlayerInteraction(player, pos, face, hand)) {
			CatnipServices.NETWORK.sendToServer(new ContraptionInteractionPacket(bestEntity, hand, pos, face));
		} else
			handleSpecialInteractions(bestEntity, player, pos, face, hand);

		event.setCanceled(true);
		event.setSwingHand(false);
	}

	private static boolean handleSpecialInteractions(AbstractContraptionEntity contraptionEntity, EntityPlayer player,
													 BlockPos localPos, Direction side, InteractionHand interactionHand) {
		if (AllItems.WRENCH.isIn(player.getItemInHand(interactionHand))
			&& contraptionEntity instanceof CarriageContraptionEntity car)
			return TrainRelocator.carriageWrenched(car.toGlobalVector(VecHelper.getCenterOf(localPos), 1), car);
		return false;
	}

	@SideOnly(Side.CLIENT)
	public static Couple<Vec3> getRayInputs(EntityClientPlayerMP player) {
		Minecraft mc = Minecraft.getMinecraft();
		Vec3 origin = player.getEyePosition();
		double reach = player.blockInteractionRange();
		if (mc.getHitResult() != null && mc.getHitResult().getLocation() != null)
			reach = Math.min(mc.getHitResult().getLocation()
				.distanceTo(origin), reach);
		Vec3 target = RaycastHelper.getTraceTarget(player, reach, origin);
		return Couple.create(origin, target);
	}

	@Nullable
	public static BlockHitResult rayTraceContraption(Vec3 origin, Vec3 target,
													 AbstractContraptionEntity contraptionEntity) {
		Vec3 localOrigin = contraptionEntity.toLocalVector(origin, 1);
		Vec3 localTarget = contraptionEntity.toLocalVector(target, 1);
		Contraption contraption = contraptionEntity.getContraption();

		MutableObject<BlockHitResult> mutableResult = new MutableObject<>();
		PredicateTraceResult predicateResult = RaycastHelper.rayTraceUntil(localOrigin, localTarget, p -> {
			for (Direction d : Iterate.directions) {
				if (d == Direction.UP)
					continue;
				BlockPos pos = d == Direction.DOWN ? p : p.relative(d);
				StructureBlockInfo blockInfo = contraption.getBlocks()
					.get(pos);
				if (blockInfo == null)
					continue;
				BlockState state = blockInfo.state();
				VoxelShape raytraceShape = state.getShape(contraption.getContraptionWorld(), BlockPos.ZERO.below());
				if (raytraceShape.isEmpty())
					continue;
				if (contraption.isHiddenInPortal(pos))
					continue;
				BlockHitResult rayTrace = raytraceShape.clip(localOrigin, localTarget, pos);
				if (rayTrace != null) {
					mutableResult.setValue(rayTrace);
					return true;
				}
			}
			return false;
		});

		if (predicateResult == null || predicateResult.missed())
			return null;

		BlockHitResult rayTraceResult = mutableResult.getValue();
		return rayTraceResult;
	}

}
