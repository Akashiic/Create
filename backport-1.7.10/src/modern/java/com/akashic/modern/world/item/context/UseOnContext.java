package com.akashic.modern.world.item.context;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

/** Uso de um item em um bloco. O jogador pode ser nulo (dispensers, deployers, contraptions). */
public class UseOnContext {

    private final World level;
    private final EntityPlayer player;
    private final InteractionHand hand;
    private final ItemStack stack;
    protected final BlockHitResult hitResult;

    public UseOnContext(EntityPlayer player, InteractionHand hand, BlockHitResult hitResult) {
        this(player.worldObj, player, hand, player.getItemInHand(hand), hitResult);
    }

    public UseOnContext(World level, EntityPlayer player, InteractionHand hand, ItemStack stack,
        BlockHitResult hitResult) {
        this.level = level;
        this.player = player;
        this.hand = hand;
        this.stack = stack;
        this.hitResult = hitResult;
    }

    public final BlockHitResult getHitResult() {
        return hitResult;
    }

    public BlockPos getClickedPos() {
        return hitResult.getBlockPos();
    }

    public Direction getClickedFace() {
        return hitResult.getDirection();
    }

    public Vec3 getClickLocation() {
        return hitResult.getLocation();
    }

    public boolean isInside() {
        return hitResult.isInside();
    }

    public ItemStack getItemInHand() {
        return stack;
    }

    public EntityPlayer getPlayer() {
        return player;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public World getLevel() {
        return level;
    }

    public Direction getHorizontalDirection() {
        return player == null ? Direction.NORTH : player.getDirection();
    }

    public boolean isSecondaryUseActive() {
        return player != null && player.isSneaking();
    }

    public float getRotation() {
        return player == null ? 0 : player.rotationYaw;
    }
}
