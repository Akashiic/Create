package com.simibubi.create.content.logistics.factoryBoard;

import java.util.UUID;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.utility.CreateLang;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.component.DataComponents;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.item.BlockItem;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.component.CustomData;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;

public class FactoryPanelBlockItem extends LogisticallyLinkedBlockItem {

	public FactoryPanelBlockItem(Block pBlock, ItemProperties pProperties) {
		super(pBlock, pProperties);
	}

	@Override
	public InteractionResult place(BlockPlaceContext pContext) {
		ItemStack stack = pContext.getItemInHand();

		if (!isTuned(stack)) {
			AllSoundEvents.DENY.playOnServer(pContext.getLevel(), pContext.getClickedPos());
			pContext.getPlayer()
				.displayClientMessage(CreateLang.translate("factory_panel.tune_before_placing")
					.component(), true);
			return InteractionResult.FAIL;
		}

		return super.place(pContext);
	}

	@Override
	protected boolean updateCustomBlockEntityTag(BlockPos pos, World level, EntityPlayer player, ItemStack stack,
		BlockState state) {
		return super.updateCustomBlockEntityTag(pos, level, player, fixCtrlCopiedStack(stack), state);
	}

	public static ItemStack fixCtrlCopiedStack(ItemStack stack) {
		// Salvage frequency data from one of the panel slots
		if (isTuned(stack) && networkFromStack(stack) == null) {
			NBTTagCompound bet = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
			UUID frequency = UUID.randomUUID();

			for (PanelSlot slot : PanelSlot.values()) {
				NBTTagCompound panelTag = bet.getCompound(CreateLang.asId(slot.name()));
				if (panelTag.hasUUID("Freq"))
					frequency = panelTag.getUUID("Freq");
			}

			bet = new NBTTagCompound();
			bet.putUUID("Freq", frequency);

			ModernBlockEntity.addEntityType(bet, ((IBE<?>) ((BlockItem) stack.getItem()).getBlock()).getBlockEntityType());
			stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(bet));
		}

		return stack;
	}

}
