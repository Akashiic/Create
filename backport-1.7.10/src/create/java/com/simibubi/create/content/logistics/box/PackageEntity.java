package com.simibubi.create.content.logistics.box;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.logistics.chute.ChuteBlock;

import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.ponder.api.level.PonderLevel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.component.DataComponents;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import net.minecraft.world.WorldServer;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.tags.DamageTypeTags;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.entity.HumanoidArm;
import net.minecraft.entity.EntityLivingBase;
import com.akashic.modern.world.entity.MobSpawnType;
import com.akashic.modern.world.entity.Pose;
import com.akashic.modern.world.entity.ai.attributes.AttributeSupplier;
import com.akashic.modern.world.entity.ai.attributes.Attributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.VoxelShape;

import com.akashic.modern.neoforge.common.CommonHooks;
import com.akashic.modern.neoforge.entity.IEntityWithComplexSpawn;
import com.akashic.modern.neoforge.items.ItemStackHandler;
import com.akashic.modern.ext.LivingEntityExt;
import com.akashic.modern.world.entity.EntityCollisions;
import com.akashic.modern.world.entity.ModernLivingEntity;
import com.akashic.modern.world.item.ItemStacks;

public class PackageEntity extends ModernLivingEntity implements IEntityWithComplexSpawn {

	private Entity originalEntity;
	public ItemStack box;

	public int insertionDelay;

	public Vec3 clientPosition, vec2 = Vec3.ZERO, vec3 = Vec3.ZERO;

	public WeakReference<EntityPlayer> tossedBy = new WeakReference<>(null);

	@SuppressWarnings("unchecked")
	public PackageEntity(EntityType<?> entityTypeIn, World worldIn) {
		super((EntityType<? extends EntityLivingBase>) entityTypeIn, worldIn);
		box = ItemStacks.EMPTY;
		setYRot(this.rand.nextFloat() * 360.0F);
		setYHeadRot(getYRot());
		prevRotationYaw = getYRot();
		insertionDelay = 30;
	}

	public PackageEntity(World worldIn, double x, double y, double z) {
		this(AllEntityTypes.PACKAGE.get(), worldIn);
		this.setPos(x, y, z);
		this.refreshDimensions();
	}

	public static PackageEntity fromDroppedItem(World world, Entity originalEntity, ItemStack itemstack) {
		PackageEntity packageEntity = AllEntityTypes.PACKAGE.get()
			.create(world);

		Vec3 position = originalEntity.position();
		packageEntity.setPos(position);
		packageEntity.setBox(itemstack);
		packageEntity.setDeltaMovement(originalEntity.getDeltaMovement()
			.scale(1.5f));
		packageEntity.originalEntity = originalEntity;

		if (world != null && !world.isRemote)
			if (ChuteBlock.isChute(world.getBlockState(BlockPos.containing(position.x, position.y + .5f, position.z))))
				packageEntity.setYRot(((int) packageEntity.getYRot()) / 90 * 90);

		return packageEntity;
	}

	public static PackageEntity fromItemStack(World world, Vec3 position, ItemStack itemstack) {
		PackageEntity packageEntity = AllEntityTypes.PACKAGE.get()
			.create(world);
		packageEntity.setPos(position);
		packageEntity.setBox(itemstack);
		return packageEntity;
	}

	@Override
	public ItemStack getPickedResult(HitResult target) {
		return box.copy();
	}

	public static AttributeSupplier.Builder createPackageAttributes() {
		return LivingEntityExt.createLivingAttributes()
			.add(Attributes.MAX_HEALTH, 5f)
			.add(Attributes.MOVEMENT_SPEED, 1f);
	}

	public static EntityType.Builder<?> build(EntityType.Builder<?> builder) {
		@SuppressWarnings("unchecked")
		EntityType.Builder<PackageEntity> boxBuilder = (EntityType.Builder<PackageEntity>) builder;
		return boxBuilder.sized(1, 1);
		/*.setCustomClientFactory(PackageEntity::spawn)*/
	}

	@Override
	public void travel(Vec3 p_213352_1_) {
		super.travel(p_213352_1_);

		if (!level().isRemote)
			return;
		if (getDeltaMovement().length() < 1 / 128f)
			return;
		if (ticksExisted >= 20)
			return;

		Vec3 motion = getDeltaMovement().scale(.75f);
		AABB bb = getBoundingBoxAABB();
		List<VoxelShape> entityStream = level().getEntityCollisions(this, bb.expandTowards(motion));
		motion = EntityCollisions.collideBoundingBox(this, motion, bb, level(), entityStream);

		Vec3 clientPos = position().add(motion);
		if (lerpSteps != 0)
			clientPos = VecHelper.lerp(Math.min(1, ticksExisted / 20f), clientPos, new Vec3(lerpX, lerpY, lerpZ));
		if (ticksExisted < 5)
			setPos(clientPos.x, clientPos.y, clientPos.z);
		if (ticksExisted < 20)
			lerpTo(clientPos.x, clientPos.y, clientPos.z, getYRot(), getXRot(), lerpSteps == 0 ? 3 : lerpSteps);
	}

