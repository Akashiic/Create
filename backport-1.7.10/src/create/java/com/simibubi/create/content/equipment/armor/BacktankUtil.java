package com.simibubi.create.content.equipment.armor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllEnchantments;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.AllTags;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.foundation.utility.DistExecutor;
import com.simibubi.create.infrastructure.config.AllConfigs;

import cpw.mods.fml.relauncher.Side;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.client.Minecraft;
import com.akashic.modern.core.Holder;
import com.akashic.modern.network.chat.CommonComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.network.protocol.game.ClientboundSetSubtitleTextPacket;
import com.akashic.modern.network.protocol.game.ClientboundSetTitleTextPacket;
import com.akashic.modern.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.util.Mth;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.item.enchantment.ItemEnchantments;

public class BacktankUtil {

	private static final List<Function<EntityLivingBase, List<ItemStack>>> BACKTANK_SUPPLIERS = new ArrayList<>();

	static {
		addBacktankSupplier(entity -> {
			List<ItemStack> stacks = new ArrayList<>();
			for (ItemStack itemStack : entity.getArmorSlots())
				if (AllTags.AllItemTags.PRESSURIZED_AIR_SOURCES.matches(itemStack))
					stacks.add(itemStack);

			return stacks;
		});
	}

	public static List<ItemStack> getAllWithAir(EntityLivingBase entity) {
		List<ItemStack> all = new ArrayList<>();

		for (Function<EntityLivingBase, List<ItemStack>> supplier : BACKTANK_SUPPLIERS) {
			List<ItemStack> result = supplier.apply(entity);

			for (ItemStack stack : result)
				if (hasAirRemaining(stack))
					all.add(stack);
		}

		// Sort with ascending order (we want to prioritize the most empty so things actually run out)
		all.sort((a, b) -> Float.compare(getAir(a), getAir(b)));

		return all;
	}

	public static boolean hasAirRemaining(ItemStack backtank) {
		return getAir(backtank) > 0;
	}

	public static int getAir(ItemStack backtank) {
		return Math.min(backtank.getOrDefault(AllDataComponents.BACKTANK_AIR, 0), maxAir(backtank));
	}

	public static void consumeAir(EntityLivingBase entity, ItemStack backtank, int i) {
		int maxAir = maxAir(backtank);
		int air = getAir(backtank);
		int newAir = Math.max(air - i, 0);
		backtank.set(AllDataComponents.BACKTANK_AIR, Math.min(newAir, maxAir));

		if (!(entity instanceof EntityPlayerMP player))
			return;

		sendWarning(player, air, newAir, maxAir / 10f);
		sendWarning(player, air, newAir, 1);
	}

	private static void sendWarning(EntityPlayerMP player, float air, float newAir, float threshold) {
		if (newAir > threshold)
			return;
		if (air <= threshold)
			return;

		boolean depleted = threshold == 1;
		MutableComponent component = CreateLang.translateDirect(depleted ? "backtank.depleted" : "backtank.low");

		AllSoundEvents.DENY.play(player.level(), null, player.blockPosition(), 1, 1.25f);
		AllSoundEvents.STEAM.play(player.level(), null, player.blockPosition(), .5f, .5f);

		player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 40, 10));
		player.connection.send(new ClientboundSetSubtitleTextPacket(
			Component.literal("\u26A0 ").withStyle(depleted ? EnumChatFormatting.RED : EnumChatFormatting.GOLD)
				.append(component.withStyle(EnumChatFormatting.GRAY))));
		player.connection.send(new ClientboundSetTitleTextPacket(CommonComponents.EMPTY));
	}

	public static int maxAir(ItemStack backtank) {
		int enchantLevel = 0;
		ItemEnchantments enchants = backtank.getTagEnchantments();
		for (Entry<Holder<Enchantment>> entry : enchants.entrySet()) {
			if (entry.getKey().is(AllEnchantments.CAPACITY)) {
				enchantLevel = entry.getIntValue();
				break;
			}
		}
		return maxAir(enchantLevel);
	}

	public static int maxAir(int enchantLevel) {
		return AllConfigs.server().equipment.airInBacktank.get()
			+ AllConfigs.server().equipment.enchantedBacktankCapacity.get() * enchantLevel;
	}

	public static int maxAirWithoutEnchants() {
		return AllConfigs.server().equipment.airInBacktank.get();
	}

	public static boolean canAbsorbDamage(EntityLivingBase entity, int usesPerTank) {
		if (usesPerTank == 0)
			return true;
		if (entity instanceof EntityPlayer && ((EntityPlayer) entity).isCreative())
			return true;
		List<ItemStack> backtanks = getAllWithAir(entity);
		if (backtanks.isEmpty())
			return false;
		int cost = Math.max(maxAirWithoutEnchants() / usesPerTank, 1);
		consumeAir(entity, backtanks.getFirst(), cost);
		return true;
	}

	// For Air-using tools

	public static boolean isBarVisible(ItemStack stack, int usesPerTank) {
		if (usesPerTank == 0)
			return false;
		EntityPlayer player = DistExecutor.unsafeCallWhenOn(Side.CLIENT, () -> () -> Minecraft.getMinecraft().thePlayer);
		if (player == null)
			return false;
		List<ItemStack> backtanks = getAllWithAir(player);
		if (backtanks.isEmpty())
			return stack.isDamaged();
		return true;
	}

	public static int getBarWidth(ItemStack stack, int usesPerTank) {
		if (usesPerTank == 0)
			return 13;
		EntityPlayer player = DistExecutor.unsafeCallWhenOn(Side.CLIENT, () -> () -> Minecraft.getMinecraft().thePlayer);
		if (player == null)
			return 13;

		List<ItemStack> backtanks = getAllWithAir(player);

		if (backtanks.isEmpty())
			return Math.round(13.0F - (float) stack.getDamageValue() / stack.getMaxDamage() * 13.0F);

		if (backtanks.size() == 1)
			return backtanks.getFirst()
				.getItem()
				.getBarWidth(backtanks.getFirst());

		// If there is more than one backtank, average the bar widths.
		int sumBarWidth = backtanks.stream()
			.map(backtank -> backtank.getItem()
				.getBarWidth(backtank))
			.reduce(0, Integer::sum);

		return Math.round((float) sumBarWidth / backtanks.size());
	}

	public static int getBarColor(ItemStack stack, int usesPerTank) {
		if (usesPerTank == 0)
			return 0;
		EntityPlayer player = DistExecutor.unsafeCallWhenOn(Side.CLIENT, () -> () -> Minecraft.getMinecraft().thePlayer);
		if (player == null)
			return 0;
		List<ItemStack> backtanks = getAllWithAir(player);

		// Fallback colour
		if (backtanks.isEmpty())
			return Mth.hsvToRgb(Math.max(0.0F, 1.0F - (float) stack.getDamageValue() / stack.getMaxDamage()) / 3.0F,
				1.0F, 1.0F);

		// Just return the "first" backtank for the bar color since that's the one we are consuming from
		return backtanks.get(0)
			.getItem()
			.getBarColor(backtanks.get(0));
	}

	/**
	 * Use this method to add custom entry points to the backtank item stack supplier, e.g. getting them from custom
	 * slots or items.
	 */
	public static void addBacktankSupplier(Function<EntityLivingBase, List<ItemStack>> supplier) {
		BACKTANK_SUPPLIERS.add(supplier);
	}
}
