package com.simibubi.create.content.equipment.wrench;

import java.util.function.Consumer;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.AllTags;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.WorldServer;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;
import com.akashic.modern.neoforge.event.entity.player.AttackEntityEvent;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.ModernItem;
import com.akashic.modern.world.level.block.BlockLogic;

public class WrenchItem extends ModernItem {

	public WrenchItem(ItemProperties properties) {
		super(properties);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(SimpleCustomRenderer.create(this, new WrenchItemRenderer()));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		EntityPlayer player = context.getPlayer();
		if (player == null || !player.mayBuild())
			return super.useOn(context);

		BlockState state = context.getLevel()
			.getBlockState(context.getClickedPos());
		Block block = state.getBlock();

		if (!(block instanceof IWrenchable actor)) {
			if (player.isShiftKeyDown() && canWrenchPickup(state))
				return onItemUseOnOther(context);
			return super.useOn(context);
		}

		if (player.isShiftKeyDown())
			return actor.onSneakWrenched(state, context);
		return actor.onWrenched(state, context);
	}

	private boolean canWrenchPickup(BlockState state) {
		return AllTags.AllBlockTags.WRENCH_PICKUP.matches(state);
	}

	private InteractionResult onItemUseOnOther(UseOnContext context) {
		EntityPlayer player = context.getPlayer();
		World world = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = world.getBlockState(pos);
		if (!(world instanceof WorldServer))
			return InteractionResult.SUCCESS;
		if (player != null && !player.isCreative())
			BlockLogic.getDrops(state, (WorldServer) world, pos, world.getBlockEntity(pos), player, context.getItemInHand())
				.forEach(itemStack -> player.getInventory().placeItemBackInInventory(itemStack));
		state.spawnAfterBreak((WorldServer) world, pos, ItemStacks.EMPTY, true);
		world.destroyBlock(pos, false);
		AllSoundEvents.WRENCH_REMOVE.playOnServer(world, pos, 1, Create.RANDOM.nextFloat() * .5f + .5f);
		return InteractionResult.SUCCESS;
	}

	public static void wrenchInstaKillsMinecarts(AttackEntityEvent event) {
		Entity target = event.getTarget();
		if (!(target instanceof EntityMinecart minecart))
			return;
		EntityPlayer player = event.getEntity();
		ItemStack heldItem = player.getMainHandItem();
		if (!AllItems.WRENCH.isIn(heldItem))
			return;
		if (player.isCreative())
			return;
		minecart.hurt(minecart.damageSources().playerAttack(player), 100);
	}
}
