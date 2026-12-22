package com.simibubi.create.content.kinetics.chainConveyor;

import java.util.List;

import org.apache.commons.lang3.mutable.MutableBoolean;

import com.simibubi.create.foundation.utility.RaycastHelper;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.entity.ai.attributes.Attributes;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

public class ChainPackageInteractionHandler {

	public static boolean onUse() {
		Minecraft mc = Minecraft.getMinecraft();
		MutableBoolean success = new MutableBoolean(false);

		ChainConveyorPackage.physicsDataCache.get(mc.theWorld)
			.asMap()
			.forEach((i, data) -> {
				if (success.booleanValue())
					return;
				if (data == null || data.targetPos == null || data.beReference == null)
					return;
				AABB bounds = new AABB(data.targetPos, data.targetPos).move(0, -.25, 0)
					.expandTowards(0, 0.5, 0)
					.inflate(0.45);

				double range = mc.thePlayer.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) + 1;
				Vec3 from = mc.thePlayer.getEyePosition();
				Vec3 to = RaycastHelper.getTraceTarget(mc.thePlayer, range, from);

				if (bounds.clip(from, to)
					.isEmpty())
					return;

				ChainConveyorBlockEntity ccbe = data.beReference.get();
				if (ccbe == null || ccbe.isRemoved())
					return;

				for (ChainConveyorPackage pckg : ccbe.getLoopingPackages()) {
					if (pckg.netId == i) {
						CatnipServices.NETWORK.sendToServer(
								new ChainPackageInteractionPacket(ccbe.getBlockPos(), null, pckg.chainPosition, true));
						success.setTrue();
						return;
					}
				}

				for (BlockPos connection : ccbe.connections) {
					List<ChainConveyorPackage> list = ccbe.travellingPackages.get(connection);
					if (list == null)
						continue;
					for (ChainConveyorPackage pckg : list) {
						if (pckg.netId == i) {
							CatnipServices.NETWORK.sendToServer(new ChainPackageInteractionPacket(ccbe.getBlockPos(), connection,
									pckg.chainPosition, true));
							success.setTrue();
							return;
						}
					}
				}

			});

		return success.booleanValue();
	}

}
