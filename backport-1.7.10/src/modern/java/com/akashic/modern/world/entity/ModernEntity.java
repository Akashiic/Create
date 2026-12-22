package com.akashic.modern.world.entity;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.akashic.modern.neoforge.event.EventHooks;
import com.akashic.modern.network.syncher.EntityDataAccessor;
import com.akashic.modern.network.syncher.SynchedEntityData;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

import io.netty.buffer.ByteBuf;

/**
 * Classe mãe das entidades do port. Os métodos do 1.7.10 que o jogo chama passam pelo equivalente moderno, que as
 * subclasses redefinem, e a versão moderna daqui faz o que o 1.7.10 faria.
 */
public abstract class ModernEntity extends Entity implements PortEntity {

    private final EntityState state;
    /** Mesmo objeto de {@code rand}, com o nome do jogo moderno. */
    protected final Random random;
    protected final SynchedEntityData entityData;
    /** Desenha mesmo fora da tela. */
    public boolean noCulling;

    public ModernEntity(EntityType<?> type, World level) {
        super(level);
        state = new EntityState(this, type);
        random = rand;
        state.setDimensions(type.getDimensions());
        SynchedEntityData.Builder data = new SynchedEntityData.Builder(this);
        defineSynchedData(data);
        entityData = data.build();
        state.setData(entityData);
        setPos(0, 0, 0);
        ignoreFrustumCheck = true;
    }

    @Override
    public final EntityState port$state() {
        return state;
    }

    // Dados sincronizados

    /** O jogo chama isto antes de existir qualquer campo; os valores do port entram por {@link #defineSynchedData}. */
    @Override
    protected final void entityInit() {}

    protected abstract void defineSynchedData(SynchedEntityData.Builder builder);

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {}

    @Override
    public void onSyncedDataUpdated(List<SynchedEntityData.DataValue<?>> values) {}

    @Override
    public final void writeSpawnData(ByteBuf buffer) {
        state.writeSpawnData(buffer);
    }

    @Override
    public final void readSpawnData(ByteBuf buffer) {
        state.readSpawnData(buffer);
    }

    // Tick

    @Override
    public final void onUpdate() {
        tick();
    }

    @Override
    public void tick() {
        super.onUpdate();
    }

    @Override
    public final void onEntityUpdate() {
        isImmuneToFire = fireImmune();
        state.belowWorld = posY < -64;
        super.onEntityUpdate();
        if (state.belowWorld) {
            state.belowWorld = false;
            onBelowWorld();
        }
    }

    protected void onBelowWorld() {
        discard();
    }

    @Override
    public boolean fireImmune() {
        return modernType().fireImmune();
    }

    @Override
    public final boolean handleWaterMovement() {
        return updateInWaterStateAndDoFluidPushing();
    }

    protected boolean updateInWaterStateAndDoFluidPushing() {
        return super.handleWaterMovement();
    }

    /** O 1.7.10 faz o respingo dentro de {@link #handleWaterMovement}; quem não quer respingo redefine aquele. */
    protected void doWaterSplashEffect() {}

    @Override
    public final boolean doesEntityNotTriggerPressurePlate() {
        return isIgnoringBlockTriggers();
    }

    public boolean isIgnoringBlockTriggers() {
        return super.doesEntityNotTriggerPressurePlate();
    }

    @Override
    protected boolean canTriggerWalking() {
        return getMovementEmission();
    }

    /** Se andar faz barulho e aciona o bloco de baixo. */
    protected boolean getMovementEmission() {
        return true;
    }

    // Posição e tamanho

    @Override
    public final void setPosition(double x, double y, double z) {
        if (state == null) super.setPosition(x, y, z);
        else setPos(x, y, z);
    }

    @Override
    public void setPos(double x, double y, double z) {
        setPosRaw(x, y, z);
        setBoundingBox(makeBoundingBox());
    }

    protected AABB makeBoundingBox() {
        return state.dimensions()
            .makeBoundingBox(position());
    }

    /** Posição guardada. Não sai da caixa, que em algumas entidades do port não começa nos pés. */
    @Override
    public Vec3 position() {
        return new Vec3(posX, posY, posZ);
    }

    @Override
    public double getY() {
        return posY;
    }

