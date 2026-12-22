package com.simibubi.create.content.contraptions.glue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.api.schematic.requirement.SpecialEntityItemRequirement;
import com.simibubi.create.content.contraptions.bearing.BearingBlock;
import com.simibubi.create.content.contraptions.chassis.AbstractChassisBlock;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.core.Direction.AxisDirection;
import com.akashic.modern.core.particles.ParticleTypes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTBase;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.syncher.SynchedEntityData;
import net.minecraft.world.WorldServer;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.world.entity.EntityType;
import net.minecraft.entity.effect.EntityLightningBolt;
import com.akashic.modern.world.entity.MoverType;
import com.akashic.modern.world.entity.Pose;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.DirectionalBlock;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.material.PushReaction;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.entity.IEntityWithComplexSpawn;
import com.akashic.modern.world.entity.ModernEntity;

public class SuperGlueEntity extends ModernEntity implements IEntityWithComplexSpawn, SpecialEntityItemRequirement {
	public static AABB span(BlockPos startPos, BlockPos endPos) {
		return new AABB(Vec3.atLowerCornerOf(startPos), Vec3.atLowerCornerOf(endPos)).expandTowards(1, 1, 1);
	}

	public static boolean isGlued(World level, BlockPos blockPos, Direction direction,
		Set<SuperGlueEntity> cached) {
		BlockPos targetPos = blockPos.relative(direction);
		if (cached != null)
			for (SuperGlueEntity glueEntity : cached)
				if (glueEntity.contains(blockPos) && glueEntity.contains(targetPos))
					return true;
		for (SuperGlueEntity glueEntity : level.getEntitiesOfClass(SuperGlueEntity.class,
			span(blockPos, targetPos).inflate(16))) {
			if (!glueEntity.contains(blockPos) || !glueEntity.contains(targetPos))
				continue;
			if (cached != null)
				cached.add(glueEntity);
			return true;
		}
		return false;
	}

	public static List<SuperGlueEntity> collectCropped(World level, AABB bb) {
		List<SuperGlueEntity> glue = new ArrayList<>();
		for (SuperGlueEntity glueEntity : level.getEntitiesOfClass(SuperGlueEntity.class, bb)) {
			AABB glueBox = glueEntity.getBoundingBoxAABB();
			AABB intersect = bb.intersect(glueBox);
			if (intersect.getXsize() * intersect.getYsize() * intersect.getZsize() == 0)
				continue;
			if (Mth.equal(intersect.getSize(), 1))
				continue;
			glue.add(new SuperGlueEntity(level, intersect));
		}
		return glue;
	}

	public SuperGlueEntity(EntityType<?> type, World level) {
		super(type, level);
	}

	public SuperGlueEntity(World level, AABB boundingBox) {
		this(AllEntityTypes.SUPER_GLUE.get(), level);
		setBoundingBox(boundingBox);
		resetPositionToBB();
	}

