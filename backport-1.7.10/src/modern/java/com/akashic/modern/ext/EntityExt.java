package com.akashic.modern.ext;

import com.akashic.modern.core.RegistryAccess;
import com.akashic.modern.world.item.ItemStacks;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.EntityMinecartCommandBlock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Stream;

import net.minecraft.block.material.Material;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.neoforge.attachment.AttachmentType;
import com.akashic.modern.neoforge.attachment.IAttachmentHolder;
import com.akashic.modern.neoforge.capabilities.EntityCapability;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.tags.FluidTags;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.damagesource.DamageSources;
import com.akashic.modern.world.entity.EntityAttachment;
import com.akashic.modern.world.entity.EntityAttachments;
import com.akashic.modern.world.entity.EntityDimensions;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.MobCategory;
import com.akashic.modern.world.entity.MoverType;
import com.akashic.modern.world.entity.Pose;
import com.akashic.modern.world.entity.Riding;
import com.akashic.modern.world.level.ChunkPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.ClipContext;
import com.akashic.modern.world.level.material.PushReaction;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

/** Métodos do jogo moderno acrescentados a {@link Entity}. */
public interface EntityExt extends IAttachmentHolder {

    /** Por que uma entidade saiu do mundo. */
    enum RemovalReason {

        KILLED(true, false),
        DISCARDED(true, false),
        UNLOADED_TO_CHUNK(false, true),
        UNLOADED_WITH_PLAYER(false, false),
        CHANGED_DIMENSION(false, false);

        private final boolean destroy;
        private final boolean save;

        RemovalReason(boolean destroy, boolean save) {
            this.destroy = destroy;
            this.save = save;
        }

        /** Se ela deixou de existir, e não só de estar carregada. */
        public boolean shouldDestroy() {
            return destroy;
        }

        public boolean shouldSave() {
            return save;
        }
    }

    /** Como pôr no lugar quem está montado; quase sempre é o {@code setPos} dele. */
    @FunctionalInterface
    interface MoveFunction {

        void accept(Entity rider, double x, double y, double z);
    }

    private Entity entity() {
        return (Entity) this;
    }

    /** O bit que o jogo moderno usa para isto, e que o 1.7.10 deixa livre. */
    int GLOWING = 1 << 6;

    /** Se o contorno dela aparece através das paredes. Vale dos dois lados. */
    default boolean isCurrentlyGlowing() {
        return (entity().getDataWatcher()
            .getWatchableObjectByte(0) & GLOWING) != 0;
    }

    /** Liga ou desliga o contorno e avisa quem a vê. */
    default void setGlowing(boolean glowing) {
        DataWatcher data = entity().getDataWatcher();
        int flags = data.getWatchableObjectByte(0);
        data.updateObject(0, (byte) (glowing ? flags | GLOWING : flags & ~GLOWING));
    }

    default World level() {
        return entity().worldObj;
    }

    /** Posição dos pés. No cliente o 1.7.10 guarda o jogador pela altura dos olhos, e isto desconta a diferença. */
    default Vec3 position() {
        Entity e = entity();
        return new Vec3(e.posX, e.boundingBox.minY, e.posZ);
    }

    default BlockPos blockPosition() {
        return BlockPos.containing(position());
    }

    default Vec3 getDeltaMovement() {
        return new Vec3(entity().motionX, entity().motionY, entity().motionZ);
    }

    default void setDeltaMovement(Vec3 motion) {
        setDeltaMovement(motion.x, motion.y, motion.z);
    }

    default void setDeltaMovement(double x, double y, double z) {
        Entity e = entity();
        e.motionX = x;
        e.motionY = y;
        e.motionZ = z;
    }

    default AABB getBoundingBoxAABB() {
        return AABB.of(entity().boundingBox);
    }

    default float getXRot() {
        return entity().rotationPitch;
    }

    default float getYRot() {
        return entity().rotationYaw;
    }

    default Direction getDirection() {
        return Direction.from2DDataValue(MathHelper.floor_double(entity().rotationYaw * 4 / 360 + 0.5) & 3);
    }

    default Vec3 getEyePosition() {
        return position().add(0, entity().height > 0 ? eyeHeight() : 0, 0);
    }

    default float eyeHeight() {
        return entity().getEyeHeight();
    }

    default Vec3 getLookAngle() {
        return Vec3.directionFromRotation(entity().rotationPitch, entity().rotationYaw);
    }

