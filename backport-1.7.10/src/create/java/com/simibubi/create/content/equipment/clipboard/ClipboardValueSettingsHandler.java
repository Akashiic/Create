package com.simibubi.create.content.equipment.clipboard;

import java.util.ArrayList;
import java.util.List;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.equipment.clipboard.ClipboardOverrides.ClipboardType;
import com.simibubi.create.content.trains.track.TrackBlockOutline;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.core.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.VoxelShape;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforge.client.event.RenderHighlightEvent.Block;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import com.akashic.modern.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;

@EventBusSubscriber
public class ClipboardValueSettingsHandler {

	@SubscribeEvent
	@SideOnly(Side.CLIENT)
	public static void drawCustomBlockSelection(Block event) {
		Minecraft mc = Minecraft.getMinecraft();
		BlockHitResult target = event.getTarget();
		BlockPos pos = target.getBlockPos();
		BlockState blockstate = mc.theWorld.getBlockState(pos);

		if (mc.thePlayer == null || mc.thePlayer.isSpectator())
			return;
		if (!mc.theWorld.getWorldBorder()
			.isWithinBounds(pos))
			return;
		if (!AllBlocks.CLIPBOARD.isIn(mc.thePlayer.getMainHandItem()))
			return;
		if (!(mc.theWorld.getBlockEntity(pos) instanceof SmartBlockEntity smartBE))
			return;
		if (!(smartBE instanceof ClipboardBlockEntity) && smartBE.getAllBehaviours()
			.stream()
			.noneMatch(b -> b instanceof ClipboardCloneable cc
				&& cc.writeToClipboard(mc.theWorld.registryAccess(), new NBTTagCompound(), target.getDirection()))
			&& !(smartBE instanceof ClipboardCloneable))
			return;

		VoxelShape shape = blockstate.getShape(mc.theWorld, pos);
		if (shape.isEmpty())
			return;

		VertexConsumer vb = event.getMultiBufferSource()
			.getBuffer(RenderType.lines());
		Vec3 camPos = event.getCamera()
			.getPosition();

		PoseStack ms = event.getPoseStack();

		ms.pushPose();
		ms.translate(pos.getX() - camPos.x, pos.getY() - camPos.y, pos.getZ() - camPos.z);
		TrackBlockOutline.renderShape(shape, ms, vb, true);
		event.setCanceled(true);

		ms.popPose();
	}

	@SideOnly(Side.CLIENT)
	public static void clientTick() {
		Minecraft mc = Minecraft.getMinecraft();
		if (!(mc.getHitResult() instanceof BlockHitResult target))
			return;
		if (!AllBlocks.CLIPBOARD.isIn(mc.thePlayer.getMainHandItem()))
			return;
		BlockPos pos = target.getBlockPos();
		if (!(mc.theWorld.getBlockEntity(pos) instanceof SmartBlockEntity smartBE))
			return;

		if (smartBE instanceof ClipboardBlockEntity) {
			List<MutableComponent> tip = new ArrayList<>();
			tip.add(CreateLang.translateDirect("clipboard.actions"));
            tip.add(CreateLang.translateDirect("clipboard.copy_other_clipboard", Component.keybind("key.use")));
			CreateClient.VALUE_SETTINGS_HANDLER.showHoverTip(tip);
			return;
		}

		ClipboardContent content = mc.thePlayer.getMainHandItem()
			.get(AllDataComponents.CLIPBOARD_CONTENT);
		if (content == null)
			return;

		NBTTagCompound tagElement = content.copiedValues().orElse(null);

		boolean canCopy = smartBE.getAllBehaviours()
			.stream()
			.anyMatch(b -> b instanceof ClipboardCloneable cc
				&& cc.writeToClipboard(mc.theWorld.registryAccess(), new NBTTagCompound(), target.getDirection()))
			|| smartBE instanceof ClipboardCloneable ccbe
				&& ccbe.writeToClipboard(mc.theWorld.registryAccess(), new NBTTagCompound(), target.getDirection());

		boolean canPaste = tagElement != null && (smartBE.getAllBehaviours()
			.stream()
			.anyMatch(b -> b instanceof ClipboardCloneable cc && cc.readFromClipboard(mc.theWorld.registryAccess(),
				tagElement.getCompound(cc.getClipboardKey()), mc.thePlayer, target.getDirection(), true))
			|| smartBE instanceof ClipboardCloneable ccbe && ccbe.readFromClipboard(mc.theWorld.registryAccess(),
				tagElement.getCompound(ccbe.getClipboardKey()), mc.thePlayer, target.getDirection(), true));

		if (!canCopy && !canPaste)
			return;

		List<MutableComponent> tip = new ArrayList<>();
		tip.add(CreateLang.translateDirect("clipboard.actions"));
		if (canCopy)
            tip.add(CreateLang.translateDirect("clipboard.to_copy", Component.keybind("key.use")));
		if (canPaste)
            tip.add(CreateLang.translateDirect("clipboard.to_paste", Component.keybind("key.attack")));

		CreateClient.VALUE_SETTINGS_HANDLER.showHoverTip(tip);
	}

	@SubscribeEvent
	public static void rightClickToCopy(RightClickBlock event) {
		interact(event, false);
	}

	@SubscribeEvent
	public static void leftClickToPaste(LeftClickBlock event) {
		interact(event, true);
	}

