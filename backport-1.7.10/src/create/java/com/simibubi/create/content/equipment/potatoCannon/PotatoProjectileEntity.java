package com.simibubi.create.content.equipment.potatoCannon;

import javax.annotation.Nullable;

import com.simibubi.create.AllEnchantments;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.api.equipment.potatoCannon.PotatoProjectileRenderMode;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.equipment.potatoCannon.AllPotatoProjectileRenderModes.StuckToEntity;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.damageTypes.CreateDamageSources;
import com.simibubi.create.foundation.particle.AirParticleData;

import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.particles.ItemParticleOption;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.core.registries.Registries;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.tags.DamageTypeTags;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.Entity;
import com.akashic.modern.world.entity.EntityType;
import net.minecraft.entity.EntityLivingBase;
import com.akashic.modern.world.entity.MobCategory;
import com.akashic.modern.world.entity.boss.wither.WitherBoss;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.Vec3;

import com.akashic.modern.neoforge.entity.IEntityWithComplexSpawn;
import com.akashic.modern.world.item.ItemStacks;

public class PotatoProjectileEntity extends AbstractHurtingProjectile implements IEntityWithComplexSpawn {

	protected PotatoCannonProjectileType type;
	protected ItemStack stack = ItemStacks.EMPTY;

	protected Entity stuckEntity;
	protected Vec3 stuckOffset;
	protected PotatoProjectileRenderMode stuckRenderer;
	protected double stuckFallSpeed;

	protected float additionalDamageMult = 1;
	protected float additionalKnockback = 0;
	protected float recoveryChance = 0;

	public PotatoProjectileEntity(EntityType<? extends AbstractHurtingProjectile> type, World level) {
		super(type, level);
	}

	public void setItem(ItemStack stack) {
		this.stack = stack;
		type = PotatoCannonProjectileType.getTypeForItem(level().registryAccess(), stack.getItem())
			.orElseGet(() -> level().registryAccess()
				.registryOrThrow(CreateRegistries.POTATO_PROJECTILE_TYPE)
				.getHolderOrThrow(AllPotatoProjectileTypes.FALLBACK))
			.value();
	}

	public void setEnchantmentEffectsFromCannon(ItemStack cannon) {
		Registry<Enchantment> enchantmentRegistry = registryAccess().registryOrThrow(Registries.ENCHANTMENT);

		int recovery = cannon.getEnchantmentLevel(enchantmentRegistry.getHolderOrThrow(AllEnchantments.POTATO_RECOVERY));

		if (recovery > 0)
			recoveryChance = .125f + recovery * .125f;
	}

	public ItemStack getItem() {
		return stack;
	}

	@Nullable
	public PotatoCannonProjectileType getProjectileType() {
		return type;
	}

	@Override
	public void readAdditionalSaveData(NBTTagCompound nbt) {
		setItem(ItemStacks.parseOptional(nbt.getCompound("Item")));
		additionalDamageMult = nbt.getFloat("AdditionalDamage");
		additionalKnockback = nbt.getFloat("AdditionalKnockback");
		recoveryChance = nbt.getFloat("Recovery");
		super.readAdditionalSaveData(nbt);
	}

	@Override
	public void addAdditionalSaveData(NBTTagCompound nbt) {
		nbt.put("Item", stack.saveOptional());
		nbt.putFloat("AdditionalDamage", additionalDamageMult);
		nbt.putFloat("AdditionalKnockback", additionalKnockback);
		nbt.putFloat("Recovery", recoveryChance);
		super.addAdditionalSaveData(nbt);
	}

	@Nullable
	public Entity getStuckEntity() {
		if (stuckEntity == null)
			return null;
		if (!stuckEntity.isAlive())
			return null;
		return stuckEntity;
	}

	public void setStuckEntity(Entity stuckEntity) {
		this.stuckEntity = stuckEntity;
		this.stuckOffset = position().subtract(stuckEntity.position());
		this.stuckRenderer = new StuckToEntity(stuckOffset);
		this.stuckFallSpeed = 0.0;
		setDeltaMovement(Vec3.ZERO);
	}

	public PotatoProjectileRenderMode getRenderMode() {
		if (getStuckEntity() != null)
			return stuckRenderer;

		return type.renderMode();
	}

	@Override
	public void tick() {
		Entity stuckEntity = getStuckEntity();
		if (stuckEntity != null) {
			if (getY() < stuckEntity.getY() - 0.1) {
				pop(position());
				killEntity();
			} else {
				stuckFallSpeed += 0.007 * type.gravityMultiplier();
				stuckOffset = stuckOffset.add(0, -stuckFallSpeed, 0);
				Vec3 pos = stuckEntity.position()
					.add(stuckOffset);
				setPos(pos.x, pos.y, pos.z);
			}
		} else {
			setDeltaMovement(getDeltaMovement().add(0, -0.05 * type.gravityMultiplier(), 0)
				.scale(type.drag()));
		}

		super.tick();
	}

	@Override
	protected float getInertia() {
		return 1;
	}

	@Override
	protected ParticleOptions getTrailParticle() {
		return new AirParticleData(1, 10);
	}

	@Override
	protected boolean shouldBurn() {
		return false;
	}

