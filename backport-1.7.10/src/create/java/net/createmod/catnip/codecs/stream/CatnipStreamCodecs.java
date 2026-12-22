package net.createmod.catnip.codecs.stream;

import java.util.function.Function;

import io.netty.buffer.ByteBuf;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.Vec3i;
import com.akashic.modern.core.registries.Registries;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTBase;
import com.akashic.modern.network.FriendlyByteBuf;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Mirror;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.block.state.BlockState;
import net.minecraftforge.fluids.Fluid;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

public interface CatnipStreamCodecs {
	StreamCodec<ByteBuf, Character> CHAR = new StreamCodec<>() {
		public Character decode(ByteBuf buffer) {
			return buffer.readChar();
		}

		public void encode(ByteBuf buffer, Character value) {
			buffer.writeChar(value);
		}
	};

	StreamCodec<ByteBuf, Vec3> VEC3 = new StreamCodec<>() {
		@Override
		public Vec3 decode(ByteBuf buffer) {
			return new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
		}

		@Override
		public void encode(ByteBuf buffer, Vec3 value) {
			buffer.writeDouble(value.x);
			buffer.writeDouble(value.y);
			buffer.writeDouble(value.z);
		}
	};

	StreamCodec<ByteBuf, Vec3i> VEC3I = new StreamCodec<>() {
		@Override
		public Vec3i decode(ByteBuf buffer) {
			return new Vec3i(buffer.readInt(), buffer.readInt(), buffer.readInt());
		}

		@Override
		public void encode(ByteBuf buffer, Vec3i value) {
			buffer.writeInt(value.getX());
			buffer.writeInt(value.getY());
			buffer.writeInt(value.getZ());
		}
	};

	StreamCodec<FriendlyByteBuf, NBTTagList> COMPOUND_LIST_TAG = new StreamCodec<>() {
		@Override
		public NBTTagList decode(FriendlyByteBuf buffer) {
			NBTTagList list = new NBTTagList();
			for (NBTBase tag : buffer.readList(COMPOUND_AS_TAG)) list.appendTag(tag);
			return list;
		}

		@Override
		public void encode(FriendlyByteBuf buffer, NBTTagList value) {
			java.util.List<NBTBase> tags = new java.util.ArrayList<>();
			for (int i = 0; i < value.tagCount(); i++) tags.add(value.getCompoundTagAt(i));
			buffer.writeCollection(tags, COMPOUND_AS_TAG);
		}
	};

	StreamCodec<RegistryFriendlyByteBuf, Holder<Fluid>> HOLDER_FLUID = ByteBufCodecs.holderRegistry(Registries.FLUID);
	StreamCodec<RegistryFriendlyByteBuf, Fluid> FLUID = ByteBufCodecs.registry(Registries.FLUID);

	StreamCodec<ByteBuf, NBTBase> COMPOUND_AS_TAG = ByteBufCodecs.COMPOUND_TAG.map(Function.identity(), tag -> (NBTTagCompound) tag);
	StreamCodec<ByteBuf, BlockState> BLOCK_STATE = BlockState.STREAM_CODEC;
	StreamCodec<ByteBuf, BlockPos> NULLABLE_BLOCK_POS = CatnipStreamCodecBuilders.nullable(BlockPos.STREAM_CODEC);
	StreamCodec<ByteBuf, Direction.Axis> AXIS = CatnipStreamCodecBuilders.ofEnum(Direction.Axis.class);
	StreamCodec<ByteBuf, Rotation> ROTATION = CatnipStreamCodecBuilders.ofEnum(Rotation.class);
	StreamCodec<ByteBuf, Mirror> MIRROR = CatnipStreamCodecBuilders.ofEnum(Mirror.class);

	// optimization: 2 values, use bool instead of ofEnum
	StreamCodec<ByteBuf, InteractionHand> HAND = ByteBufCodecs.BOOL.map(
		value -> value ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND,
		hand -> hand == InteractionHand.MAIN_HAND
	);

	StreamCodec<ByteBuf, BlockHitResult> BLOCK_HIT_RESULT = StreamCodec.composite(
		ByteBufCodecs.BOOL, i -> i.getType() == HitResult.Type.MISS,
		CatnipStreamCodecs.VEC3, HitResult::getLocation,
		Direction.STREAM_CODEC, BlockHitResult::getDirection,
		BlockPos.STREAM_CODEC, BlockHitResult::getBlockPos,
		ByteBufCodecs.BOOL, BlockHitResult::isInside,
		(miss, location, direction, blockPos, isInside) ->
			miss ? BlockHitResult.miss(location, direction, blockPos) :
				new BlockHitResult(location, direction, blockPos, isInside)
	);
}
