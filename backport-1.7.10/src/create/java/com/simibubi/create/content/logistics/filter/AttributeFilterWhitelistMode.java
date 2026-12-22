package com.simibubi.create.content.logistics.filter;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.lang.Lang;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.util.StringRepresentable;

public enum AttributeFilterWhitelistMode implements StringRepresentable {
	WHITELIST_DISJ, WHITELIST_CONJ, BLACKLIST;

	public static final Codec<AttributeFilterWhitelistMode> CODEC = StringRepresentable.fromValues(AttributeFilterWhitelistMode::values);
	public static final StreamCodec<ByteBuf, AttributeFilterWhitelistMode> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(AttributeFilterWhitelistMode.class);

	@Override
	public String getSerializedName() {
		return Lang.asId(name());
	}
}