	@Override
	protected void onHitEntity(EntityHitResult ray) {
		super.onHitEntity(ray);

		if (getStuckEntity() != null)
			return;

		Vec3 hit = ray.getLocation();
		Entity target = ray.getEntity();
		float damage = type.damage() * additionalDamageMult;
		float knockback = type.knockback() + additionalKnockback;
		Entity owner = this.getOwner();

		if (!target.isAlive())
			return;
		if (owner instanceof EntityLivingBase livingEntity)
			livingEntity.setLastHurtMob(target);

		if (target instanceof PotatoProjectileEntity ppe) {
			if (ticksExisted < 10 && target.ticksExisted < 10)
				return;
			if (ppe.getProjectileType() != getProjectileType()) {
				if (owner instanceof EntityPlayer p)
					AllAdvancements.POTATO_CANNON_COLLIDE.awardTo(p);
				if (ppe.getOwner() instanceof EntityPlayer p)
					AllAdvancements.POTATO_CANNON_COLLIDE.awardTo(p);
			}
		}

		pop(hit);

		if (target instanceof WitherBoss && ((WitherBoss) target).isPowered())
			return;
		if (type.preEntityHit(stack, ray))
			return;

		boolean targetIsEnderman = target.getType() == EntityType.ENDERMAN;
		int k = target.getRemainingFireTicks();
		if (this.isOnFire() && !targetIsEnderman)
			target.igniteForSeconds(5);

		boolean onServer = !level().isRemote;
		DamageSource damageSource = causePotatoDamage();
		if (onServer && !target.hurt(damageSource, damage)) {
			target.setRemainingFireTicks(k);
			killEntity();
			return;
		}

		if (targetIsEnderman)
			return;

		if (!type.onEntityHit(stack, ray) && onServer) {
			if (random.nextDouble() <= recoveryChance) {
				recoverItem();
			} else {
				spawnAtLocation(type.dropStack());
			}
		}

		if (!(target instanceof EntityLivingBase livingentity)) {
			playHitSound(level(), position());
			killEntity();
			return;
		}

		if (type.reloadTicks() < 10)
			livingentity.hurtResistantTime = type.reloadTicks() + 10;

		if (onServer && knockback > 0) {
			Vec3 appliedMotion = this.getDeltaMovement()
				.multiply(1.0D, 0.0D, 1.0D)
				.normalize();
			if (appliedMotion.lengthSqr() > 0.0D)
				livingentity.knockback(knockback * 0.6, -appliedMotion.x, -appliedMotion.z);
		}

		if (onServer && owner instanceof EntityLivingBase) {
			EnchantmentHelper.doPostAttackEffects((WorldServer) level(), livingentity, damageSource);
		}

		if (livingentity != owner && livingentity instanceof EntityPlayer && owner instanceof EntityPlayerMP
			&& !this.isSilent()) {
			((EntityPlayerMP) owner).connection
				.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.ARROW_HIT_PLAYER, 0.0F));
		}

		if (onServer && owner instanceof EntityPlayerMP serverplayerentity) {
			if (!target.isAlive() && target.getType()
				.getCategory() == MobCategory.MONSTER || (target instanceof EntityPlayer && target != owner))
				AllAdvancements.POTATO_CANNON.awardTo(serverplayerentity);
		}

		if (type.sticky() && target.isAlive()) {
			setStuckEntity(target);
		} else {
			killEntity();
		}

	}

	private void recoverItem() {
		if (!stack.isEmpty())
			spawnAtLocation(stack.copyWithCount(1));
	}

	public static void playHitSound(World world, Vec3 location) {
		AllSoundEvents.POTATO_HIT.playOnServer(world, BlockPos.containing(location));
	}

	public static void playLaunchSound(World world, Vec3 location, float pitch) {
		AllSoundEvents.FWOOMP.playAt(world, location, 1, pitch, true);
	}

	@Override
	protected void onHitBlock(BlockHitResult ray) {
		Vec3 hit = ray.getLocation();
		pop(hit);
		if (!type.onBlockHit(level(), stack, ray) && !level().isRemote) {
			if (random.nextDouble() <= recoveryChance) {
				recoverItem();
			} else {
				spawnAtLocation(getProjectileType().dropStack());
			}
		}

		super.onHitBlock(ray);
		killEntity();
	}

	@Override
	public boolean hurt(DamageSource source, float amt) {
		if (source.is(DamageTypeTags.IS_FIRE))
			return false;
		if (this.isInvulnerableTo(source))
			return false;
		pop(position());
		killEntity();
		return true;
	}

	private void pop(Vec3 hit) {
		if (!stack.isEmpty()) {
			for (int i = 0; i < 7; i++) {
				Vec3 m = VecHelper.offsetRandomly(Vec3.ZERO, this.rand, .25f);
				level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, stack), hit.x, hit.y, hit.z, m.x, m.y,
					m.z);
			}
		}
		if (!level().isRemote)
			playHitSound(level(), position());
	}

	private DamageSource causePotatoDamage() {
		return CreateDamageSources.potatoCannon(level(), this, getOwner());
	}

	@SuppressWarnings("unchecked")
	public static EntityType.Builder<?> build(EntityType.Builder<?> builder) {
		EntityType.Builder<PotatoProjectileEntity> entityBuilder = (EntityType.Builder<PotatoProjectileEntity>) builder;
		return entityBuilder.sized(.25f, .25f);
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

}
