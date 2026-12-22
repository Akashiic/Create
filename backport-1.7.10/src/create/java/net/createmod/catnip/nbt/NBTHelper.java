package net.createmod.catnip.nbt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import javax.annotation.Nullable;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.Vec3i;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import com.akashic.modern.nbt.NbtUtils;
import net.minecraft.nbt.NBTBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.item.ItemStacks;

public class NBTHelper {

	public static void putMarker(NBTTagCompound nbt, String marker) {
		nbt.putBoolean(marker, true);
	}

	// Backwards compatible with 1.20
	public static BlockPos readBlockPos(NBTTagCompound nbt, String key) {
		Optional<BlockPos> pos = NbtUtils.readBlockPos(nbt, key);
		if (pos.isPresent())
			return pos.get();
		NBTTagCompound oldTag = nbt.getCompound(key);
		return new BlockPos(oldTag.getInt("X"), oldTag.getInt("Y"), oldTag.getInt("Z"));
	}

	public static <T extends Enum<?>> T readEnum(NBTTagCompound nbt, String key, Class<T> enumClass) {
		T[] enumConstants = enumClass.getEnumConstants();
		if (enumConstants == null)
			throw new IllegalArgumentException("Non-Enum class passed to readEnum: " + enumClass.getName());
		if (nbt.contains(key, NBTBase.TAG_STRING)) {
			String name = nbt.getString(key);
			for (T t : enumConstants) {
				if (t.name()
					.equals(name))
					return t;
			}
		}
		return enumConstants[0];
	}

	public static <T extends Enum<?>> void writeEnum(NBTTagCompound nbt, String key, T enumConstant) {
		nbt.putString(key, enumConstant.name());
	}

	public static <T> NBTTagList writeCompoundList(Iterable<T> list, Function<T, NBTTagCompound> serializer) {
		NBTTagList listNBT = new NBTTagList();
		list.forEach(t -> {
			NBTTagCompound apply = serializer.apply(t);
			if (apply == null)
				return;
			listNBT.add(apply);
		});
		return listNBT;
	}

	public static <T> List<T> readCompoundList(NBTTagList listNBT, Function<NBTTagCompound, T> deserializer) {
		List<T> list = new ArrayList<>(listNBT.size());
		listNBT.forEach(inbt -> list.add(deserializer.apply((NBTTagCompound) inbt)));
		return list;
	}

	public static void iterateCompoundList(NBTTagList listNBT, Consumer<NBTTagCompound> consumer) {
		listNBT.forEach(inbt -> consumer.accept((NBTTagCompound) inbt));
	}

	public static NBTTagList writeItemList(Iterable<ItemStack> stacks) {
		NBTTagList listNBT = new NBTTagList();
		for (ItemStack stack : stacks)
			listNBT.add(stack.saveOptional());
		return listNBT;
	}

	public static List<ItemStack> readItemList(NBTTagList stacks) {
		List<ItemStack> list = new ArrayList<>();
		for (int i = 0; i < stacks.size(); i++)
			list.add(i, ItemStacks.parseOptional(stacks.getCompound(i)));
		return list;
	}

	public static NBTTagList writeAABB(AABB bb) {
		NBTTagList bbtag = new NBTTagList();
		bbtag.add(new NBTTagFloat((float) bb.minX));
		bbtag.add(new NBTTagFloat((float) bb.minY));
		bbtag.add(new NBTTagFloat((float) bb.minZ));
		bbtag.add(new NBTTagFloat((float) bb.maxX));
		bbtag.add(new NBTTagFloat((float) bb.maxY));
		bbtag.add(new NBTTagFloat((float) bb.maxZ));
		return bbtag;
	}

	@Nullable
	public static AABB readAABB(NBTTagList bbTag) {
		if (bbTag.isEmpty())
			return null;
		return new AABB(bbTag.getFloat(0), bbTag.getFloat(1), bbTag.getFloat(2), bbTag.getFloat(3),
			bbTag.getFloat(4), bbTag.getFloat(5));
	}

	public static NBTTagList writeVec3i(Vec3i vec) {
		NBTTagList tag = new NBTTagList();
		tag.add(new NBTTagInt(vec.getX()));
		tag.add(new NBTTagInt(vec.getY()));
		tag.add(new NBTTagInt(vec.getZ()));
		return tag;
	}

	public static Vec3i readVec3i(NBTTagList tag) {
		return new Vec3i(tag.getInt(0), tag.getInt(1), tag.getInt(2));
	}

	public static NBTBase getINBT(NBTTagCompound nbt, String id) {
		NBTBase inbt = nbt.get(id);
		if (inbt != null)
			return inbt;
		return new NBTTagCompound();
	}

	public static NBTTagCompound intToCompound(int i) {
		NBTTagCompound compoundTag = new NBTTagCompound();
		compoundTag.putInt("V", i);
		return compoundTag;
	}

	public static int intFromCompound(NBTTagCompound compoundTag) {
		return compoundTag.getInt("V");
	}

	public static void writeResourceLocation(NBTTagCompound nbt, String key, ResourceLocation location) {
		nbt.putString(key, location.toString());
	}

	public static ResourceLocation readResourceLocation(NBTTagCompound nbt, String key) {
		return new ResourceLocation(nbt.getString(key));
	}

}
