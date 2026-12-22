package com.simibubi.create.content.kinetics.mechanicalArm;

import javax.annotation.Nullable;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.contraptions.StructureTransform;

import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.nbt.NBTHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.nbt.NbtUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.capabilities.BlockCapabilityCache;
import com.akashic.modern.neoforge.capabilities.Capabilities;
import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.neoforge.items.ItemHandlerHelper;
import com.akashic.modern.world.item.ItemStacks;

public class ArmInteractionPoint {

	protected final ArmInteractionPointType type;
	protected World level;
	protected final BlockPos pos;
	protected Mode mode = Mode.DEPOSIT;

	protected BlockState cachedState;
	protected BlockCapabilityCache<IItemHandler, Direction> cachedHandler;
	protected ArmAngleTarget cachedAngles;

	public ArmInteractionPoint(ArmInteractionPointType type, World level, BlockPos pos, BlockState state) {
		this.type = type;
		this.level = level;
		this.pos = pos;
		this.cachedState = state;
	}

	public ArmInteractionPointType getType() {
		return type;
	}

	public World getLevel() {
		return level;
	}

	public void setLevel(World level) {
		this.level = level;
	}

	public BlockPos getPos() {
		return pos;
	}

	public Mode getMode() {
		return mode;
	}

	public void cycleMode() {
		mode = mode == Mode.DEPOSIT ? Mode.TAKE : Mode.DEPOSIT;
	}

	protected Vec3 getInteractionPositionVector() {
		return VecHelper.getCenterOf(pos);
	}

	protected Direction getInteractionDirection() {
		return Direction.DOWN;
	}

	public ArmAngleTarget getTargetAngles(BlockPos armPos, boolean ceiling) {
		if (cachedAngles == null)
			cachedAngles =
				new ArmAngleTarget(armPos, getInteractionPositionVector(), getInteractionDirection(), ceiling);

		return cachedAngles;
	}

	public void updateCachedState() {
		cachedState = level.getBlockState(pos);
	}

	public boolean isValid() {
		updateCachedState();
		return type.canCreatePoint(level, pos, cachedState);
	}

	public void keepAlive() {
	}

	@Nullable
	protected IItemHandler getHandler(ArmBlockEntity armBlockEntity) {
		if (cachedHandler == null && level instanceof WorldServer serverLevel) {
			TileEntity be = level.getBlockEntity(pos);
			if (be == null)
				return null;
			cachedHandler = BlockCapabilityCache.create(
				Capabilities.ItemHandler.BLOCK,
				serverLevel,
				pos,
				Direction.UP,
				() -> !armBlockEntity.isRemoved(),
				() -> cachedHandler = null
			);
		}
		return cachedHandler.getCapability();
	}

	public ItemStack insert(ArmBlockEntity armBlockEntity, ItemStack stack, boolean simulate) {
		IItemHandler handler = getHandler(armBlockEntity);
		if (handler == null)
			return stack;
		return ItemHandlerHelper.insertItem(handler, stack, simulate);
	}

	public ItemStack extract(ArmBlockEntity armBlockEntity, int slot, int amount, boolean simulate) {
		IItemHandler handler = getHandler(armBlockEntity);
		if (handler == null)
			return ItemStacks.EMPTY;
		return handler.extractItem(slot, amount, simulate);
	}

	public ItemStack extract(ArmBlockEntity armBlockEntity, int slot, boolean simulate) {
		return extract(armBlockEntity, slot, ItemStacks.ABSOLUTE_MAX_STACK_SIZE, simulate);
	}

	public int getSlotCount(ArmBlockEntity armBlockEntity) {
		IItemHandler handler = getHandler(armBlockEntity);
		if (handler == null)
			return 0;
		return handler.getSlots();
	}

	protected void serialize(NBTTagCompound nbt, BlockPos anchor) {
		NBTHelper.writeEnum(nbt, "Mode", mode);
	}

	protected void deserialize(NBTTagCompound nbt, BlockPos anchor) {
		mode = NBTHelper.readEnum(nbt, "Mode", Mode.class);
	}

	public final NBTTagCompound serialize(BlockPos anchor) {
		ResourceLocation key = CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE.getKey(type);
		if (key == null)
			throw new IllegalArgumentException("Could not get id for ArmInteractionPointType " + type + "!");

		NBTTagCompound nbt = new NBTTagCompound();
		nbt.putString("Type", key.toString());
		nbt.put("Pos", NbtUtils.writeBlockPos(pos.subtract(anchor)));
		serialize(nbt, anchor);
		return nbt;
	}

	@Nullable
	public static ArmInteractionPoint deserialize(NBTTagCompound nbt, World level, BlockPos anchor) {
		ResourceLocation id = new ResourceLocation(nbt.getString("Type"));
		if (id == null)
			return null;
		ArmInteractionPointType type = CreateBuiltInRegistries.ARM_INTERACTION_POINT_TYPE.get(id);
		if (type == null)
			return null;
		BlockPos pos = NBTHelper.readBlockPos(nbt, "Pos").offset(anchor);
		BlockState state = level.getBlockState(pos);
		if (!type.canCreatePoint(level, pos, state))
			return null;
		ArmInteractionPoint point = type.createPoint(level, pos, state);
		if (point == null)
			return null;
		point.deserialize(nbt, anchor);
		return point;
	}

	public static void transformPos(NBTTagCompound nbt, StructureTransform transform) {
		BlockPos pos = NBTHelper.readBlockPos(nbt, "Pos");
		pos = transform.applyWithoutOffset(pos);
		nbt.put("Pos", NbtUtils.writeBlockPos(pos));
	}

	public static boolean isInteractable(World level, BlockPos pos, BlockState state) {
		return ArmInteractionPointType.getPrimaryType(level, pos, state) != null;
	}

	@Nullable
	public static ArmInteractionPoint create(World level, BlockPos pos, BlockState state) {
		ArmInteractionPointType type = ArmInteractionPointType.getPrimaryType(level, pos, state);
		if (type == null)
			return null;
		return type.createPoint(level, pos, state);
	}

	public enum Mode {
		DEPOSIT("mechanical_arm.deposit_to", 0xDDC166),
		TAKE("mechanical_arm.extract_from", 0x7FCDE0);

		private final String translationKey;
		private final int color;

		Mode(String translationKey, int color) {
			this.translationKey = translationKey;
			this.color = color;
		}

		public String getTranslationKey() {
			return translationKey;
		}

		public int getColor() {
			return color;
		}
	}

}