    @Override
    public Vec3 getPositionAt(float partialTicks) {
        return new Vec3(
            prevPosX + (posX - prevPosX) * partialTicks,
            prevPosY + (posY - prevPosY) * partialTicks,
            prevPosZ + (posZ - prevPosZ) * partialTicks);
    }

    @Override
    public final void moveEntity(double x, double y, double z) {
        move(MoverType.SELF, new Vec3(x, y, z));
    }

    @Override
    public void move(MoverType type, Vec3 motion) {
        double x = posX - boundingBox.minX;
        double y = posY - boundingBox.minY;
        double z = posZ - boundingBox.minZ;
        super.moveEntity(motion.x, motion.y, motion.z);
        // O 1.7.10 tira a posição do meio da caixa, o que só vale para a caixa padrão.
        setPos(boundingBox.minX + x, boundingBox.minY + y, boundingBox.minZ + z);
    }

    @Override
    public final void addVelocity(double x, double y, double z) {
        push(x, y, z);
    }

    @Override
    public void push(double x, double y, double z) {
        super.addVelocity(x, y, z);
    }

    @Override
    public final void applyEntityCollision(Entity other) {
        push(other);
    }

    @Override
    public void push(Entity other) {
        super.applyEntityCollision(other);
    }

    @Override
    public final void setLocationAndAngles(double x, double y, double z, float yaw, float pitch) {
        moveTo(x, y, z, yaw, pitch);
    }

    @Override
    public final void setDeltaMovement(double x, double y, double z) {
        setDeltaMovement(new Vec3(x, y, z));
    }

    @Override
    public void setDeltaMovement(Vec3 motion) {
        motionX = motion.x;
        motionY = motion.y;
        motionZ = motion.z;
    }

    @Override
    public final float getEyeHeight() {
        return state.dimensions()
            .eyeHeight();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return modernType().getDimensions();
    }

    @Override
    public final Pose getPose() {
        return state.pose();
    }

    @Override
    public void setPose(Pose pose) {
        if (pose == state.pose()) return;
        state.setPose(pose);
        refreshDimensions();
    }

    public void refreshDimensions() {
        Pose pose = getPose();
        state.setDimensions(EventHooks.getEntitySizeForge(this, pose, state.dimensions(), getDimensions(pose)));
        setPos(posX, posY, posZ);
    }

    protected final EntityAttachments getAttachments() {
        return state.dimensions()
            .attachments();
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        setPos(x, y, z);
        setYRot(yaw % 360);
        setXRot(pitch % 360);
    }