	@Override
	public void lerpMotion(double x, double y, double z) {
		setDeltaMovement(getDeltaMovement().add(x, y, z)
			.scale(.5f));
	}

	public String getAddress() {
		return box.get(AllDataComponents.PACKAGE_ADDRESS);
	}

	@Override
	public void tick() {
		if (firstTick) {
			verifyInitialEntity();
			originalEntity = null;
		}

		if (level() instanceof PonderLevel) {
			setDeltaMovement(getDeltaMovement().add(0, -0.06, 0));
			if (position().y < 0.125)
				discard();
		}

		insertionDelay = Math.min(insertionDelay + 1, 30);
		super.tick();

		if (!PackageItem.isPackage(box))
			discard();
	}

	/*
	 * Forge created package entities even when an EntityItem is spawned as 'fake'.
	 * See: GiveCommand#giveItem. This method discards the package if it originated
	 * from such a fake item
	 */
	protected void verifyInitialEntity() {
		if (!(originalEntity instanceof EntityItem itemEntity))
			return;
		NBTTagCompound nbt = new NBTTagCompound();
		itemEntity.addAdditionalSaveData(nbt);
		if (nbt.getInt("PickupDelay") != 32767) // See: EntityItem#makeFakeItem
			return;
		discard();
	}

	@Override
	protected EntityDimensions getDefaultDimensions(Pose pose) {
		if (box == null)
			return super.getDefaultDimensions(pose);
		return EntityDimensions.fixed(PackageItem.getWidth(box), PackageItem.getHeight(box));
	}

	public ItemStack getBox() {
		return box;
	}

	public static boolean centerPackage(Entity entity, Vec3 target) {
		if (!(entity instanceof PackageEntity packageEntity))
			return true;
		return packageEntity.decreaseInsertionTimer(target);
	}

	public boolean decreaseInsertionTimer(@Nullable Vec3 targetSpot) {
		if (targetSpot != null) {
			setDeltaMovement(getDeltaMovement().scale(.75f)
				.multiply(1, .25f, 1));
			Vec3 pos = position().add(targetSpot.subtract(position())
				.scale(.2f));
			setPos(pos.x, pos.y, pos.z);
			float yawTarget = ((int) getYRot()) / 90 * 90;
			setYRot(AngleHelper.angleLerp(.5f, getYRot(), yawTarget));
		}
		insertionDelay = Math.max(insertionDelay - 3, 0);
		return insertionDelay == 0;
	}

