package com.simibubi.create.content.schematics;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.zip.GZIPInputStream;

import org.apache.logging.log4j.Logger;

import org.apache.logging.log4j.LogManager;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.schematics.client.SchematicEditScreen;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.foundation.utility.CreatePaths;

import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.util.EnumChatFormatting;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.registries.Registries;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.nbt.NbtAccounter;
import com.akashic.modern.nbt.NbtIo;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.InteractionResultHolder;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.TooltipFlag;
import com.akashic.modern.world.item.context.UseOnContext;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.Mirror;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;

public class SchematicItem extends ModernItem {

	private static final Logger LOGGER = LogManager.getLogger();

	public SchematicItem(ItemProperties properties) {
		super(properties);
	}

	public static ItemStack create(World level, String schematic, String owner) {
		ItemStack blueprint = AllItems.SCHEMATIC.asStack();

		blueprint.set(AllDataComponents.SCHEMATIC_DEPLOYED, false);
		blueprint.set(AllDataComponents.SCHEMATIC_OWNER, owner);
		blueprint.set(AllDataComponents.SCHEMATIC_FILE, schematic);
		blueprint.set(AllDataComponents.SCHEMATIC_ANCHOR, BlockPos.ZERO);
		blueprint.set(AllDataComponents.SCHEMATIC_ROTATION, Rotation.NONE);
		blueprint.set(AllDataComponents.SCHEMATIC_MIRROR, Mirror.NONE);

		writeSize(level, blueprint);
		return blueprint;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
		if (stack.has(AllDataComponents.SCHEMATIC_FILE)) {
			tooltip.add(Component.literal(EnumChatFormatting.GOLD + stack.get(AllDataComponents.SCHEMATIC_FILE)));
		} else {
			tooltip.add(CreateLang.translateDirect("schematic.invalid").withStyle(EnumChatFormatting.RED));
		}
		super.appendHoverText(stack, context, tooltip, flagIn);
	}

	public static void writeSize(World level, ItemStack blueprint) {
		StructureTemplate t = loadSchematic(level, blueprint);
		blueprint.set(AllDataComponents.SCHEMATIC_BOUNDS, t.getSize());
		SchematicInstances.clearHash(blueprint);
	}

	public static StructurePlaceSettings getSettings(ItemStack blueprint) {
		return getSettings(blueprint, true);
	}

	public static StructurePlaceSettings getSettings(ItemStack blueprint, boolean processNBT) {
		StructurePlaceSettings settings = new StructurePlaceSettings();
		settings.setRotation(blueprint.getOrDefault(AllDataComponents.SCHEMATIC_ROTATION, Rotation.NONE));
		settings.setMirror(blueprint.getOrDefault(AllDataComponents.SCHEMATIC_MIRROR, Mirror.NONE));
		if (processNBT)
			settings.addProcessor(SchematicProcessor.INSTANCE);
		return settings;
	}

	public static StructureTemplate loadSchematic(World level, ItemStack blueprint) {
		StructureTemplate t = new StructureTemplate();
		String owner = blueprint.get(AllDataComponents.SCHEMATIC_OWNER);
		String schematic = blueprint.get(AllDataComponents.SCHEMATIC_FILE);

		if (owner == null || schematic == null || !schematic.endsWith(".nbt"))
			return t;

		Path dir;
		Path file;

		if (!level.isRemote) {
			dir = CreatePaths.UPLOADED_SCHEMATICS_DIR;
			file = Paths.get(owner, schematic);
		} else {
			dir = CreatePaths.SCHEMATICS_DIR;
			file = Paths.get(schematic);
		}

		Path path = dir.resolve(file).normalize();
		if (!path.startsWith(dir))
			return t;

		try (DataInputStream stream = new DataInputStream(new BufferedInputStream(
			new GZIPInputStream(Files.newInputStream(path, StandardOpenOption.READ))))) {
			NBTTagCompound nbt = NbtIo.read(stream, NbtAccounter.create(0x20000000L));
			t.load(level.holderLookup(Registries.BLOCK), nbt);
		} catch (IOException e) {
			LOGGER.warn("Failed to read schematic", e);
		}

		return t;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() != null && !onItemUse(context.getPlayer(), context.getHand()))
			return super.useOn(context);
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(World worldIn, EntityPlayer playerIn, InteractionHand handIn) {
		if (!onItemUse(playerIn, handIn))
			return super.use(worldIn, playerIn, handIn);
		return new InteractionResultHolder<>(InteractionResult.SUCCESS, playerIn.getItemInHand(handIn));
	}

	private boolean onItemUse(EntityPlayer player, InteractionHand hand) {
		if (!player.isShiftKeyDown() || hand != InteractionHand.MAIN_HAND)
			return false;
		if (!player.getItemInHand(hand).has(AllDataComponents.SCHEMATIC_FILE))
			return false;
		if (!player.level().isRemote)
			return true;
		CatnipServices.PLATFORM.executeOnClientOnly(() -> this::displayBlueprintScreen);
		return true;
	}

	@SideOnly(Side.CLIENT)
	protected void displayBlueprintScreen() {
		ScreenOpener.open(new SchematicEditScreen());
	}

}