    default Vec3 getViewVector(float partialTicks) {
        Entity e = entity();
        return Vec3.directionFromRotation(
            Mth.lerp(partialTicks, e.prevRotationPitch, e.rotationPitch),
            Mth.lerp(partialTicks, e.prevRotationYaw, e.rotationYaw));
    }

    default boolean isShiftKeyDown() {
        return entity().isSneaking();
    }

    default boolean onGround() {
        return entity().onGround;
    }

    default UUID getUUID() {
        return entity().getUniqueID();
    }

    default int getId() {
        return entity().getEntityId();
    }

    default boolean isAlive() {
        return !entity().isDead && entity().isEntityAlive();
    }

    default boolean isRemoved() {
        return entity().isDead;
    }

    default void discard() {
        entity().setDead();
    }

    default double distanceToSqr(Vec3 point) {
        return position().distanceToSqr(point);
    }

    default Random getRandom() {
        return entity().worldObj.rand;
    }

    default double getX() {
        return entity().posX;
    }

    /** Altura dos pés. Veja {@link #position}. */
    default double getY() {
        return entity().boundingBox.minY;
    }

    default double getZ() {
        return entity().posZ;
    }

    /** Altura dos pés no tick anterior. {@code prevPosY} conta dos olhos no jogador do cliente e do meio nos carrinhos. */
    default double getPreviousY() {
        return entity().prevPosY - (entity().posY - getY());
    }

    /** O mesmo para o {@code lastTickPosY}, que é o que o desenho usa. */
    default double getLastTickY() {
        return entity().lastTickPosY - (entity().posY - getY());
    }

    default double getX(double fraction) {
        return entity().posX + entity().width * fraction;
    }

    default double getY(double fraction) {
        return getY() + entity().height * fraction;
    }

    default double getZ(double fraction) {
        return entity().posZ + entity().width * fraction;
    }

    default double getEyeY() {
        return getY() + eyeHeight();
    }

    default int getBlockX() {
        return MathHelper.floor_double(getX());
    }

    default int getBlockY() {
        return MathHelper.floor_double(getY());
    }

    default int getBlockZ() {
        return MathHelper.floor_double(getZ());
    }

    default void setPos(double x, double y, double z) {
        Entity e = entity();
        // setPosition conta a partir dos pés mais yOffset, que só o jogador do cliente tem diferente de zero.
        e.setPosition(x, y + e.yOffset - e.ySize, z);
    }

    default void setPos(Vec3 pos) {
        setPos(pos.x, pos.y, pos.z);
    }

    default void setPosRaw(double x, double y, double z) {
        Entity e = entity();
        e.posX = x;
        e.posY = y + e.yOffset - e.ySize;
        e.posZ = z;
    }

    default void absMoveTo(double x, double y, double z) {
        setPos(x, y, z);
        Entity e = entity();
        e.prevPosX = e.lastTickPosX = e.posX;
        e.prevPosY = e.lastTickPosY = e.posY;
        e.prevPosZ = e.lastTickPosZ = e.posZ;
    }

    default void moveTo(double x, double y, double z, float yaw, float pitch) {
        absMoveTo(x, y, z);
        setYRot(yaw);
        setXRot(pitch);
    }

    default void absMoveTo(double x, double y, double z, float yaw, float pitch) {
        moveTo(x, y, z, yaw, pitch);
        Entity e = entity();
        e.prevRotationYaw = e.rotationYaw;
        e.prevRotationPitch = e.rotationPitch;
    }

    default void moveTo(double x, double y, double z) {
        absMoveTo(x, y, z);
    }

