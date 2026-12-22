package com.simibubi.create.content.equipment.armor;

import com.simibubi.create.AllItems;
import com.simibubi.create.Create;

import net.minecraft.client.Minecraft;
import com.akashic.modern.client.model.PlayerModel;
import com.akashic.modern.client.model.geom.ModelPart;
import com.akashic.modern.client.player.AbstractClientPlayer;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.entity.player.PlayerRenderer;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.entity.HumanoidArm;
import cpw.mods.fml.relauncher.Side;
import com.akashic.modern.neoforged.bus.api.EventPriority;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.client.event.RenderArmEvent;

@EventBusSubscriber(value = Side.CLIENT)
public class NetheriteBacktankFirstPersonRenderer {

	private static final ResourceLocation BACKTANK_ARMOR_LOCATION =
		Create.asResource("textures/models/armor/netherite_diving_arm.png");

	private static boolean rendererActive = false;

	public static void clientTick() {
		Minecraft mc = Minecraft.getMinecraft();
		rendererActive =
			mc.thePlayer != null && AllItems.NETHERITE_BACKTANK.isIn(mc.thePlayer.getItemBySlot(EquipmentSlot.CHEST));
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onRenderPlayerHand(RenderArmEvent event) {
		if (!rendererActive)
			return;

		Minecraft mc = Minecraft.getMinecraft();
		EntityClientPlayerMP player = mc.thePlayer;
		MultiBufferSource buffer = event.getMultiBufferSource();
		if (!(mc.getEntityRenderDispatcher()
			.getRenderer(player) instanceof PlayerRenderer pr))
			return;

		PlayerModel<AbstractClientPlayer> model = pr.getModel();
		model.attackTime = 0.0F;
		model.crouching = false;
		model.swimAmount = 0.0F;
		model.setupAnim(player, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
		ModelPart armPart = event.getArm() == HumanoidArm.LEFT ? model.leftSleeve : model.rightSleeve;
		armPart.xRot = 0.0F;
		armPart.render(event.getPoseStack(), buffer.getBuffer(RenderType.entitySolid(BACKTANK_ARMOR_LOCATION)),
			LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
		event.setCanceled(true);
	}

}