	public void setBox(ItemStack box) {
		this.box = box.copy();
		refreshDimensions();
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	@Override
	public boolean canCollideWith(Entity pEntity) {
		return pEntity instanceof PackageEntity && pEntity.getBoundingBoxAABB().maxY < getBoundingBoxAABB().minY + .125f;
	}

	@Override
	public boolean isSolidForOthers() {
		return false;
	}

	@Override
	public InteractionResult interact(EntityPlayer pPlayer, InteractionHand pHand) {
		if (!pPlayer.getItemInHand(pHand)
			.isEmpty())
			return super.interact(pPlayer, pHand);
		if (pPlayer.level().isRemote)
			return InteractionResult.SUCCESS;
		pPlayer.setItemInHand(pHand, box);
		level().playSound(null, blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, .2f,
			.75f + level().rand.nextFloat());
		remove(RemovalReason.DISCARDED);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void push(Entity entityIn) {
		boolean isOtherPackage = entityIn instanceof PackageEntity;

		if (!isOtherPackage && tossedBy.get() != null)
			tossedBy = new WeakReference<>(null); // no nudging

		if (isOtherPackage) {
			if (entityIn.getBoundingBoxAABB().minY < this.getBoundingBoxAABB().maxY)
				super.push(entityIn);
		} else if (entityIn.getBoundingBoxAABB().minY <= this.getBoundingBoxAABB().minY) {
			super.push(entityIn);
		}
	}

	@Override
	public Vec3 getPassengerRidingPosition(Entity entity) {
		return position().add(0, entity.getDimensions(getPose())
			.height(), 0);
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float partialTick) {
		return super.getPassengerAttachmentPoint(entity, dimensions, partialTick).add(0, 2 / 16f, 0);
	}

	@Override
	protected void onInsideBlock(BlockState state) {
		super.onInsideBlock(state);
		if (!isAlive())
			return;
		if (state.getBlock() == Blocks.WATER || (state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED))) {
			destroy(damageSources().drown());
			remove(RemovalReason.KILLED);
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (source.getEntity() instanceof EntityPlayer player && !CommonHooks.onPlayerAttackTarget(player, this))
			return false;

		if (level().isRemote || !this.isAlive())
			return false;

		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			this.remove(RemovalReason.KILLED);
			return false;
		}

		if (!box.getItem().canBeHurtBy(box, source))
			return false;

		if (source.equals(damageSources().inWall()) && (isPassenger() || insertionDelay < 20))
			return false;

		if (source.is(DamageTypeTags.IS_FALL))
			return false;

		if (this.isInvulnerableTo(source))
			return false;

		if (source.is(DamageTypeTags.IS_EXPLOSION)) {
			this.destroy(source);
			this.remove(RemovalReason.KILLED);
			return false;
		}

		if (source.is(DamageTypeTags.IS_FIRE)) {
			if (this.isOnFire()) {
				this.takeDamage(source, 0.15F);
			} else {
				this.setRemainingFireTicks(100); // 5 seconds
			}
			return false;
		}

		boolean wasShot = source.getDirectEntity() instanceof EntityArrow;
		boolean shotCanPierce = wasShot && ((EntityArrow) source.getDirectEntity()).getPierceLevel() > 0;

		if (source.getEntity() instanceof EntityPlayer && !((EntityPlayer) source.getEntity()).getAbilities().allowEdit)
			return false;

		this.destroy(source);
		this.remove(RemovalReason.KILLED);
		return shotCanPierce;
	}

	private void takeDamage(DamageSource source, float amount) {
		float hp = this.getHealth();
		hp = hp - amount;
		if (hp <= 0.5F) {
			this.destroy(source);
			this.remove(RemovalReason.KILLED);
		} else {
			this.setHealth(hp);
		}
	}

	private void destroy(DamageSource source) {
		CatnipServices.NETWORK.sendToClientsTrackingEntity(this, new PackageDestroyPacket(getBoundingBoxAABB().getCenter(), box));
		AllSoundEvents.PACKAGE_POP.playOnServer(level(), blockPosition());
		if (level() instanceof WorldServer serverLevel)
			this.dropAllDeathLoot(serverLevel, source);
	}

	@Override
	protected void dropAllDeathLoot(WorldServer level, DamageSource pDamageSource) {
		super.dropAllDeathLoot(level, pDamageSource);
		ItemStackHandler contents = PackageItem.getContents(box);
		for (int i = 0; i < contents.getSlots(); i++) {
			ItemStack itemstack = contents.getStackInSlot(i);

			if (itemstack.getItem() instanceof ItemMonsterPlacer sei) {
				EntityType<?> entitytype = EntityType.ofEgg(itemstack);
				Entity entity =
					entitytype.spawn(level, itemstack, null, blockPosition(), MobSpawnType.SPAWN_EGG, false, false);
				if (entity != null)
					itemstack.shrink(1);
			}

			if (itemstack.isEmpty())
				continue;
			EntityItem entityIn = new EntityItem(level(), getX(), getY(), getZ(), itemstack);
			level.addFreshEntity(entityIn);
		}
	}

	@Override
	public void readAdditionalSaveData(NBTTagCompound compound) {
		super.readAdditionalSaveData(compound);
		box = ItemStacks.parseOptional(compound.getCompound("Box"));
		refreshDimensions();
	}

	@Override
	public void addAdditionalSaveData(NBTTagCompound compound) {
		super.addAdditionalSaveData(compound);
		compound.put("Box", box.saveOptional());
	}

	@Override
	public Iterable<ItemStack> getArmorSlots() {
		return Collections.emptyList();
	}

	@Override
	public ItemStack getItemBySlot(EquipmentSlot pSlot) {
		if (pSlot == EquipmentSlot.MAINHAND)
			return getBox();
		return ItemStacks.EMPTY;
	}

	@Override
	public void setItemSlot(EquipmentSlot pSlot, ItemStack pStack) {
		if (pSlot == EquipmentSlot.MAINHAND)
			setBox(pStack);
	}

	@Override
	public HumanoidArm getMainArm() {
		return HumanoidArm.RIGHT;
	}

	@Override
	public InteractionHand getUsedItemHand() {
		return InteractionHand.MAIN_HAND;
	}

	@Override
	public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
		ItemStack.STREAM_CODEC.encode(buffer, getBox());
		Vec3 motion = getDeltaMovement();
		buffer.writeFloat((float) motion.x);
		buffer.writeFloat((float) motion.y);
		buffer.writeFloat((float) motion.z);
	}

	@Override
	public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
		setBox(ItemStack.STREAM_CODEC.decode(additionalData));
		setDeltaMovement(additionalData.readFloat(), additionalData.readFloat(), additionalData.readFloat());
	}

	@Override
	public float getVoicePitch() {
		return 1.5f;
	}

	@Override
	public Fallsounds getFallSounds() {
		return new EntityLivingBase.Fallsounds(SoundEvents.CHISELED_BOOKSHELF_FALL, SoundEvents.CHISELED_BOOKSHELF_FALL);
	}

	@Nullable
	protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
		return null;
	}

	@Nullable
	protected SoundEvent getDeathSoundEvent() {
		return null;
	}

	@Override
	public boolean isAffectedByPotions() {
		return false;
	}

	@Override
	public boolean fireImmune() {
		return box.has(DataComponents.FIRE_RESISTANT) || super.fireImmune();
	}
}
