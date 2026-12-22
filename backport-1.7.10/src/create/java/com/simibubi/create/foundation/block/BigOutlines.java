package com.simibubi.create.foundation.block;

import com.simibubi.create.foundation.utility.RaycastHelper;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.BlockPos.MutableBlockPos;
import com.akashic.modern.world.entity.ai.attributes.AttributeInstance;
import com.akashic.modern.world.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.neoforge.common.NeoForgeMod;


/**
 * For mods wanting to use this take a look at {@link IHaveBigOutline}
 */
public class BigOutlines {
	static BlockHitResult result = null;

	public static void pick() {
		Minecraft mc = Minecraft.getMinecraft();
		if (!(mc.renderViewEntity instanceof EntityClientPlayerMP player))
			return;
		if (mc.theWorld == null)
			return;

		result = null;

		Vec3 origin = player.getEyePosition(AnimationTickHolder.getPartialTicks(mc.theWorld));

		double maxRange = mc.getHitResult() == null ? Double.MAX_VALUE
			: mc.getHitResult().getLocation()
				.distanceToSqr(origin) + 0.5;

		double range = player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE);
		Vec3 target = RaycastHelper.getTraceTarget(player, Math.min(maxRange, range) + 1, origin);

		RaycastHelper.rayTraceUntil(origin, target, pos -> {
			MutableBlockPos p = BlockPos.ZERO.mutable();

			for (int x = -1; x <= 1; x++) {
				for (int y = -1; y <= 1; y++) {
					for (int z = -1; z <= 1; z++) {
						p.set(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
						BlockState blockState = mc.theWorld.getBlockState(p);

						if (!(blockState.getBlock() instanceof IHaveBigOutline))
							continue;

						BlockHitResult hit = blockState.getInteractionShape(mc.theWorld, p)
								.clip(origin, target, p.immutable());
						if (hit == null)
							continue;

						if (result != null && Vec3.atCenterOf(p)
								.distanceToSqr(origin) >= Vec3.atCenterOf(result.getBlockPos())
								.distanceToSqr(origin))
							continue;

						Vec3 vec = hit.getLocation();
						double interactionDist = vec.distanceToSqr(origin);
						if (interactionDist >= maxRange)
							continue;

						BlockPos hitPos = hit.getBlockPos();

						// pacifies ServerGamePacketListenerImpl.handleUseItemOn
						vec = vec.subtract(Vec3.atCenterOf(hitPos));
						vec = VecHelper.clampComponentWise(vec, 1);
						vec = vec.add(Vec3.atCenterOf(hitPos));

						result = new BlockHitResult(vec, hit.getDirection(), hitPos, hit.isInside());
					}
				}
			}

			return result != null;
		});

		if (result != null)
			mc.getHitResult() = result;
	}
}
