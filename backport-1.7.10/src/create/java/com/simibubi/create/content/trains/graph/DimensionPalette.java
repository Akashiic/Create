package com.simibubi.create.content.trains.graph;

import java.util.ArrayList;
import java.util.List;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.nbt.NBTHelper;
import com.akashic.modern.core.registries.Registries;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTBase;
import com.akashic.modern.network.FriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.resources.ResourceKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class DimensionPalette {
	public static final StreamCodec<ByteBuf, DimensionPalette> STREAM_CODEC = CatnipStreamCodecBuilders.list(ResourceKey.streamCodec(Registries.DIMENSION))
		.map(DimensionPalette::new, i -> i.gatheredDims);

	private final List<ResourceKey<World>> gatheredDims;

	public DimensionPalette() {
		gatheredDims = new ArrayList<>();
	}

	public DimensionPalette(List<ResourceKey<World>> gatheredDims) {
		this.gatheredDims = gatheredDims;
	}

	public int encode(ResourceKey<World> dimension) {
		int indexOf = gatheredDims.indexOf(dimension);
		if (indexOf == -1) {
			indexOf = gatheredDims.size();
			gatheredDims.add(dimension);
		}
		return indexOf;
	}

	public ResourceKey<World> decode(int index) {
		if (gatheredDims.size() <= index || index < 0)
			return World.OVERWORLD;
		return gatheredDims.get(index);
	}

	public void send(FriendlyByteBuf buffer) {
		buffer.writeInt(gatheredDims.size());
		gatheredDims.forEach(rk -> buffer.writeResourceLocation(rk.location()));
	}

	public static DimensionPalette receive(FriendlyByteBuf buffer) {
		DimensionPalette palette = new DimensionPalette();
		int length = buffer.readInt();
		for (int i = 0; i < length; i++)
			palette.gatheredDims.add(ResourceKey.create(Registries.DIMENSION, buffer.readResourceLocation()));
		return palette;
	}

	public void write(NBTTagCompound tag) {
		tag.put("DimensionPalette", NBTHelper.writeCompoundList(gatheredDims, rk -> {
			NBTTagCompound c = new NBTTagCompound();
			c.putString("Id", rk.location()
				.toString());
			return c;
		}));
	}

	public static DimensionPalette read(NBTTagCompound tag) {
		DimensionPalette palette = new DimensionPalette();
		NBTHelper.iterateCompoundList(tag.getList("DimensionPalette", NBTBase.TAG_COMPOUND), c -> palette.gatheredDims
			.add(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(c.getString("Id")))));
		return palette;
	}

}
