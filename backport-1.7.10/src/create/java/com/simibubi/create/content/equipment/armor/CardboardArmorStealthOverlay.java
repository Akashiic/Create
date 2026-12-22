package com.simibubi.create.content.equipment.armor;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.mixin.accessor.GuiAccessor;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.gui.Gui;
import com.akashic.modern.client.gui.GuiGraphics;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;

public class CardboardArmorStealthOverlay extends Gui implements IClientItemExtensions {

	public CardboardArmorStealthOverlay() {
		super(Minecraft.getMinecraft());
	}

	private static final ResourceLocation PACKAGE_BLUR_LOCATION = Create.asResource("textures/misc/package_blur.png");

	private static LerpedFloat opacity = LerpedFloat.linear()
		.startWithValue(0)
		.chase(0, 0.25f, Chaser.EXP);

	public static void clientTick() {
		EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
		if (player == null)
			return;

		opacity.tickChaser();
		opacity.updateChaseTarget(CardboardArmorHandler.testForStealth(player) ? 1 : 0);
	}

	@Override
	public void renderHelmetOverlay(ItemStack stack, EntityPlayer player, int width, int height, float partialTick) {
		Minecraft mc = Minecraft.getMinecraft();
		float value = opacity.getValue(partialTick);
		if (value == 0)
			return;
		((GuiAccessor) this).create$renderTextureOverlay(new GuiGraphics(mc, mc.renderBuffers()
			.bufferSource()), PACKAGE_BLUR_LOCATION, value);
	}

}
