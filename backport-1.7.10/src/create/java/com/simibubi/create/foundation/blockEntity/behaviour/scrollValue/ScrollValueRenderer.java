package com.simibubi.create.foundation.blockEntity.behaviour.scrollValue;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllKeys;
import com.simibubi.create.CreateClient;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBox;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBox.IconValueBox;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBox.TextValueBox;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

public class ScrollValueRenderer {

	public static void tick() {
		Minecraft mc = Minecraft.getMinecraft();
		HitResult target = mc.getHitResult();
		if (target == null || !(target instanceof BlockHitResult result))
			return;

		WorldClient world = mc.theWorld;
		BlockPos pos = result.getBlockPos();
		Direction face = result.getDirection();
		boolean highlightFound = false;

		if (!(world.getBlockEntity(pos) instanceof SmartBlockEntity sbe))
			return;

		for (BlockEntityBehaviour blockEntityBehaviour : sbe.getAllBehaviours()) {
			if (!(blockEntityBehaviour instanceof ScrollValueBehaviour behaviour))
				continue;

			if (!behaviour.isActive()) {
				Outliner.getInstance().remove(behaviour);
				continue;
			}

			ItemStack mainhandItem = mc.thePlayer.getItemInHand(InteractionHand.MAIN_HAND);
			boolean clipboard = behaviour.bypassesInput(mainhandItem);
			if (behaviour.needsWrench && !AllItems.WRENCH.isIn(mainhandItem) && !clipboard)
				continue;
			boolean highlight = behaviour.testHit(target.getLocation()) && !clipboard && !highlightFound;

			if (behaviour instanceof BulkScrollValueBehaviour bulkScrolling && AllKeys.ctrlDown()) {
				for (SmartBlockEntity smartBlockEntity : bulkScrolling.getBulk()) {
					ScrollValueBehaviour other = smartBlockEntity.getBehaviour(ScrollValueBehaviour.TYPE);
					if (other != null)
						addBox(world, smartBlockEntity.getBlockPos(), face, other, highlight);
				}
			} else
				addBox(world, pos, face, behaviour, highlight);

			if (!highlight)
				continue;

			highlightFound = true;
			List<MutableComponent> tip = new ArrayList<>();
			tip.add(behaviour.label.copy());
			tip.add(CreateLang.translateDirect("gui.value_settings.hold_to_edit"));
			CreateClient.VALUE_SETTINGS_HANDLER.showHoverTip(tip);
		}
	}

	protected static void addBox(WorldClient world, BlockPos pos, Direction face, ScrollValueBehaviour behaviour,
								 boolean highlight) {
		AABB bb = new AABB(Vec3.ZERO, Vec3.ZERO).inflate(.5f)
			.contract(0, 0, -.5f)
			.move(0, 0, -.125f);
		Component label = behaviour.label;
		ValueBox box;

		if (behaviour instanceof ScrollOptionBehaviour) {
			box = new IconValueBox(label, ((ScrollOptionBehaviour<?>) behaviour).getIconForSelected(), bb, pos);
		} else {
			box = new TextValueBox(label, bb, pos, Component.literal(behaviour.formatValue()));
		}

		box.passive(!highlight)
			.wideOutline();

		Outliner.getInstance().showOutline(behaviour, box.transform(behaviour.slotPositioning))
			.highlightFace(face);
	}

}
