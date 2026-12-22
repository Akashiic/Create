package com.akashic.modern.ext;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Stream;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.akashic.modern.network.chat.Component;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.attachment.AttachmentType;
import com.akashic.modern.neoforge.attachment.EntityAttachments;
import com.akashic.modern.neoforge.attachment.IAttachmentHolder;
import com.akashic.modern.neoforge.capabilities.EntityCapability;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.entity.MoverType;
import com.akashic.modern.world.level.ClipContext;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

/** Métodos do jogo moderno acrescentados a {@link Entity}. */
public interface EntityExt extends IAttachmentHolder {

    private Entity entity() {
        return (Entity) this;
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

    default float getEyeHeight(com.akashic.modern.world.entity.Pose pose) {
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

    default boolean isNoGravity() {
        return false;
    }

    default boolean isSpectator() {
        return false;
    }

    default boolean isCrouching() {
        return entity().isSneaking();
    }

    default boolean isSteppingCarefully() {
        return entity().isSneaking();
    }

    default boolean isSuppressingBounce() {
        return entity().isSneaking();
    }

    default boolean isUnderWater() {
        return entity().isInsideOfMaterial(net.minecraft.block.material.Material.water);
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

    default boolean startRiding(Entity vehicle, boolean force) {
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

    default boolean saveAsPassenger(NBTTagCompound tag) {
        return entity().writeToNBTOptional(tag);
    }

    default NBTTagCompound saveWithoutId(NBTTagCompound tag) {
        entity().writeToNBT(tag);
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

    default Component getName() {
        return Component.literal(entity().getCommandSenderName());
    }

    @Override
    default boolean hasAttachments() {
        return EntityAttachments.of(entity())
            .hasAttachments();
    }

    @Override
    default boolean hasData(AttachmentType<?> type) {
        return EntityAttachments.of(entity())
            .hasData(type);
    }

    @Override
    default <T> T getData(AttachmentType<T> type) {
        return EntityAttachments.of(entity())
            .getData(type);
    }

    @Override
    default <T> T setData(AttachmentType<T> type, T data) {
        return EntityAttachments.of(entity())
            .setData(type, data);
    }

    @Override
    default <T> T removeData(AttachmentType<T> type) {
        return EntityAttachments.of(entity())
            .removeData(type);
    }

    /** @return {@code null} se a entidade não oferece a capacidade */
    default <T, C> T getCapability(EntityCapability<T, C> capability, C context) {
        return capability.getCapability(entity(), context);
    }

    default <T> T getCapability(EntityCapability<T, Void> capability) {
        return getCapability(capability, null);
    }
}
