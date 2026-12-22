package com.akashic.modern.world.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.block.ModernLiquidBlock;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.phys.Vec3;

/**
 * O fluido do port em que uma entidade está. O jogo só conhece água e lava; aqui ficam as regras do NeoForge para os
 * outros: ser levado pela correnteza, nadar, cair mais devagar e se afogar. A água e a lava continuam com o jogo.
 */
public final class FluidContact {

    /** O mixin da entidade implementa. */
    public interface Holder {

        FluidContact port$fluidContact();
    }

    /** Fundura a partir da qual dá para nadar para cima mesmo com os pés no chão. */
    private static final double SWIM_DEPTH = 0.4;
    /** Fundura a partir da qual um item solto boia. */
    private static final double FLOAT_DEPTH = 0.1;
    private static final double WEAKEST_PUSH = 0.0045;
    private static final double SWIM_SPEED = 0.04;

    private final Entity entity;
    private FluidType type;
    private double height;

    public FluidContact(Entity entity) {
        this.entity = entity;
    }

    public static FluidContact of(Entity entity) {
        return ((Holder) entity).port$fluidContact();
    }

    /** Uma vez por tique: descobre o fluido mais fundo em volta e aplica a correnteza dele. */
    public void update() {
        type = null;
        height = 0;
        World world = entity.worldObj;
        AxisAlignedBB box = entity.boundingBox;
        double floor = box.minY + 0.001;
        int x0 = Mth.floor(box.minX + 0.001), x1 = Mth.ceil(box.maxX - 0.001);
        int y0 = Mth.floor(floor), y1 = Mth.ceil(box.maxY - 0.001);
        int z0 = Mth.floor(box.minZ + 0.001), z1 = Mth.ceil(box.maxZ - 0.001);
        if (!world.checkChunksExist(x0, y0, z0, x1, y1, z1)) return;
        Vec3 flow = Vec3.ZERO;
        int cells = 0;
        for (int x = x0; x < x1; x++) for (int y = y0; y < y1; y++) for (int z = z0; z < z1; z++) {
            if (!(world.getBlock(x, y, z) instanceof ModernLiquidBlock)) continue;
            BlockPos pos = new BlockPos(x, y, z);
            FluidState state = world.getFluidState(pos);
            double depth = y + state.getHeight(world, pos) - floor;
            if (depth < 0) continue;
            if (type == null || depth > height) {
                type = state.getFluidType();
                height = depth;
            }
            if (!entity.isPushedByWater() || !state.getFluidType()
                .canPushEntity(entity)) continue;
            Vec3 here = state.getFlow(world, pos);
            flow = flow.add(height < SWIM_DEPTH ? here.scale(height) : here);
            cells++;
        }
        if (type == null) return;
        push(flow, cells);
        entity.fallDistance *= type.getFallDistanceModifier(entity);
        if (type.canExtinguish(entity) && entity.isBurning()) entity.extinguish();
        if (entity instanceof EntityPlayer player && player.worldObj.isRemote
            && player.isSneaking()
            && !player.capabilities.isFlying
            && type.canSwim(player)) player.motionY -= SWIM_SPEED;
    }

    private void push(Vec3 flow, int cells) {
        if (cells == 0 || flow.lengthSqr() == 0) return;
        Vec3 push = flow.scale(1.0 / cells);
        if (!(entity instanceof EntityPlayer)) push = push.normalize();
        push = push.scale(type.motionScale(entity));
        // Uma correnteza fraca ainda tira do lugar quem está parado.
        if (Math.abs(entity.motionX) < 0.003 && Math.abs(entity.motionZ) < 0.003 && push.length() < WEAKEST_PUSH)
            push = push.normalize()
                .scale(WEAKEST_PUSH);
        entity.motionX += push.x;
        entity.motionY += push.y;
        entity.motionZ += push.z;
    }

    /** Se os pés estão num fluido do port, e a entidade anda como na água. */
    public boolean slowsWalking() {
        return type != null && entity.worldObj.getFluidState(BlockPos.containing(entity.posX, entity.boundingBox.minY, entity.posZ))
            .getFluidType() == type;
    }

    /** Se pular é nadar para cima. */
    public boolean swimsUp() {
        return type != null && type.canSwim(entity) && (!entity.onGround || height > SWIM_DEPTH);
    }

    public boolean floats() {
        return type != null && height > FLOAT_DEPTH;
    }

    /** Se os olhos estão num fluido do port em que a criatura não respira. */
    public boolean drowns() {
        if (type == null || !(entity instanceof EntityLivingBase)) return false;
        FluidType eyes = entity.getEyeInFluidType();
        return !eyes.isAir() && !eyes.isVanilla() && eyes.canDrownIn(entity);
    }
}