    default void setBoundingBox(AABB box) {
        AxisAlignedBB own = entity().boundingBox;
        own.setBounds(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    default void moveAndSync(double x, double y, double z) {
        Entity e = entity();
        if (e instanceof EntityPlayerMP player && player.playerNetServerHandler != null)
            player.playerNetServerHandler.setPlayerLocation(x, y, z, player.rotationYaw, player.rotationPitch);
        else if (e instanceof EntityLivingBase living) living.setPositionAndUpdate(x, y, z);
        else setPos(x, y, z);
    }

    default void move(MoverType type, Vec3 motion) {
        entity().moveEntity(motion.x, motion.y, motion.z);
    }

    default void push(double x, double y, double z) {
        entity().addVelocity(x, y, z);
    }

    default void push(Entity other) {
        entity().applyEntityCollision(other);
    }

    default void setXRot(float pitch) {
        entity().rotationPitch = pitch;
    }

    default void setYRot(float yaw) {
        entity().rotationYaw = yaw;
    }

    default float getViewXRot(float partialTicks) {
        return Mth.lerp(partialTicks, entity().prevRotationPitch, entity().rotationPitch);
    }

    default float getViewYRot(float partialTicks) {
        return Mth.lerp(partialTicks, entity().prevRotationYaw, entity().rotationYaw);
    }

    default Vec3 getPositionAt(float partialTicks) {
        Entity e = entity();
        double drop = e.posY - e.boundingBox.minY;
        return new Vec3(
            Mth.lerp(partialTicks, e.prevPosX, e.posX),
            Mth.lerp(partialTicks, e.prevPosY, e.posY) - drop,
            Mth.lerp(partialTicks, e.prevPosZ, e.posZ));
    }

    default Vec3 getEyePosition(float partialTicks) {
        return getPositionAt(partialTicks).add(0, eyeHeight(), 0);
    }

    default float getEyeHeight(Pose pose) {
        return eyeHeight();
    }

    default float getBbWidth() {
        return entity().width;
    }

    default float getBbHeight() {
        return entity().height;
    }

    default double distanceToSqr(Entity other) {
        return distanceToSqr(other.position());
    }

    default double distanceToSqr(double x, double y, double z) {
        return distanceToSqr(new Vec3(x, y, z));
    }

    default float distanceTo(Entity other) {
        return (float) Math.sqrt(distanceToSqr(other));
    }

    default boolean closerThan(Entity other, double distance) {
        return distanceToSqr(other) < distance * distance;
    }

    default boolean hurt(DamageSource source, float amount) {
        return entity().attackEntityFrom(source, amount);
    }

    default void killEntity() {
        entity().setDead();
    }

    default void igniteForSeconds(float seconds) {
        entity().setFire((int) seconds);
    }

    default boolean isOnFire() {
        return entity().isBurning();
    }

    default void clearFire() {
        entity().extinguish();
    }

    default void setOnGround(boolean value) {
        entity().onGround = value;
    }

    default float maxUpStep() {
        return entity().stepHeight;
    }

    default boolean isSpectator() {
        return false;
    }

    /** Faz esperar antes de atravessar um portal, como quem acabou de sair de um. */
    default void setPortalCooldown() {
        entity().timeUntilPortal = entity().getPortalCooldown();
    }

    default boolean isCrouching() {
        return entity().isSneaking();
    }

    default boolean isSteppingCarefully() {
        return entity().isSneaking();
    }

    /** Machuca pela queda, na proporção {@code multiplier}. O começo da queda, que não machuca, não entra na conta. */
    default boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        throw new AssertionError();
    }

    default boolean isSuppressingBounce() {
        return entity().isSneaking();
    }

    default boolean isUnderWater() {
        return entity().isInsideOfMaterial(Material.water);
    }

    default boolean isPickable() {
        return entity().canBeCollidedWith();
    }

    /** O que está montado nesta entidade. No 1.7.10 só cabe um; quem leva vários redefine este método. */
    default List<Entity> getPassengers() {
        Entity rider = entity().riddenByEntity;
        return rider == null ? List.of() : List.of(rider);
    }

    default Entity getFirstPassenger() {
        List<Entity> all = getPassengers();
        return all.isEmpty() ? null : all.get(0);
    }

    default boolean hasPassenger(Entity other) {
        return getPassengers().contains(other);
    }

    default boolean isVehicle() {
        return !getPassengers().isEmpty();
    }

    default Entity getVehicle() {
        return entity().ridingEntity;
    }

    default Entity getRootVehicle() {
        Entity root = entity();
        while (root.ridingEntity != null) root = root.ridingEntity;
        return root;
    }

    default boolean isPassenger() {
        return entity().ridingEntity != null;
    }

    default boolean isPassengerOfSameVehicle(Entity other) {
        return getRootVehicle() == other.getRootVehicle();
    }

    default Iterable<Entity> getIndirectPassengers() {
        return () -> getPassengers().stream()
            .flatMap(e -> Stream.concat(Stream.of(e), stream(e.getIndirectPassengers())))
            .iterator();
    }

    private static Stream<Entity> stream(Iterable<Entity> all) {
        return java.util.stream.StreamSupport.stream(all.spliterator(), false);
    }

    default boolean startRiding(Entity vehicle) {
        return startRiding(vehicle, false);
    }

    /** @param force monta mesmo que o passageiro não queira ou o veículo esteja cheio */
    default boolean startRiding(Entity vehicle, boolean force) {
        if (!Riding.canMount(entity(), vehicle, force)) return false;
        entity().mountEntity(vehicle);
        return entity().ridingEntity == vehicle;
    }

    default void stopRiding() {
        if (entity().ridingEntity != null) entity().mountEntity(null);
    }

    default void ejectPassengers() {
        for (Entity e : List.copyOf(getPassengers())) e.stopRiding();
    }

    /** NBT livre, salvo com a entidade. */
    default NBTTagCompound getPersistentData() {
        return entity().getEntityData();
    }

    /** Grava com o nome e com quem está montado, mesmo que esta entidade esteja em um veículo. */
    default boolean saveAsPassenger(NBTTagCompound tag) {
        String name = getEncodeId();
        if (name == null || entity().isDead) return false;
        tag.setString("id", name);
        saveWithoutId(tag);
        return true;
    }

    default boolean save(NBTTagCompound tag) {
        return !isPassenger() && saveAsPassenger(tag);
    }

    default NBTTagCompound serializeNBT(HolderLookup.Provider registries) {
        NBTTagCompound tag = new NBTTagCompound();
        String name = getEncodeId();
        if (name != null) tag.setString("id", name);
        return saveWithoutId(tag);
    }

    default NBTTagCompound saveWithoutId(NBTTagCompound tag) {
        entity().writeToNBT(tag);
        // O 1.7.10 grava o veículo dentro do passageiro; o moderno, os passageiros dentro do veículo.
        tag.removeTag("Riding");
        Riding.savePassengers(entity(), tag);
        return tag;
    }

    default void load(NBTTagCompound tag) {
        entity().readFromNBT(tag);
    }

    default void unRide() {
        ejectPassengers();
        stopRiding();
    }

    default MinecraftServer getServer() {
        return entity().worldObj.getServer();
    }

    default World getCommandSenderWorld() {
        return entity().worldObj;
    }

    default HitResult pick(double distance, float partialTicks, boolean fluids) {
        Vec3 from = getEyePosition(partialTicks);
        Vec3 to = from.add(getViewVector(partialTicks).scale(distance));
        return entity().worldObj.clip(
            new ClipContext(
                from,
                to,
                ClipContext.Block.OUTLINE,
                fluids ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE,
                entity()));
    }

    default String getStringUUID() {
        return getUUID().toString();
    }

    default String getEncodeId() {
        return EntityList.getEntityString(entity());
    }

    /** Direção do olhar depois de girar a estrutura em que a entidade está. Só calcula; quem chama aplica. */
    default float rotate(com.akashic.modern.world.level.block.Rotation rotation) {
        return com.akashic.modern.util.Mth.wrapDegrees(entity().rotationYaw) + switch (rotation) {
            case NONE -> 0;
            case CLOCKWISE_90 -> 90;
            case CLOCKWISE_180 -> 180;
            case COUNTERCLOCKWISE_90 -> 270;
        };
    }

    /** Como {@link #rotate}, para o espelhamento. */
    default float mirror(com.akashic.modern.world.level.block.Mirror mirror) {
        float yaw = com.akashic.modern.util.Mth.wrapDegrees(entity().rotationYaw);
        return switch (mirror) {
            case NONE -> yaw;
            case FRONT_BACK -> -yaw;
            case LEFT_RIGHT -> 180 - yaw;
        };
    }

    default void moveTo(Vec3 pos) {
        absMoveTo(pos.x, pos.y, pos.z);
    }

    // Tipo, tamanho e encaixe

    default EntityType<?> getType() {
        return EntityType.of(entity());
    }

    default MobCategory getClassification(boolean forSpawnCount) {
        return getType().getCategory();
    }

    default Pose getPose() {
        Entity e = entity();
        if (e instanceof EntityPlayer player && player.isPlayerSleeping()) return Pose.SLEEPING;
        return e.isSneaking() ? Pose.CROUCHING : Pose.STANDING;
    }

    default void setPose(Pose pose) {}

    default boolean hasPose(Pose pose) {
        return getPose() == pose;
    }

    /** Tamanho de agora, com os pontos de encaixe que o jogo moderno dá a este tipo. */
    default EntityDimensions getDimensions(Pose pose) {
        Entity e = entity();
        EntityAttachments attachments = EntityType.of(e)
            .getDimensions()
            .scale(Riding.sizeFactor(e))
            .attachments();
        return new EntityDimensions(e.width, e.height, e.getEyeHeight(), attachments, false);
    }

    default Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        return getDimensions(getPose()).attachments()
            .get(EntityAttachment.VEHICLE, 0, entity().rotationYaw);
    }

