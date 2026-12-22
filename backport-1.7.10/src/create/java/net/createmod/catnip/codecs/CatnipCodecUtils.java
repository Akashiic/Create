package net.createmod.catnip.codecs;

import java.util.Optional;

import javax.annotation.Nullable;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;

import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.nbt.NbtOps;
import net.minecraft.nbt.NBTBase;
import com.akashic.modern.resources.RegistryOps;

public interface CatnipCodecUtils {
	// Decode and return Optional<T>
	static <T> Optional<T> decode(Codec<T> codec, NBTBase tag) {
		return decode(codec, NbtOps.INSTANCE, tag);
	}

	static <T> Optional<T> decode(Codec<T> codec, NBTBase tag) {
		return decode(codec, RegistryOps.create(NbtOps.INSTANCE), tag);
	}

	static <T, S> Optional<T> decode(Codec<T> codec, DynamicOps<S> ops, S s) {
		return codec.decode(ops, s).result().map(Pair::getFirst);
	}

	// Decode and return @Nullable T
	static <T> @Nullable T decodeOrNull(Codec<T> codec, NBTBase tag) {
		return decodeOrNull(codec, NbtOps.INSTANCE, tag);
	}

	static <T> @Nullable T decodeOrNull(Codec<T> codec, NBTBase tag) {
		return decodeOrNull(codec, RegistryOps.create(NbtOps.INSTANCE), tag);
	}

	static <T, S> @Nullable T decodeOrNull(Codec<T> codec, DynamicOps<S> ops, S s) {
		return codec.decode(ops, s).mapOrElse(Pair::getFirst, e -> null);
	}

	// Encode and return Optional<NBTBase>
	static <T> Optional<NBTBase> encode(Codec<T> codec, T t) {
		return encode(codec, NbtOps.INSTANCE, t);
	}

	static <T> Optional<NBTBase> encode(Codec<T> codec, T t) {
		return encode(codec, RegistryOps.create(NbtOps.INSTANCE), t);
	}

	static <T, S> Optional<S> encode(Codec<T> codec, DynamicOps<S> ops, T t) {
		return codec.encodeStart(ops, t).result();
	}
}
