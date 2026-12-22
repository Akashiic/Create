package com.simibubi.create.content.equipment.symmetryWand;

import org.joml.Vector3f;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.symmetryWand.mirror.EmptyMirror;
import com.simibubi.create.content.equipment.symmetryWand.mirror.SymmetryMirror;

import net.createmod.catnip.animation.AnimationTickHolder;
import com.akashic.modern.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.DustParticleOptions;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.util.Mth;
import java.util.Random;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.phys.Vec3;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforged.bus.api.EventPriority;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.client.event.ClientTickEvent;
import com.akashic.modern.neoforge.client.event.RenderLevelStageEvent;
import com.akashic.modern.neoforge.client.event.RenderLevelStageEvent.Stage;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.neoforge.event.level.BlockEvent.BreakEvent;
import com.akashic.modern.neoforge.event.level.BlockEvent.EntityPlaceEvent;
import com.akashic.modern.ext.InventoryExt;

@EventBusSubscriber
public class SymmetryHandler {

	private static int tickCounter = 0;

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onBlockPlaced(EntityPlaceEvent event) {
		if (event.getLevel()
			.isRemote)
			return;
		if (!(event.getEntity() instanceof EntityPlayer player))
			return;

		InventoryPlayer inv = player.getInventory();
		for (int i = 0; i < InventoryExt.getSelectionSize(); i++)
			if (AllItems.WAND_OF_SYMMETRY.isIn(inv.getItem(i)))
				SymmetryWandItem.apply(player.level(), inv.getItem(i), player, event.getPos(), event.getPlacedBlock());
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onBlockDestroyed(BreakEvent event) {
		if (event.getLevel()
			.isRemote)
			return;

		EntityPlayer player = event.getPlayer();
		InventoryPlayer inv = player.getInventory();
		for (int i = 0; i < InventoryExt.getSelectionSize(); i++)
			if (AllItems.WAND_OF_SYMMETRY.isIn(inv.getItem(i)))
				SymmetryWandItem.remove(player.level(), inv.getItem(i), player, event.getPos());
	}

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void onRenderWorld(RenderLevelStageEvent event) {
		if (event.getStage() != Stage.AFTER_PARTICLES)
			return;

		Minecraft mc = Minecraft.getMinecraft();
		EntityClientPlayerMP player = mc.thePlayer;
		Random random = new Random();

		for (int i = 0; i < InventoryExt.getSelectionSize(); i++) {
			ItemStack stackInSlot = player.getInventory()
				.getItem(i);
			if (!AllItems.WAND_OF_SYMMETRY.isIn(stackInSlot))
				continue;
			if (!SymmetryWandItem.isEnabled(stackInSlot))
				continue;
			SymmetryMirror mirror = SymmetryWandItem.getMirror(stackInSlot);
			if (mirror instanceof EmptyMirror)
				continue;

			BlockPos pos = BlockPos.containing(mirror.getPosition());

			float yShift = 0;
			double speed = 1 / 16d;
			yShift = Mth.sin((float) (AnimationTickHolder.getRenderTime() * speed)) / 5f;

			MultiBufferSource.BufferSource buffer = mc.renderBuffers()
				.bufferSource();
			Camera info = mc.getGameRenderer().getMainCamera();
			Vec3 view = info.getPosition();

			PoseStack ms = event.getPoseStack();
			ms.pushPose();
			ms.translate(pos.getX() - view.x(), pos.getY() - view.y(), pos.getZ() - view.z());
			ms.translate(0, yShift + .2f, 0);
			mirror.applyModelTransform(ms);
			BakedModel model = mirror.getModel()
				.get();
			VertexConsumer builder = buffer.getBuffer(RenderType.solid());

			mc.getBlockRenderer()
				.getModelRenderer()
				.tesselateBlock(player.level(), model, Blocks.AIR.defaultBlockState(), pos, ms, builder, true,
					random, Mth.getSeed(pos), OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.solid());

			ms.popPose();
			buffer.endBatch();
		}
	}

	@SideOnly(Side.CLIENT)
	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getMinecraft();
		EntityClientPlayerMP player = mc.thePlayer;

		if (mc.theWorld == null)
			return;
		if (mc.isPaused())
			return;

		tickCounter++;

		if (tickCounter % 10 == 0) {
			for (int i = 0; i < InventoryExt.getSelectionSize(); i++) {
				ItemStack stackInSlot = player.getInventory()
					.getItem(i);

				if (stackInSlot != null && AllItems.WAND_OF_SYMMETRY.isIn(stackInSlot)
					&& SymmetryWandItem.isEnabled(stackInSlot)) {

					SymmetryMirror mirror = SymmetryWandItem.getMirror(stackInSlot);
					if (mirror instanceof EmptyMirror)
						continue;

					Random random = mc.theWorld.rand;
					double offsetX = (random.nextDouble() - 0.5) * 0.3;
					double offsetZ = (random.nextDouble() - 0.5) * 0.3;

					Vec3 pos = mirror.getPosition()
						.add(0.5 + offsetX, 1 / 4d, 0.5 + offsetZ);
					Vec3 speed = new Vec3(0, random.nextDouble() * 1 / 8f, 0);
					mc.theWorld.addParticle(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, speed.x, speed.y, speed.z);
				}
			}
		}

	}

	public static void drawEffect(BlockPos from, BlockPos to) {
		WorldClient level = Minecraft.getMinecraft().theWorld;
		Random random = level.rand;

		double density = 0.8f;
		Vec3 start = Vec3.atLowerCornerOf(from)
			.add(0.5, 0.5, 0.5);
		Vec3 end = Vec3.atLowerCornerOf(to)
			.add(0.5, 0.5, 0.5);
		Vec3 diff = end.subtract(start);

		Vec3 step = diff.normalize()
			.scale(density);
		int steps = (int) (diff.length() / step.length());

		for (int i = 3; i < steps - 1; i++) {
			Vec3 pos = start.add(step.scale(i));
			Vec3 speed = new Vec3(0, random.nextDouble() * -40f, 0);

			level.addParticle(new DustParticleOptions(new Vector3f(1, 1, 1), 1), pos.x, pos.y,
				pos.z, speed.x, speed.y, speed.z);
		}

		Vec3 speed = new Vec3(0, random.nextDouble() * 1 / 32f, 0);
		Vec3 pos = start.add(step.scale(2));
		level.addParticle(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, speed.x, speed.y,
			speed.z);

		speed = new Vec3(0, random.nextDouble() * 1 / 32f, 0);
		pos = start.add(step.scale(steps));
		level.addParticle(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, speed.x, speed.y,
			speed.z);
	}

}