    /** Onde o passageiro se encaixa, no mundo. */
    default Vec3 getPassengerRidingPosition(Entity rider) {
        return position().add(
            getDimensions(getPose()).attachments()
                .getClamped(EntityAttachment.PASSENGER, getPassengers().indexOf(rider), entity().rotationYaw));
    }

    default Vec3 getDismountLocationForPassenger(EntityLivingBase rider) {
        return Riding.defaultDismountLocation(entity());
    }

    default Iterable<Entity> getSelfAndPassengers() {
        return () -> Stream.concat(Stream.of(entity()), stream(getIndirectPassengers()))
            .iterator();
    }

    /** O que um pistão faz com a entidade. */
    default PushReaction getPistonPushReaction() {
        return PushReaction.NORMAL;
    }

    /** Passageiros lidos do disco que ainda não voltaram ao mundo, ou {@code null}. Guardado no mixin. */
    default NBTTagList port$savedPassengers() {
        throw new AssertionError();
    }

    default void port$setSavedPassengers(NBTTagList saved) {
        throw new AssertionError();
    }

    /** Ticks até poder montar de novo depois de descer. Guardado no mixin. */
    default int port$boardingCooldown() {
        throw new AssertionError();
    }

    default void port$setBoardingCooldown(int ticks) {
        throw new AssertionError();
    }

