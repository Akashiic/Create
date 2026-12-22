package com.simibubi.create.content.trains.track;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.trains.track.TrackBlockOutline.BezierPointSelection;
import net.createmod.catnip.platform.CatnipServices;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.client.resources.sounds.SimpleSoundInstance;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.BlockParticleOption;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.neoforge.client.event.InputEvent;

public class CurvedTrackInteraction {

	static final int breakerId = new Object().hashCode();

	static int breakTicks;
	static int breakTimeout;
	static float breakProgress;
	static BlockPos breakPos;

	public static void clientTick() {
		BezierPointSelection result = TrackBlockOutline.result;
		Minecraft mc = Minecraft.getMinecraft();
		EntityClientPlayerMP player = mc.thePlayer;
		WorldClient level = mc.theWorld;

		if (!player.getAbilities().allowEdit)
			return;

		if (mc.gameSettings.keyBindAttack.isDown() && result != null) {
			breakPos = result.blockEntity()
				.getBlockPos();
			BlockState blockState = level.getBlockState(breakPos);
			if (blockState.isAir()) {
				resetBreakProgress();
				return;
			}

			if (breakTicks % 4.0F == 0.0F) {
				com.akashic.modern.world.level.block.SoundType soundtype = blockState.getSoundType(level, breakPos, player);
				mc.getSoundManager()
					.play(new SimpleSoundInstance(soundtype.getHitSound(), SoundSource.BLOCKS,
						(soundtype.getVolume() + 1.0F) / 8.0F, soundtype.getPitch() * 0.5F,
						level.rand, BlockPos.containing(result.vec())));
			}

			boolean creative = player.getAbilities().isCreativeMode;

			breakTicks++;
			breakTimeout = 2;
			breakProgress += creative ? 0.125f : blockState.getDestroyProgress(player, level, breakPos) / 8f;

			Vec3 vec = VecHelper.offsetRandomly(result.vec(), level.rand, 0.25f);
			level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), vec.x, vec.y, vec.z, 0, 0, 0);

			int progress = (int) (breakProgress * 10.0F) - 1;
			level.destroyBlockProgress(player.getId(), breakPos, progress);
			player.swing(InteractionHand.MAIN_HAND);

			if (breakProgress >= 1) {
				CatnipServices.NETWORK.sendToServer(new CurvedTrackDestroyPacket(breakPos, result.loc()
					.curveTarget(), BlockPos.containing(result.vec()), false));
				resetBreakProgress();
			}

			return;
		}

		if (breakTimeout == 0)
			return;
		if (--breakTimeout > 0)
			return;

		resetBreakProgress();
	}

	private static void resetBreakProgress() {
		Minecraft mc = Minecraft.getMinecraft();
		WorldClient level = mc.theWorld;

		if (breakPos != null && level != null)
			level.destroyBlockProgress(mc.thePlayer.getId(), breakPos, -1);

		breakProgress = 0;
		breakTicks = 0;
		breakPos = null;
	}

	public static boolean onClickInput(InputEvent.InteractionKeyMappingTriggered event) {
		BezierPointSelection result = TrackBlockOutline.result;
		if (result == null)
			return false;

		Minecraft mc = Minecraft.getMinecraft();
		EntityClientPlayerMP player = mc.thePlayer;
		WorldClient level = mc.theWorld;

		if (player == null || level == null)
			return false;

		if (event.isUseItem()) {
			ItemStack heldItem = player.getMainHandItem();
			Item item = heldItem.getItem();
			if (AllTags.AllBlockTags.TRACKS.matches(heldItem)) {
				player.displayClientMessage(CreateLang.translateDirect("track.turn_start")
					.withStyle(EnumChatFormatting.RED), true);
				player.swing(InteractionHand.MAIN_HAND);
				return true;
			}
			if (item instanceof TrackTargetingBlockItem ttbi && ttbi.useOnCurve(result, heldItem)) {
				player.swing(InteractionHand.MAIN_HAND);
				return true;
			}
			if (AllItems.WRENCH.isIn(heldItem) && player.isShiftKeyDown()) {
				CatnipServices.NETWORK.sendToServer(new CurvedTrackDestroyPacket(result.blockEntity()
						.getBlockPos(),
						result.loc()
							.curveTarget(),
						BlockPos.containing(result.vec()), true));
				resetBreakProgress();
				player.swing(InteractionHand.MAIN_HAND);
				return true;
			}
		}

		if (event.isAttack())
			return true;

		return false;
	}

}
