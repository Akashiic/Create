package com.simibubi.create.foundation;

import java.util.List;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.clipboard.ClipboardEntry;

import net.createmod.catnip.codecs.CatnipCodecUtils;
import net.createmod.catnip.nbt.NBTProcessors;
import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTBase;
import com.akashic.modern.network.chat.Component;
import net.minecraft.util.ResourceLocation;
import com.akashic.modern.server.network.Filterable;
import com.akashic.modern.world.item.Items;
import com.akashic.modern.world.item.component.WrittenBookContent;
import com.akashic.modern.world.level.block.entity.BlockEntityType;

public class CreateNBTProcessors {
	public static void register() {
		NBTProcessors.addProcessor(BlockEntityType.LECTERN, data -> {
			if (!data.contains("Book", NBTBase.TAG_COMPOUND))
				return data;
			NBTTagCompound book = data.getCompound("Book");

			// Writable books can't have click events, so they're safe to keep
			ResourceLocation writableBookResource = BuiltInRegistries.ITEM.getKey(Items.WRITABLE_BOOK);
			if (writableBookResource != BuiltInRegistries.ITEM.getDefaultKey() && book.getString("id").equals(writableBookResource.toString()))
				return data;

			WrittenBookContent bookContent = CatnipCodecUtils.decodeOrNull(WrittenBookContent.CODEC, book);
			if (bookContent == null)
				return data;

			for (Filterable<Component> page : bookContent.pages()) {
				if (NBTProcessors.textComponentHasClickEvent(page.get(false)))
					return null;
			}

			return data;
		});

		NBTProcessors.addProcessor(AllBlockEntityTypes.CLIPBOARD.get(), CreateNBTProcessors::clipboardProcessor);

		NBTProcessors.addProcessor(AllBlockEntityTypes.CREATIVE_CRATE.get(), NBTProcessors.itemProcessor("Filter"));
	}

	public static NBTTagCompound clipboardProcessor(NBTTagCompound data) {
		DataComponentMap components = CatnipCodecUtils.decodeOrNull(DataComponentMap.CODEC, data.getCompound("components"));
		if (components == null)
			return data;

		ClipboardContent content = components.get(AllDataComponents.CLIPBOARD_CONTENT);
		if (content == null)
			return data;

		for (List<ClipboardEntry> entries : content.pages()) {
			for (ClipboardEntry entry : entries) {
				if (NBTProcessors.textComponentHasClickEvent(entry.text))
					return null;
			}
		}

		return data;
	}
}