    // Colisão

    /**
     * O {@code canBeCollidedWith} moderno: se os outros param nela como em um bloco. No 1.7.10 aquele nome quer dizer
     * outra coisa, que aqui é {@link #isPickable}.
     */
    default boolean isSolidForOthers() {
        return entity().getBoundingBox() != null;
    }

    default boolean canCollideWith(Entity other) {
        return other.isSolidForOthers() && !isPassengerOfSameVehicle(other);
    }

    default boolean isPushable() {
        return entity().canBePushed();
    }

    // Bloco em que pisa

    default BlockPos getOnPos() {
        return getOnPos(1.0E-5F);
    }

    default BlockPos getOnPos(float below) {
        return BlockPos.containing(getX(), getY() - below, getZ());
    }

    default BlockPos getOnPosLegacy() {
        return getOnPos(0.2F);
    }

    default BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return getOnPos(0.500001F);
    }

    default ChunkPos chunkPosition() {
        return new ChunkPos(blockPosition());
    }

    default Vec3 getLightProbePosition(float partialTicks) {
        return getEyePosition(partialTicks);
    }

    // Desenho

    /** @param x de onde se olha */
    default boolean shouldRender(double x, double y, double z) {
        return entity().isInRangeToRender3d(x, y, z);
    }

    default boolean shouldRenderAtSqrDistance(double distanceSquared) {
        return entity().isInRangeToRenderDist(distanceSquared);
    }

    default AABB getBoundingBoxForCulling() {
        return entity().getBoundingBoxAABB();
    }

    /** Se aparece mesmo fora da tela. */
    default boolean isCullingDisabled() {
        return entity().ignoreFrustumCheck;
    }

    /** Se o nome aparece sem ninguém olhar para a entidade. */
    default boolean shouldShowName() {
        return entity() instanceof EntityLiving mob && mob.getAlwaysRenderNameTag();
    }

    /** Quem se esconde só mostra o nome a quem o vê. */
    default boolean isDiscrete() {
        return entity().isSneaking();
    }

    default boolean displayFireAnimation() {
        return entity().canRenderOnFire();
    }

    // Tick e giro

    default void tick() {
        entity().onUpdate();
    }

    default float getYHeadRot() {
        return entity().getRotationYawHead();
    }

    default void setYHeadRot(float yaw) {}

    default void setYBodyRot(float yaw) {}

    default void absRotateTo(float yaw, float pitch) {
        setYRot(yaw % 360);
        setXRot(Mth.clamp(pitch, -90, 90) % 360);
        entity().prevRotationYaw = entity().rotationYaw;
        entity().prevRotationPitch = entity().rotationPitch;
    }

    /** Para onde está indo, contado só pelo giro. */
    default Direction getMotionDirection() {
        return getDirection();
    }

    default void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        setPos(x, y, z);
        setYRot(yaw % 360);
        setXRot(pitch % 360);
    }

    // Fogo, ar e fluidos

    /** Guardado em um campo privado do jogo; veja o mixin. */
    default int getRemainingFireTicks() {
        throw new AssertionError();
    }

    default void setRemainingFireTicks(int ticks) {
        throw new AssertionError();
    }

    default void igniteForTicks(int ticks) {
        if (getRemainingFireTicks() < ticks) setRemainingFireTicks(ticks);
    }

    default boolean fireImmune() {
        return entity().isImmuneToFire();
    }

    default int getMaxAirSupply() {
        return 300;
    }

    default int getAirSupply() {
        return entity().getAir();
    }

    default void setAirSupply(int air) {
        entity().setAir(air);
    }

    default boolean isInLava() {
        return entity().handleLavaMovement();
    }

    default boolean isEyeInFluid(TagKey<Fluid> fluid) {
        if (fluid == FluidTags.WATER) return entity().isInsideOfMaterial(Material.water);
        return fluid == FluidTags.LAVA && entity().isInsideOfMaterial(Material.lava);
    }

    /** O fluido em que os olhos estão, ou o vazio. */
    default FluidType getEyeInFluidType() {
        Entity entity = entity();
        double y = entity.posY + entity.getEyeHeight();
        BlockPos pos = BlockPos.containing(entity.posX, y, entity.posZ);
        FluidState state = entity.worldObj.getFluidState(pos);
        return !state.isEmpty() && y < pos.getY() + state.getHeight(entity.worldObj, pos) ? state.getFluidType()
            : Fluids.EMPTY.getFluidType();
    }

    // Nome

    default Component getName() {
        return Component.literal(entity().getCommandSenderName());
    }

    @Override
    default boolean hasAttachments() {
        return com.akashic.modern.neoforge.attachment.EntityAttachments.of(entity())
            .hasAttachments();
    }

    @Override
    default boolean hasData(AttachmentType<?> type) {
        return com.akashic.modern.neoforge.attachment.EntityAttachments.of(entity())
            .hasData(type);
    }

    @Override
    default <T> T getData(AttachmentType<T> type) {
        return com.akashic.modern.neoforge.attachment.EntityAttachments.of(entity())
            .getData(type);
    }

    @Override
    default <T> T setData(AttachmentType<T> type, T data) {
        return com.akashic.modern.neoforge.attachment.EntityAttachments.of(entity())
            .setData(type, data);
    }

    @Override
    default <T> T removeData(AttachmentType<T> type) {
        return com.akashic.modern.neoforge.attachment.EntityAttachments.of(entity())
            .removeData(type);
    }

    /** @return {@code null} se a entidade não oferece a capacidade */
    default <T, C> T getCapability(EntityCapability<T, C> capability, C context) {
        return capability.getCapability(entity(), context);
    }

    default <T> T getCapability(EntityCapability<T, Void> capability) {
        return getCapability(capability, null);
    }

    /** O {@code getDisplayName} moderno. Não tem o mesmo nome porque o do jogador do 1.7.10 devolve texto. */
    default Component getDisplayComponent() {
        return entity() instanceof EntityPlayer player ? Component.literal(player.getDisplayName()) : getName();
    }

    default boolean hasCustomName() {
        return entity() instanceof EntityLiving mob && mob.hasCustomNameTag();
    }

    default Component getCustomName() {
        return hasCustomName() ? Component.literal(((EntityLiving) entity()).getCustomNameTag()) : null;
    }

    default void setCustomName(Component name) {
        if (entity() instanceof EntityLiving mob) mob.setCustomNameTag(name == null ? "" : name.getString());
    }

    default String getScoreboardName() {
        return entity().getCommandSenderName();
    }

    // Itens largados

    default Collection<EntityItem> captureDrops() {
        return entity().captureDrops ? entity().capturedDrops : null;
    }

    /** Passa a guardar os itens largados na lista em vez de os pôr no mundo; {@code null} volta ao normal. */
    default Collection<EntityItem> captureDrops(Collection<EntityItem> into) {
        Entity e = entity();
        Collection<EntityItem> before = captureDrops();
        e.captureDrops = into != null;
        e.capturedDrops = into == null ? new ArrayList<>()
            : into instanceof ArrayList<EntityItem> list ? list : new ArrayList<>(into);
        return before;
    }

    default EntityItem spawnAtLocation(ItemStack stack) {
        return spawnAtLocation(stack, 0);
    }

    default EntityItem spawnAtLocation(ItemStack stack, float above) {
        return stack.isEmpty() || level().isRemote ? null : entity().entityDropItem(stack, above);
    }

    // Interação

    default InteractionResult interact(EntityPlayer player, InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND && entity().interactFirst(player) ? InteractionResult.SUCCESS
            : InteractionResult.PASS;
    }

    default InteractionResult interactAt(EntityPlayer player, Vec3 point, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    // Mundo

    default boolean isAlwaysTicking() {
        return entity() instanceof EntityPlayer;
    }

    default boolean isAddedToLevel() {
        return entity().addedToChunk;
    }

    default boolean shouldBeSaved() {
        return !entity().isDead;
    }

    /** O controle de volume que vale para os sons desta entidade. */
    default SoundSource getSoundSource() {
        Entity self = entity();
        if (self instanceof EntityPlayer) return SoundSource.PLAYERS;
        if (self instanceof IMob) return SoundSource.HOSTILE;
        if (self instanceof EntityItem || self instanceof EntityXPOrb) return SoundSource.AMBIENT;
        return SoundSource.NEUTRAL;
    }

    default void playSound(SoundEvent sound) {
        playSound(sound, 1, 1);
    }

    /** O próprio jogador não recebe do servidor o som que ele fez: o cliente dele já tocou. */
    default void playSound(SoundEvent sound, float volume, float pitch) {
        Entity self = entity();
        if (isSilent()) return;
        self.worldObj.playSound(
            self instanceof EntityPlayer player ? player : null,
            getX(),
            getY(),
            getZ(),
            sound,
            getSoundSource(),
            volume,
            pitch);
    }

    // Guardados no mixin: o 1.7.10 não tem entidade muda, sem gravidade nem presa em bloco que não seja teia.

    default boolean isSilent() {
        throw new AssertionError();
    }

    default void setSilent(boolean silent) {
        throw new AssertionError();
    }

    default boolean isNoGravity() {
        throw new AssertionError();
    }

    /** Só tem efeito nos itens largados. */
    default void setNoGravity(boolean value) {
        throw new AssertionError();
    }

    /** @param speed quanto sobra da velocidade em cada eixo no próximo movimento */
    default void makeStuckInBlock(BlockState state, Vec3 speed) {
        throw new AssertionError();
    }

    default DamageSources damageSources() {
        return DamageSources.INSTANCE;
    }

    /** Muda o identificador, que no 1.7.10 é um campo protegido; veja o mixin. */
    default void setUUID(UUID id) {
        throw new AssertionError();
    }

    /** Machuca por uma queda, como se a entidade tivesse acabado de tocar o chão. */
    default boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        throw new AssertionError();
    }

    /** Muda de lugar e de rotação de uma vez, sem que o desenho mostre o caminho. */
    default void absMoveTo(double x, double y, double z, float yaw, float pitch) {
        absMoveTo(x, y, z);
        absRotateTo(yaw, pitch);
    }

    default boolean isInvulnerable() {
        return entity().isEntityInvulnerable();
    }

    default void setInvulnerable(boolean value) {
        throw new AssertionError();
    }

    /** Se só um operador pode criar esta entidade com dados prontos, porque ela executa ou cria outras coisas. */
    default boolean onlyOpCanSetNbt() {
        Entity e = entity();
        return e instanceof EntityMinecartCommandBlock || e instanceof EntityMinecartMobSpawner
            || e instanceof EntityFallingBlock;
    }

    default NBTTagCompound serializeNBT() {
        return serializeNBT(null);
    }

    default void deserializeNBT(NBTTagCompound tag) {
        load(tag);
    }

    /** O item que o botão do meio do mouse dá. */
    default ItemStack getPickedResult(HitResult target) {
        return ItemStacks.wrap(entity().getPickedResult(new MovingObjectPosition(entity())));
    }

    /** Impede que um portal pegue a entidade de novo logo em seguida. */
    default void setPortalCooldown() {
        entity().timeUntilPortal = entity().getPortalCooldown();
    }

    default RegistryAccess registryAccess() {
        return level().registryAccess();
    }
}
