package net.createmod.catnip.nbt;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

import javax.annotation.Nullable;

import net.createmod.catnip.codecs.CatnipCodecUtils;
import net.createmod.catnip.components.ComponentProcessors;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.chat.Component;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.tags.BlockTags;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.entity.SignText;
import com.akashic.modern.world.level.block.entity.SpawnerBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public final class NBTProcessors {
	private static final Map<BlockEntityType<?>, UnaryOperator<NBTTagCompound>> processors = new HashMap<>();
	private static final Map<BlockEntityType<?>, UnaryOperator<NBTTagCompound>> survivalProcessors = new HashMap<>();

	public static synchronized void addProcessor(BlockEntityType<?> type, UnaryOperator<NBTTagCompound> processor) {
		processors.put(type, processor);
	}

	public static synchronized void addSurvivalProcessor(BlockEntityType<?> type, UnaryOperator<NBTTagCompound> processor) {
		survivalProcessors.put(type, processor);
	}

	// Triggered by block tag, not BE type
	private static final UnaryOperator<NBTTagCompound> signProcessor = data -> {
		for (String key : List.of("front_text", "back_text")) {
			SignText text = CatnipCodecUtils.decode(SignText.DIRECT_CODEC, data.getCompound(key))
				.orElse(null);

			if (text != null) {
				for (Component component : text.getMessages(false)) {
					if (textComponentHasClickEvent(component))
						return null;
				}
			}
		}
		if (data.contains("front_item") || data.contains("back_item"))
			return null; // "Amendments" compat: sign data contains itemstacks
		return data;
	};

	public static UnaryOperator<NBTTagCompound> itemProcessor(String tagKey) {
		return data -> {
			NBTTagCompound compound = data.getCompound(tagKey);
			if (!compound.contains("components", 10))
				return data;
			NBTTagCompound itemComponents = compound.getCompound("components");
			HashSet<String> keys = new HashSet<>(itemComponents.getAllKeys());
			for (String key : keys) {
				DataComponentType<?> type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(new ResourceLocation(key));
				if (type != null && ComponentProcessors.isUnsafeItemComponent(type))
					itemComponents.remove(key);
			}
			if (itemComponents.isEmpty())
				compound.remove("components");
			return data;
		};
	}

	public static boolean textComponentHasClickEvent(Component component) {
		for (Component sibling : component.getSiblings()) {
			if (textComponentHasClickEvent(sibling)) {
				return true;
			}
		}
		return component.getStyle().getClickEvent() != null;
	}

	private NBTProcessors() {
	}

	@Nullable
	public static NBTTagCompound process(BlockState state, TileEntity blockEntity, @Nullable NBTTagCompound compound, boolean survival) {
		if (compound == null)
			return null;
		BlockEntityType<?> type = blockEntity.getType();
		if (survival && survivalProcessors.containsKey(type))
			compound = survivalProcessors.get(type).apply(compound);
		if (compound != null && processors.containsKey(type))
			return processors.get(type).apply(compound);
		if (blockEntity instanceof SpawnerBlockEntity)
			return compound;
		if (state.is(BlockTags.ALL_SIGNS))
			return signProcessor.apply(compound);
		if (blockEntity.onlyOpCanSetNbt())
			return null;
		return compound;
	}
}
