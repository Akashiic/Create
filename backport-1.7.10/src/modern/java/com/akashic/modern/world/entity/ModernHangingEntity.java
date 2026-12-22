package com.akashic.modern.world.entity;

import java.util.function.Predicate;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import org.apache.logging.log4j.LogManager;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.Mirror;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

/**
 * Entidade presa em uma face de bloco, como um quadro. Não herda da {@code EntityHanging} do 1.7.10 porque aquela só
 * aceita paredes e tamanhos contados em pixels de quadro.
 */
public abstract class ModernHangingEntity extends ModernEntity {

    protected static final Predicate<Entity> HANGING_ENTITY = ModernHangingEntity::isHanging;

    private static final int CHECK_INTERVAL = 100;

    /** Bloco de ar em que ela está. */
    protected BlockPos pos;
    /** Lado para onde ela olha; o apoio fica no lado contrário. */
    protected Direction direction = Direction.SOUTH;
    private int sinceCheck;

    protected ModernHangingEntity(EntityType<?> type, World level) {
        super(type, level);
    }

    protected ModernHangingEntity(EntityType<?> type, World level, BlockPos pos) {
        this(type, level);
        this.pos = pos;
    }

    public BlockPos getPos() {
        return pos;
    }

    @Override
    public Direction getDirection() {
        return direction;
    }

    protected void setDirection(Direction value) {
        if (!value.getAxis()
            .isHorizontal()) throw new IllegalArgumentException("Direção vertical: " + value);
        direction = value;
        setYRot(value.get2DDataValue() * 90);
        prevRotationYaw = rotationYaw;
        recalculateBoundingBox();
    }

    protected abstract AABB calculateBoundingBox(BlockPos pos, Direction direction);

    protected void recalculateBoundingBox() {
        if (direction == null || pos == null) return;
        AABB box = calculateBoundingBox(pos, direction);
        Vec3 center = box.getCenter();
        setPosRaw(center.x, center.y, center.z);
        setBoundingBox(box);
    }

    @Override
    public void setPos(double x, double y, double z) {
        pos = BlockPos.containing(x, y, z);
        recalculateBoundingBox();
        isAirBorne = true;
    }

    /** O tamanho sai da caixa calculada. */
    @Override
    public void refreshDimensions() {}

    @Override
    public void tick() {
        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;
        if (worldObj.isRemote) return;
        if (posY < -64) onBelowWorld();
        if (sinceCheck++ < CHECK_INTERVAL) return;
        sinceCheck = 0;
        if (isRemoved() || survives()) return;
        discard();
        dropItem(null);
    }

    /** Se o lugar está livre, tem apoio em toda a área e nenhuma outra entidade pendurada. */
    public boolean survives() {
        if (!worldObj.noCollision(this)) return false;
        AABB support = getBoundingBoxAABB().move(
            direction.getStepX() * -0.5,
            direction.getStepY() * -0.5,
            direction.getStepZ() * -0.5)
            .deflate(1.0E-7);
        for (BlockPos p : BlockPos.betweenClosed(
            BlockPos.containing(support.minX, support.minY, support.minZ),
            BlockPos.containing(support.maxX, support.maxY, support.maxZ))) if (!canHangOn(p)) return false;
        return worldObj.getEntities(this, getBoundingBoxAABB(), ModernHangingEntity::isHanging)
            .isEmpty();
    }

    private boolean canHangOn(BlockPos p) {
        return worldObj.getBlockState(p)
            .isSolid() || net.minecraft.block.BlockRedstoneDiode.isRedstoneRepeaterBlockID(worldObj.getBlock(p.getX(), p.getY(), p.getZ()));
    }

    /** Serve para as do port e para as do jogo, que não têm classe em comum. */
    public static boolean isHanging(Entity other) {
        return other instanceof ModernHangingEntity || other instanceof EntityHanging;
    }

    /** @param breaker quem a derrubou, ou {@code null} se foi falta de apoio */
    public abstract void dropItem(Entity breaker);

    public abstract void playPlacementSound();

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (!(attacker instanceof EntityPlayer player)) return false;
        return !worldObj.mayInteract(player, pos) || hurt(DamageSource.causePlayerDamage(player), 0);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) return false;
        if (isRemoved() || worldObj.isRemote) return true;
        kill();
        markHurt();
        dropItem(source.getEntity());
        return true;
    }

    @Override
    public void move(MoverType type, Vec3 motion) {
        fallIfMoved(motion.lengthSqr());
    }

    @Override
    public void push(double x, double y, double z) {
        fallIfMoved(x * x + y * y + z * z);
    }

    private void fallIfMoved(double distanceSquared) {
        if (worldObj.isRemote || isRemoved() || distanceSquared <= 0) return;
        kill();
        dropItem(null);
    }

    @Override
    public void thunderHit(WorldServer level, EntityLightningBolt bolt) {}

    /** O item sai um pouco para a frente, para não nascer dentro do apoio. */
    @Override
    public EntityItem spawnAtLocation(ItemStack stack, float above) {
        EntityItem item = new EntityItem(
            worldObj,
            posX + direction.getStepX() * 0.15F,
            posY + above,
            posZ + direction.getStepZ() * 0.15F,
            stack);
        item.delayBeforeCanPickup = 10;
        worldObj.addFreshEntity(item);
        return item;
    }

    @Override
    public float rotate(Rotation rotation) {
        if (direction.getAxis()
            .isHorizontal()) direction = rotation.rotate(direction);
        return super.rotate(rotation);
    }

    @Override
    public float mirror(Mirror mirror) {
        return rotate(mirror.getRotation(direction));
    }

    @Override
    public void addAdditionalSaveData(NBTTagCompound tag) {
        tag.setInteger("TileX", pos.getX());
        tag.setInteger("TileY", pos.getY());
        tag.setInteger("TileZ", pos.getZ());
    }

    @Override
    public void readAdditionalSaveData(NBTTagCompound tag) {
        BlockPos saved = new BlockPos(tag.getInteger("TileX"), tag.getInteger("TileY"), tag.getInteger("TileZ"));
        if (saved.closerThan(blockPosition(), 16)) pos = saved;
        else LogManager.getLogger("Create")
            .error("Entidade pendurada longe do bloco dela, que devia ser {}", saved);
    }

    @Override
    protected boolean repositionEntityAfterLoad() {
        return false;
    }
}
