package com.simibubi.create.content.logistics.packagePort;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.DustParticleOptions;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.HitResult.Type;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.common.Tags.Items;

public class PackagePortTargetSelectionHandler {

	public static PackagePortTarget activePackageTarget;
	public static Vec3 exactPositionOfTarget;
	public static boolean isPostbox;

	public static void flushSettings(BlockPos pos) {
		if (activePackageTarget == null) {
			CreateLang.translate("gui.package_port.not_targeting_anything")
				.sendStatus(Minecraft.getMinecraft().thePlayer);
			return;
		}

		if (validateDiff(exactPositionOfTarget, pos) == null) {
			activePackageTarget.relativePos = activePackageTarget.relativePos.subtract(pos);
			CatnipServices.NETWORK.sendToServer(new PackagePortPlacementPacket(activePackageTarget, pos));
		}

		activePackageTarget = null;
		isPostbox = false;
		return;
	}

	public static boolean onUse() {
		Minecraft mc = Minecraft.getMinecraft();
		HitResult hitResult = mc.getHitResult();
		ItemStack mainHandItem = mc.thePlayer.getMainHandItem();

		if (hitResult == null || hitResult.getType() == Type.MISS)
			return false;
		if (!(hitResult instanceof BlockHitResult bhr))
			return false;

		BlockPos pos = bhr.getBlockPos();
		if (!(mc.theWorld.getBlockEntity(pos) instanceof StationBlockEntity sbe))
			return false;
		if (sbe.edgePoint == null)
			return false;
		if (!AllItemTags.POSTBOXES.matches(mainHandItem))
			return false;

		PackagePortTargetSelectionHandler.exactPositionOfTarget = Vec3.atCenterOf(pos);
		PackagePortTargetSelectionHandler.activePackageTarget = new PackagePortTarget.TrainStationFrogportTarget(pos);
		PackagePortTargetSelectionHandler.isPostbox = true;
		return true;
	}

	public static void tick() {
		Minecraft mc = Minecraft.getMinecraft();
		EntityClientPlayerMP player = mc.thePlayer;
		boolean isPostbox = AllItemTags.POSTBOXES.matches(player.getMainHandItem());
		boolean isWrench = player.getMainHandItem().is(Items.TOOLS_WRENCH);

		if (!isWrench) {
			if (activePackageTarget == null)
				return;
			if (!AllBlocks.PACKAGE_FROGPORT.isIn(player.getMainHandItem()) && !isPostbox)
				return;
		}

		HitResult objectMouseOver = mc.getHitResult();
		if (!(objectMouseOver instanceof BlockHitResult blockRayTraceResult))
			return;

		if (isWrench) {
			if (blockRayTraceResult.getType() == Type.MISS)
				return;
			BlockPos pos = blockRayTraceResult.getBlockPos();
			if (!(mc.theWorld.getBlockEntity(pos) instanceof PackagePortBlockEntity ppbe))
				return;
			if (ppbe.target == null)
				return;
			Vec3 source = Vec3.atBottomCenterOf(pos);
			Vec3 target = ppbe.target.getExactTargetLocation(ppbe, mc.theWorld, pos);
			if (target == Vec3.ZERO)
				return;
			Color color = new Color(0x9ede73);
			animateConnection(mc, source, target, color);
			Outliner.getInstance().chaseAABB("ChainPointSelected", new AABB(target, target))
				.colored(color)
				.lineWidth(1 / 5f)
				.disableLineNormals();
			return;
		}

		Vec3 target = exactPositionOfTarget;
		if (blockRayTraceResult.getType() == Type.MISS) {
			Outliner.getInstance().chaseAABB("ChainPointSelected", new AABB(target, target))
				.colored(0x9ede73)
				.lineWidth(1 / 5f)
				.disableLineNormals();
			return;
		}

		BlockPos pos = blockRayTraceResult.getBlockPos();
		if (!mc.theWorld.getBlockState(pos)
			.canBeReplaced())
			pos = pos.relative(blockRayTraceResult.getDirection());

		String validateDiff = validateDiff(target, pos);
		boolean valid = validateDiff == null;
		Color color = new Color(valid ? 0x9ede73 : 0xff7171);
		Vec3 source = Vec3.atBottomCenterOf(pos);

		CreateLang.translate(validateDiff != null ? validateDiff : "package_port.valid")
			.color(color.getRGB())
			.sendStatus(player);

		Outliner.getInstance().chaseAABB("ChainPointSelected", new AABB(target, target))
			.colored(color)
			.lineWidth(1 / 5f)
			.disableLineNormals();

		if (!mc.theWorld.getBlockState(pos)
			.canBeReplaced())
			return;

		Outliner.getInstance().chaseAABB("TargetedFrogPos", new AABB(pos).contract(0, 1, 0)
			.deflate(0.125, 0, 0.125))
			.colored(color)
			.lineWidth(1 / 16f)
			.disableLineNormals();

		animateConnection(mc, source, target, color);

	}

	public static void animateConnection(Minecraft mc, Vec3 source, Vec3 target, Color color) {
		DustParticleOptions data = new DustParticleOptions(color.asVectorF(), 1);
		WorldClient world = mc.theWorld;
		double totalFlyingTicks = 10;
		int segments = (((int) totalFlyingTicks) / 3) + 1;
		double tickOffset = totalFlyingTicks / segments;

		for (int i = 0; i < segments; i++) {
			double ticks = ((AnimationTickHolder.getRenderTime() / 3) % tickOffset) + i * tickOffset;
			Vec3 vec = source.lerp(target, ticks / totalFlyingTicks);
			world.addParticle(data, vec.x, vec.y, vec.z, 0, 0, 0);
		}

	}

	public static String validateDiff(Vec3 target, BlockPos placedPos) {
		Vec3 source = Vec3.atBottomCenterOf(placedPos);
		Vec3 diff = target.subtract(source);
		if (diff.y < 0 && !isPostbox)
			return "package_port.cannot_reach_down";
		if (diff.length() > AllConfigs.server().logistics.packagePortRange.get())
			return "package_port.too_far";
		return null;
	}

}
