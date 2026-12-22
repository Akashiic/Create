package com.simibubi.create.content.contraptions.actors.seat;

import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.content.logistics.box.PackageEntity;

import com.akashic.modern.client.renderer.culling.Frustum;
import com.akashic.modern.client.renderer.entity.EntityRenderer;
import com.akashic.modern.client.renderer.entity.EntityRendererProvider;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.syncher.SynchedEntityData;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EntityType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityOcelot;
import com.akashic.modern.world.entity.animal.Cod;
import com.akashic.modern.world.entity.animal.Parrot;
import com.akashic.modern.world.entity.animal.Pufferfish;
import com.akashic.modern.world.entity.animal.Salmon;
import com.akashic.modern.world.entity.animal.TropicalFish;
import net.minecraft.entity.passive.EntityWolf;
import com.akashic.modern.world.entity.animal.frog.Frog;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.common.util.FakePlayer;
import com.akashic.modern.neoforge.entity.IEntityWithComplexSpawn;
import com.akashic.modern.world.entity.ModernEntity;

public class SeatEntity extends ModernEntity implements IEntityWithComplexSpawn {
	public SeatEntity(EntityType<?> entityType, World level) {
		super(entityType, level);
	}

	public SeatEntity(World level) {
		this(AllEntityTypes.SEAT.get(), level);
		noClip = true;
	}

	public static EntityType.Builder<?> build(EntityType.Builder<?> builder) {
		@SuppressWarnings("unchecked")
		EntityType.Builder<SeatEntity> entityBuilder = (EntityType.Builder<SeatEntity>) builder;
		return entityBuilder.sized(0.25f, 0.35f);
	}

	@Override
	public void setPos(double x, double y, double z) {
		super.setPos(x, y, z);
		AABB bb = getBoundingBoxAABB();
		Vec3 diff = new Vec3(x, y, z).subtract(bb.getCenter());
		setBoundingBox(bb.move(diff));
	}

	@Override
	protected void positionRider(Entity pEntity, Entity.MoveFunction pCallback) {
		if (!this.hasPassenger(pEntity))
			return;
		double heightOffset = this.getPassengerRidingPosition(pEntity).y - pEntity.getVehicleAttachmentPoint(this).y;

		pCallback.accept(pEntity, this.getX(), 1.0 / 16.0 + heightOffset + getCustomEntitySeatOffset(pEntity), this.getZ());
	}

	@Override
	public void onPassengerTurned(Entity entity) {
		entity.setYHeadRot(entity.getYRot());
	}

	public static double getCustomEntitySeatOffset(Entity entity) {
		if (entity instanceof EntitySlime)
			return 0.0f;
		if (entity instanceof Parrot)
			return 1 / 12f;
		if (entity instanceof EntitySkeleton)
			return 1 / 8f;
		if (entity instanceof EntityOcelot)
			return 1 / 12f;
		if (entity instanceof EntityWolf)
			return 1 / 16f;
		if (entity instanceof Frog)
			return 1.5 / 16f;
		if (entity instanceof EntitySpider)
			return 1 / 8.0;
		if (entity instanceof PackageEntity)
			return 3 / 32f;
		if (entity instanceof Cod)
			return 1 / 8f;
		if (entity instanceof TropicalFish)
			return 1 / 16f;
		if (entity instanceof Pufferfish)
			return 1 / 16f;
		if (entity instanceof Salmon)
			return 1 / 24f;
		return 0;
	}

	@Override
	public void setDeltaMovement(Vec3 vec) {
	}

	@Override
	public void tick() {
		if (level().isRemote)
			return;
		boolean blockPresent = level().getBlockState(blockPosition())
			.getBlock() instanceof SeatBlock;
		if (isVehicle() && blockPresent)
			return;
		this.discard();
	}

	@Override
	protected boolean canRide(Entity entity) {
		// Fake Players (tested with deployers) have a BUNCH of weird issues, don't let
		// them ride seats
		return !(entity instanceof FakePlayer);
	}

	@Override
	protected void removePassenger(Entity entity) {
		super.removePassenger(entity);
		if (entity instanceof EntityTameable ta)
			ta.setInSittingPose(false);
	}

	@Override
	public Vec3 getDismountLocationForPassenger(EntityLivingBase pLivingEntity) {
		return super.getDismountLocationForPassenger(pLivingEntity).add(0, 0.5f, 0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {}

	@Override
	protected void readAdditionalSaveData(NBTTagCompound tag) {
	}

	@Override
	protected void addAdditionalSaveData(NBTTagCompound tag) {
	}

	public static class Render extends EntityRenderer<SeatEntity> {

		public Render(EntityRendererProvider.Context context) {
			super(context);
		}

		@Override
		public boolean shouldRender(SeatEntity seatEntity, Frustum frustum, double p_225626_3_, double p_225626_5_,
			double p_225626_7_) {
			return false;
		}

		@Override
		public ResourceLocation getTextureLocation(SeatEntity seatEntity) {
			return null;
		}
	}

	@Override
	public void writeSpawnData(RegistryFriendlyByteBuf buffer) {}

	@Override
	public void readSpawnData(RegistryFriendlyByteBuf additionalData) {}
}