	public void resetPositionToBB() {
		AABB bb = getBoundingBoxAABB();
		setPosRaw(bb.getCenter().x, bb.minY, bb.getCenter().z);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {}

	public static boolean isValidFace(World level, BlockPos pos, Direction direction) {
		BlockState state = level.getBlockState(pos);
		if (BlockMovementChecks.isBlockAttachedTowards(state, level, pos, direction))
			return true;
		if (!BlockMovementChecks.isMovementNecessary(state, level, pos))
			return false;
		if (BlockMovementChecks.isNotSupportive(state, direction))
			return false;
		return true;
	}

	public static boolean isSideSticky(World level, BlockPos pos, Direction direction) {
		BlockState state = level.getBlockState(pos);
		if (AllBlocks.STICKY_MECHANICAL_PISTON.has(state))
			return state.getValue(DirectionalKineticBlock.FACING) == direction;

		if (AllBlocks.STICKER.has(state))
			return state.getValue(DirectionalBlock.FACING) == direction;

		if (state.getBlock() == Blocks.SLIME_BLOCK)
			return true;
		if (state.getBlock() == Blocks.HONEY_BLOCK)
			return true;

		if (AllBlocks.CART_ASSEMBLER.has(state))
			return Direction.UP == direction;

		if (AllBlocks.GANTRY_CARRIAGE.has(state))
			return state.getValue(DirectionalKineticBlock.FACING) == direction;

		if (state.getBlock() instanceof BearingBlock) {
			return state.getValue(DirectionalKineticBlock.FACING) == direction;
		}

		if (state.getBlock() instanceof AbstractChassisBlock) {
			BooleanProperty glueableSide = ((AbstractChassisBlock) state.getBlock()).getGlueableSide(state, direction);
			if (glueableSide == null)
				return false;
			return state.getValue(glueableSide);
		}

		return false;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		return false;
	}

	@Override
	public boolean ignoreExplosion(Explosion explosion) {
		return true; // Fix lag created by useless explosion checks, as glue entities cannot be hurt
	}

	@Override
	public void tick() {
		prevRotationPitch = getXRot();
		prevRotationYaw = getYRot();
		prevDistanceWalkedModified = distanceWalkedModified;
		prevPosX = getX();
		prevPosY = getY();
		prevPosZ = getZ();

		if (getBoundingBoxAABB().getXsize() == 0)
			discard();
	}

	@Override
	public void setPos(double x, double y, double z) {
		AABB bb = getBoundingBoxAABB();
		setPosRaw(x, y, z);
		Vec3 center = bb.getCenter();
		setBoundingBox(bb.move(-center.x, -bb.minY, -center.z)
			.move(x, y, z));
	}

	@Override
	public void move(MoverType typeIn, Vec3 pos) {
		if (!level().isRemote && isAlive() && pos.lengthSqr() > 0.0D)
			discard();
	}

	@Override
	public void push(double x, double y, double z) {
		if (!level().isRemote && isAlive() && x * x + y * y + z * z > 0.0D)
			discard();
	}

	@Override
	public EntityDimensions getDimensions(Pose pose) {
		return super.getDimensions(pose).withEyeHeight(0.0F);
	}

	public void playPlaceSound() {
		AllSoundEvents.SLIME_ADDED.playFrom(this, 0.5F, 0.75F);
	}

	@Override
	public InteractionResult interact(EntityPlayer player, InteractionHand hand) {
		return InteractionResult.PASS;
	}

	@Override
	public void addAdditionalSaveData(NBTTagCompound compound) {
		Vec3 position = position();
		writeBoundingBox(compound, getBoundingBoxAABB().move(position.scale(-1)));
	}

	@Override
	public void readAdditionalSaveData(NBTTagCompound compound) {
		Vec3 position = position();
		setBoundingBox(readBoundingBox(compound).move(position));
	}

	public static void writeBoundingBox(NBTTagCompound compound, AABB bb) {
		compound.put("From", VecHelper.writeNBT(new Vec3(bb.minX, bb.minY, bb.minZ)));
		compound.put("To", VecHelper.writeNBT(new Vec3(bb.maxX, bb.maxY, bb.maxZ)));
	}

	public static AABB readBoundingBox(NBTTagCompound compound) {
		Vec3 from = VecHelper.readNBT(compound.getList("From", NBTBase.TAG_DOUBLE));
		Vec3 to = VecHelper.readNBT(compound.getList("To", NBTBase.TAG_DOUBLE));
		return new AABB(from, to);
	}

	@Override
	protected boolean repositionEntityAfterLoad() {
		return false;
	}

	@Override
	public float rotate(Rotation transformRotation) {
		AABB bb = getBoundingBoxAABB().move(position().scale(-1));
		if (transformRotation == Rotation.CLOCKWISE_90 || transformRotation == Rotation.COUNTERCLOCKWISE_90)
			setBoundingBox(new AABB(bb.minZ, bb.minY, bb.minX, bb.maxZ, bb.maxY, bb.maxX).move(position()));
		return super.rotate(transformRotation);
	}

	@Override
	public void thunderHit(WorldServer level, EntityLightningBolt lightningBolt) {}

	@Override
	public void refreshDimensions() {}

	public static EntityType.Builder<?> build(EntityType.Builder<?> builder) {
		@SuppressWarnings("unchecked")
		EntityType.Builder<SuperGlueEntity> entityBuilder = (EntityType.Builder<SuperGlueEntity>) builder;
		return entityBuilder;
	}

	@Override
	public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
		NBTTagCompound compound = new NBTTagCompound();
		addAdditionalSaveData(compound);
		buffer.writeNbt(compound);
	}

	@Override
	public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
		readAdditionalSaveData(additionalData.readNbt());
	}

	@Override
	public ItemRequirement getRequiredItems() {
		return new ItemRequirement(ItemUseType.DAMAGE, AllItems.SUPER_GLUE.get());
	}

	@Override
	public boolean isIgnoringBlockTriggers() {
		return true;
	}

	public boolean contains(BlockPos pos) {
		return getBoundingBoxAABB().contains(Vec3.atCenterOf(pos));
	}

	@Override
	public PushReaction getPistonPushReaction() {
		return PushReaction.IGNORE;
	}

	public void spawnParticles() {
		AABB bb = getBoundingBoxAABB();
		Vec3 origin = new Vec3(bb.minX, bb.minY, bb.minZ);
		Vec3 extents = new Vec3(bb.getXsize(), bb.getYsize(), bb.getZsize());

		if (!(level() instanceof WorldServer slevel))
			return;

		for (Axis axis : Iterate.axes) {
			AxisDirection positive = AxisDirection.POSITIVE;
			double max = axis.choose(extents.x, extents.y, extents.z);
			Vec3 normal = Vec3.atLowerCornerOf(Direction.fromAxisAndDirection(axis, positive)
				.getNormal());
			for (Axis axis2 : Iterate.axes) {
				if (axis2 == axis)
					continue;
				double max2 = axis2.choose(extents.x, extents.y, extents.z);
				Vec3 normal2 = Vec3.atLowerCornerOf(Direction.fromAxisAndDirection(axis2, positive)
					.getNormal());
				for (Axis axis3 : Iterate.axes) {
					if (axis3 == axis2 || axis3 == axis)
						continue;
					double max3 = axis3.choose(extents.x, extents.y, extents.z);
					Vec3 normal3 = Vec3.atLowerCornerOf(Direction.fromAxisAndDirection(axis3, positive)
						.getNormal());

					for (int i = 0; i <= max * 2; i++) {
						for (int o1 : Iterate.zeroAndOne) {
							for (int o2 : Iterate.zeroAndOne) {
								Vec3 v = origin.add(normal.scale(i / 2f))
									.add(normal2.scale(max2 * o1))
									.add(normal3.scale(max3 * o2));

								slevel.sendParticles(ParticleTypes.ITEM_SLIME, v.x, v.y, v.z, 1, 0, 0, 0, 0);

							}
						}
					}
					break;
				}
				break;
			}
		}
	}
}
