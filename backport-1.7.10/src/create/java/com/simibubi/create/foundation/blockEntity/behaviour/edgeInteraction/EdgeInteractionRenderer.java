package com.simibubi.create.foundation.blockEntity.behaviour.edgeInteraction;

import java.util.ArrayList;
import java.util.List;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.kinetics.crafter.CrafterHelper;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBox;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.network.chat.CommonComponents;
import com.akashic.modern.network.chat.MutableComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

public class EdgeInteractionRenderer {

	public static void tick() {
		Minecraft mc = Minecraft.getMinecraft();
		HitResult target = mc.getHitResult();
		if (target == null || !(target instanceof BlockHitResult result))
			return;

		WorldClient world = mc.theWorld;
		BlockPos pos = result.getBlockPos();
		EntityPlayer player = mc.thePlayer;
		ItemStack heldItem = player.getMainHandItem();

		if (player.isShiftKeyDown())
			return;
		EdgeInteractionBehaviour behaviour = BlockEntityBehaviour.get(world, pos, EdgeInteractionBehaviour.TYPE);
		if (behaviour == null)
			return;
		if (!behaviour.requiredItem.test(heldItem.getItem()))
			return;

		Direction face = result.getDirection();
		List<Direction> connectiveSides = EdgeInteractionHandler.getConnectiveSides(world, pos, face, behaviour);
		if (connectiveSides.isEmpty())
			return;

		Direction closestEdge = connectiveSides.get(0);
		double bestDistance = Double.MAX_VALUE;
		Vec3 center = VecHelper.getCenterOf(pos);
		for (Direction direction : connectiveSides) {
			double distance = Vec3.atLowerCornerOf(direction.getNormal())
				.subtract(target.getLocation()
					.subtract(center))
				.length();
			if (distance > bestDistance)
				continue;
			bestDistance = distance;
			closestEdge = direction;
		}

		AABB bb = EdgeInteractionHandler.getBB(pos, closestEdge);
		boolean hit = bb.contains(target.getLocation());
		Vec3 offset = Vec3.atLowerCornerOf(closestEdge.getNormal())
			.scale(.5)
			.add(Vec3.atLowerCornerOf(face.getNormal())
				.scale(.469))
			.add(VecHelper.CENTER_OF_ORIGIN);

		ValueBox box = new ValueBox(CommonComponents.EMPTY, bb, pos).passive(!hit)
			.transform(new EdgeValueBoxTransform(offset))
			.wideOutline();
		Outliner.getInstance().showOutline("edge", box)
			.highlightFace(face);

		if (!hit)
			return;

		List<MutableComponent> tip = new ArrayList<>();
		tip.add(CreateLang.translateDirect("logistics.crafter.connected"));
		tip.add(CreateLang.translateDirect(CrafterHelper.areCraftersConnected(world, pos, pos.relative(closestEdge))
			? "logistics.crafter.click_to_separate"
			: "logistics.crafter.click_to_merge"));
		CreateClient.VALUE_SETTINGS_HANDLER.showHoverTip(tip);
	}

	static class EdgeValueBoxTransform extends ValueBoxTransform.Sided {

		private Vec3 add;

		public EdgeValueBoxTransform(Vec3 add) {
			this.add = add;
		}

		@Override
		protected Vec3 getSouthLocation() {
			return Vec3.ZERO;
		}

		@Override
		public Vec3 getLocalOffset(World level, BlockPos pos, BlockState state) {
			return add;
		}

		@Override
		public void rotate(World level, BlockPos pos, BlockState state, PoseStack ms) {
			super.rotate(level, pos, state, ms);
		}

	}

}
