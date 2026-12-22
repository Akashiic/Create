package com.simibubi.create.content.contraptions.wrench;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllKeys;

import net.createmod.catnip.gui.ScreenOpener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.level.GameType;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;

public class RadialWrenchHandler {

	public static int COOLDOWN = 0;

	public static void clientTick() {
		if (COOLDOWN > 0 && !AllKeys.ROTATE_MENU.isPressed())
			COOLDOWN--;
	}

	public static void onKeyInput(int key, boolean pressed) {
		if (!pressed)
			return;

		if (!AllKeys.ROTATE_MENU.doesModifierAndCodeMatch(key))
			return;

		if (COOLDOWN > 0)
			return;

		Minecraft mc = Minecraft.getMinecraft();
		if (mc.playerController == null || mc.playerController.getPlayerMode() == GameType.SPECTATOR)
			return;

		EntityClientPlayerMP player = mc.thePlayer;
		if (player == null)
			return;

		World level = player.level();

		ItemStack heldItem = player.getMainHandItem();
		if (heldItem.getItem() != AllItems.WRENCH.get())
			return;

		HitResult objectMouseOver = mc.getHitResult();
		if (!(objectMouseOver instanceof BlockHitResult blockHitResult))
			return;

		BlockState state = level.getBlockState(blockHitResult.getBlockPos());

		RadialWrenchMenu.tryCreateFor(state, blockHitResult.getBlockPos(), level).ifPresent(ScreenOpener::open);
	}

}
