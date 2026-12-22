package com.simibubi.create.content.materials;

import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResultHolder;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.ModernItem;

public class ExperienceNuggetItem extends ModernItem {

	public ExperienceNuggetItem(ItemProperties pProperties) {
		super(pProperties);
	}

	@Override
	public boolean isFoil(ItemStack pStack) {
		return true;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(World pLevel, EntityPlayer pPlayer, InteractionHand pUsedHand) {
		ItemStack itemInHand = pPlayer.getItemInHand(pUsedHand);
		if (pLevel.isRemote) {
			pLevel.playSound(pPlayer, pPlayer.blockPosition(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.PLAYERS,
				.5f, 1);
			return InteractionResultHolder.consume(itemInHand);
		}

		int amountUsed = pPlayer.isShiftKeyDown() ? 1 : itemInHand.getCount();
		int total = Mth.ceil(3f * amountUsed);
		int maxOrbs = amountUsed == 1 ? 1 : 5;
		int valuePer = Math.max(1, 1 + total / maxOrbs);

		for (int i = 0; i < maxOrbs; i++) {
			int value = Math.min(valuePer, total - i * valuePer);
			if (value == 0)
				continue;

			Vec3 offset = VecHelper.offsetRandomly(Vec3.ZERO, pLevel.rand, 1)
				.normalize();
			Vec3 look = pPlayer.getLookAngle();
			Vec3 motion = look.scale(0.2)
				.add(0, 0.2, 0)
				.add(offset.scale(.1));
			Vec3 cross = look.cross(VecHelper.rotate(new Vec3(-.75f, 0, 0), -pPlayer.getYRot(), Axis.Y));

			Vec3 global = offset.add(pPlayer.getPositionAt(1));
			global = pPlayer.getEyePosition()
				.add(look.scale(.5f))
				.add(cross);
			EntityXPOrb xp = new EntityXPOrb(pLevel, global.x, global.y, global.z, value);
			xp.setDeltaMovement(motion);
			pLevel.addFreshEntity(xp);
		}

		itemInHand.shrink(amountUsed);
		if (!itemInHand.isEmpty())
			return InteractionResultHolder.success(itemInHand);

		pPlayer.setItemInHand(pUsedHand, ItemStacks.EMPTY);
		return InteractionResultHolder.consume(itemInHand);
	}

}