    @Override
    public final void port$lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        lerpTo(x, y, z, yaw, pitch, steps);
    }

    @Override
    public final void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int steps) {
        lerpTo(x, y, z, yaw, pitch, steps);
    }

    public void lerpMotion(double x, double y, double z) {
        setDeltaMovement(x, y, z);
    }

    @Override
    public final void port$lerpMotion(double x, double y, double z) {
        lerpMotion(x, y, z);
    }

    @Override
    public final void setVelocity(double x, double y, double z) {
        lerpMotion(x, y, z);
    }

    /** Se é este lado do jogo que decide a posição. */
    @Override
    public boolean isControlledByLocalInstance() {
        return getControllingPassenger() instanceof EntityPlayer player ? player.isLocalPlayer() : !worldObj.isRemote;
    }

    public EntityLivingBase getControllingPassenger() {
        return null;
    }

    /** Manda a velocidade aos jogadores no próximo tick. */
    protected void markHurt() {
        velocityChanged = true;
    }

    // Desenho

    /** O jogo só pergunta isto, porque {@code ignoreFrustumCheck} o faz pular a conta dele; o resto é do renderizador. */
    @Override
    public final boolean isInRangeToRender3d(double x, double y, double z) {
        return EntityState.renderCheck.test(this, x, y, z);
    }

    @Override
    public boolean shouldRender(double x, double y, double z) {
        return shouldRenderAtSqrDistance(getDistanceSq(x, y, z));
    }

    @Override
    public final boolean isInRangeToRenderDist(double distanceSquared) {
        return shouldRenderAtSqrDistance(distanceSquared);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distanceSquared) {
        AABB box = getBoundingBoxAABB();
        double range = (box.hasNaN() ? 1 : box.getSize()) * 64 * renderDistanceWeight;
        return distanceSquared < range * range;
    }

    @Override
    public boolean isCullingDisabled() {
        return noCulling;
    }

    // Fim de vida

    @Override
    public final void setDead() {
        remove(RemovalReason.DISCARDED);
    }

    public void remove(RemovalReason reason) {
        setRemoved(reason);
    }

    @Override
    public final void setRemoved(RemovalReason reason) {
        state.removed(reason);
        super.setDead();
    }

    @Override
    public final boolean isRemoved() {
        return isDead || state.removalReason() != null;
    }

    public final RemovalReason getRemovalReason() {
        return state.removalReason();
    }

    /** O {@code kill()} do jogo moderno, com o nome que a conversão dá a ele. */
    @Override
    public void killEntity() {
        remove(RemovalReason.KILLED);
    }

    /** O jogo chama isto quando a entidade cai do mundo, e o moderno tem um método só para esse caso. */
    @Override
    public final void kill() {
        if (!state.belowWorld) killEntity();
    }

    @Override
    public void onClientRemoval() {}

    @Override
    public void onAddedToLevel() {}

    @Override
    public void onRemovedFromLevel() {}

    // Dano e interação

    @Override
    public final boolean attackEntityFrom(DamageSource source, float amount) {
        return hurt(source, amount);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return super.attackEntityFrom(source, amount);
    }

    public boolean isInvulnerableTo(DamageSource source) {
        return isDead || isEntityInvulnerable() && source != DamageSource.outOfWorld;
    }

    @Override
    public final void onStruckByLightning(EntityLightningBolt bolt) {
        thunderHit((WorldServer) worldObj, bolt);
    }

    public void thunderHit(WorldServer level, EntityLightningBolt bolt) {
        super.onStruckByLightning(bolt);
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return false;
    }

    @Override
    public final void setFire(int seconds) {
        igniteForTicks(seconds * 20);
    }

    @Override
    public void igniteForTicks(int ticks) {
        if (getRemainingFireTicks() < ticks) setRemainingFireTicks(ticks);
    }

    @Override
    public final boolean interactFirst(EntityPlayer player) {
        InteractionHand hand = InteractionHand.MAIN_HAND;
        Vec3 clicked = port$clickedPoint(player);
        InteractionResult at = interactAt(player, clicked, hand);
        return at.consumesAction() || interact(player, hand).consumesAction();
    }

    /** O 1.7.10 não manda onde o clique acertou, então cada lado refaz a conta pelo olhar do jogador. */
    private Vec3 port$clickedPoint(EntityPlayer player) {
        Vec3 from = player.getEyePosition();
        Vec3 to = from.add(
            player.getLookAngle()
                .scale(8));
        return getBoundingBoxAABB().clip(from, to)
            .orElse(position())
            .subtract(position());
    }

    @Override
    public InteractionResult interact(EntityPlayer player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult interactAt(EntityPlayer player, Vec3 point, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    public final boolean hitByEntity(Entity attacker) {
        return skipAttackInteraction(attacker);
    }

    public boolean skipAttackInteraction(Entity attacker) {
        return false;
    }

    @Override
    public final boolean canBeCollidedWith() {
        return isPickable();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public final boolean canBePushed() {
        return isPushable();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    /** Se os outros param nela como em um bloco. É o {@code canBeCollidedWith} moderno, nome que aqui é outra coisa. */
    @Override
    public boolean isSolidForOthers() {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return other.isSolidForOthers() && !isPassengerOfSameVehicle(other);
    }

    @Override
    public final AxisAlignedBB getBoundingBox() {
        return isSolidForOthers() ? boundingBox : null;
    }

    @Override
    public final AxisAlignedBB getCollisionBox(Entity other) {
        return other instanceof PortEntity && canCollideWith(other) ? other.boundingBox : null;
    }

    @Override
    public final ItemStack getPickedResult(MovingObjectPosition target) {
        return getPickedResult(new EntityHitResult(this));
    }

    public ItemStack getPickedResult(HitResult target) {
        return null;
    }

    // Passageiros

    @Override
    public final List<Entity> getPassengers() {
        return state == null ? List.of() : state.passengers();
    }

    /** Se esta entidade aceita montar em outra. */
    protected boolean canRide(Entity vehicle) {
        return Riding.wantsToRide(this);
    }

    protected boolean canAddPassenger(Entity rider) {
        return getPassengers().isEmpty();
    }

    @Override
    public final boolean port$canAddPassenger(Entity rider) {
        return canAddPassenger(rider);
    }

    protected void addPassenger(Entity rider) {
        state.addPassenger(rider);
    }

    @Override
    public final void port$addPassenger(Entity rider) {
        addPassenger(rider);
    }

    protected void removePassenger(Entity rider) {
        state.removePassenger(rider);
    }

    @Override
    public final void port$removePassenger(Entity rider) {
        removePassenger(rider);
    }

    @Override
    public final void updateRiderPosition() {
        for (Entity rider : getPassengers()) positionRider(rider);
    }

    public final void positionRider(Entity rider) {
        Riding.positionRider(this, rider);
    }

    protected void positionRider(Entity rider, MoveFunction move) {
        Riding.positionByAttachments(this, rider, move);
    }

    @Override
    public final void port$positionRider(Entity rider, MoveFunction move) {
        positionRider(rider, move);
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity rider) {
        return position().add(getPassengerAttachmentPoint(rider, state.dimensions(), 1));
    }

    protected Vec3 getPassengerAttachmentPoint(Entity rider, EntityDimensions dimensions, float scale) {
        return dimensions.attachments()
            .getClamped(EntityAttachment.PASSENGER, getPassengers().indexOf(rider), rotationYaw);
    }

    @Override
    public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        return getAttachments().get(EntityAttachment.VEHICLE, 0, rotationYaw);
    }

    /** Chamado quando o passageiro vira a cabeça, para o veículo limitar o quanto. */
    public void onPassengerTurned(Entity rider) {}

    @Override
    public final void mountEntity(Entity vehicle) {
        if (vehicle == null) stopRiding();
        else super.mountEntity(vehicle);
    }

    @Override
    public void stopRiding() {
        super.mountEntity(null);
    }

    public boolean hasExactlyOnePlayerPassenger() {
        return state.hasExactlyOnePlayerPassenger();
    }

    // Disco

    @Override
    public final void writeToNBT(NBTTagCompound tag) {
        saveWithoutId(tag);
    }

    @Override
    public NBTTagCompound saveWithoutId(NBTTagCompound tag) {
        super.writeToNBT(tag);
        // Quem grava os passageiros é o veículo, e não o contrário como no 1.7.10.
        tag.removeTag("Riding");
        Riding.savePassengers(this, tag);
        return tag;
    }

    @Override
    public final void readFromNBT(NBTTagCompound tag) {
        load(tag);
    }

    @Override
    public void load(NBTTagCompound tag) {
        super.readFromNBT(tag);
    }

    @Override
    protected final boolean shouldSetPosAfterLoading() {
        return repositionEntityAfterLoad();
    }

    protected boolean repositionEntityAfterLoad() {
        return true;
    }

    /** Usado ao gravar o chunk. */
    @Override
    public final boolean writeToNBTOptional(NBTTagCompound tag) {
        return shouldBeSaved() && saveAsPassenger(tag);
    }

    @Override
    public boolean shouldBeSaved() {
        return state.shouldBeSaved();
    }

    @Override
    public final boolean saveAsPassenger(NBTTagCompound tag) {
        RemovalReason reason = state.removalReason();
        if (reason != null && !reason.shouldSave() || !modernType().canSerialize()) return false;
        tag.setString("id", getEncodeId());
        saveWithoutId(tag);
        return true;
    }

    @Override
    protected final void writeEntityToNBT(NBTTagCompound tag) {
        addAdditionalSaveData(tag);
    }

    @Override
    protected final void readEntityFromNBT(NBTTagCompound tag) {
        readAdditionalSaveData(tag);
    }

    protected abstract void addAdditionalSaveData(NBTTagCompound tag);

    protected abstract void readAdditionalSaveData(NBTTagCompound tag);

    /** Manda um pacote só para um jogador que acabou de começar a ver a entidade. */
    @Override
    public void startSeenByPlayer(EntityPlayerMP player) {}

    @Override
    public void stopSeenByPlayer(EntityPlayerMP player) {}
}