	private static void interact(PlayerInteractEvent event, boolean paste) {
		ItemStack itemStack = event.getItemStack();
		if (!AllBlocks.CLIPBOARD.isIn(itemStack))
			return;

		BlockPos pos = event.getPos();
		World world = event.getLevel();
		EntityPlayer player = event.getEntity();
		if (player != null && player.isSpectator())
			return;
		if (player.isShiftKeyDown())
			return;
		if (!(world.getBlockEntity(pos) instanceof SmartBlockEntity smartBE))
			return;

		ClipboardContent clipboardContent = itemStack.getOrDefault(AllDataComponents.CLIPBOARD_CONTENT, ClipboardContent.EMPTY);

		if (smartBE instanceof ClipboardBlockEntity cbe) {
			if (event instanceof ICancellableEvent cancellableEvent) {
				cancellableEvent.setCanceled(true);

				switch (event) {
					case EntityInteractSpecific e -> e.setCancellationResult(InteractionResult.SUCCESS);
					case EntityInteract e -> e.setCancellationResult(InteractionResult.SUCCESS);
					case RightClickBlock e -> e.setCancellationResult(InteractionResult.SUCCESS);
					case RightClickItem e -> e.setCancellationResult(InteractionResult.SUCCESS);
					default -> {}
				}
			}

			if (!world.isRemote) {
				List<List<ClipboardEntry>> listTo = ClipboardEntry.readAll(clipboardContent);
				List<List<ClipboardEntry>> listFrom = ClipboardEntry.readAll(cbe.components());
				List<ClipboardEntry> toAdd = new ArrayList<>();

				for (List<ClipboardEntry> page : listFrom) {
					Copy: for (ClipboardEntry entry : page) {
						String entryToAdd = entry.text.getString();
						for (List<ClipboardEntry> pageTo : listTo)
							for (ClipboardEntry existing : pageTo)
								if (entryToAdd.equals(existing.text.getString()))
									continue Copy;
						toAdd.add(new ClipboardEntry(entry.checked, entry.text));
					}
				}

				for (ClipboardEntry entry : toAdd) {
					List<ClipboardEntry> page = null;
					for (List<ClipboardEntry> freePage : listTo) {
						if (freePage.size() > 11)
							continue;
						page = freePage;
						break;
					}
					if (page == null) {
						page = new ArrayList<>();
						listTo.add(page);
					}
					page.add(entry);

					clipboardContent = clipboardContent.setType(ClipboardType.WRITTEN);
					itemStack.set(AllDataComponents.CLIPBOARD_CONTENT, clipboardContent);
				}

				clipboardContent = clipboardContent.setPages(listTo);
				itemStack.set(AllDataComponents.CLIPBOARD_CONTENT, clipboardContent);
			}

			player.displayClientMessage(CreateLang.translate("clipboard.copied_from_clipboard", world.getBlockState(pos)
				.getBlock()
				.getName()
				.withStyle(EnumChatFormatting.WHITE))
				.style(EnumChatFormatting.GREEN)
				.component(), true);
			return;
		}

		NBTTagCompound tag = clipboardContent.copiedValues().orElse(null);
		if (paste && tag == null)
			return;
		if (!paste)
			tag = new NBTTagCompound();

		boolean anySuccess = false;
		boolean anyValid = false;
		for (BlockEntityBehaviour behaviour : smartBE.getAllBehaviours()) {
			if (!(behaviour instanceof ClipboardCloneable cc))
				continue;
			anyValid = true;
			String clipboardKey = cc.getClipboardKey();
			if (paste) {
				anySuccess |=
					cc.readFromClipboard(tag.getCompound(clipboardKey), player, event.getFace(), world.isRemote);
				continue;
			}
			NBTTagCompound compoundTag = new NBTTagCompound();
			boolean success = cc.writeToClipboard(compoundTag, event.getFace());
			anySuccess |= success;
			if (success)
				tag.put(clipboardKey, compoundTag);
		}

		if (smartBE instanceof ClipboardCloneable ccbe) {
			anyValid = true;
			String clipboardKey = ccbe.getClipboardKey();
			if (paste) {
				anySuccess |= ccbe.readFromClipboard(tag.getCompound(clipboardKey), player, event.getFace(),
					world.isRemote);
			} else {
				NBTTagCompound compoundTag = new NBTTagCompound();
				boolean success = ccbe.writeToClipboard(compoundTag, event.getFace());
				anySuccess |= success;
				if (success)
					tag.put(clipboardKey, compoundTag);
			}
		}

		if (!anyValid)
			return;

		((ICancellableEvent) event).setCanceled(true);
		if (event instanceof RightClickBlock rightClickBlock)
			rightClickBlock.setCancellationResult(InteractionResult.SUCCESS);

		if (world.isRemote)
			return;
		if (!anySuccess)
			return;

		player.displayClientMessage(CreateLang
			.translate(paste ? "clipboard.pasted_to" : "clipboard.copied_from", world.getBlockState(pos)
				.getBlock()
				.getName()
				.withStyle(EnumChatFormatting.WHITE))
			.style(EnumChatFormatting.GREEN)
			.component(), true);

		if (!paste) {
			clipboardContent = clipboardContent.setType(ClipboardType.WRITTEN);
			clipboardContent = clipboardContent.setCopiedValues(tag);
			itemStack.set(AllDataComponents.CLIPBOARD_CONTENT, clipboardContent);
		}
	}

}
