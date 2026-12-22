package com.akashic.modern.world.item.context;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;

public class BlockPlaceContext extends UseOnContext {

    private final BlockPos relativePos;
    protected boolean replaceClicked;

    public BlockPlaceContext(UseOnContext context) {
        this(
            context.getLevel(),
            context.getPlayer(),
            context.getHand(),
            context.getItemInHand(),
            context.getHitResult());
    }

    public BlockPlaceContext(EntityPlayer player, InteractionHand hand, ItemStack stack, BlockHitResult hit) {
        this(player.worldObj, player, hand, stack, hit);
    }

    public BlockPlaceContext(World level, EntityPlayer player, InteractionHand hand, ItemStack stack,
        BlockHitResult hit) {
        super(level, player, hand, stack, hit);
        relativePos = hit.getBlockPos().relative(hit.getDirection());
        // Uma laje pergunta se foi nela mesma que se clicou, para só então completar o bloco.
        replaceClicked = true;
        replaceClicked = replaceable(hit.getBlockPos());
    }

    private boolean replaceable(BlockPos p) {
        Block block = getLevel().getBlock(p.getX(), p.getY(), p.getZ());
        return block instanceof ModernBlock ? getLevel().getBlockState(p)
            .canBeReplaced(this) : block.isReplaceable(getLevel(), p.getX(), p.getY(), p.getZ());
    }

    /** Contexto para uma posição já resolvida pelo {@code ItemBlock} do 1.7.10. */
    public static BlockPlaceContext at(World level, EntityPlayer player, ItemStack stack, BlockPos target,
        Direction face, Vec3 location) {
        BlockHitResult hit = new BlockHitResult(location, face, target, false);
        return new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, stack, hit) {

            {
                replaceClicked = true;
            }
        };
    }

    /** O mesmo uso, mas na posição {@code pos} e pela face {@code face}. */
    public static BlockPlaceContext at(BlockPlaceContext context, BlockPos pos, Direction face) {
        Vec3 location = new Vec3(
            pos.getX() + 0.5 + face.getStepX() * 0.5,
            pos.getY() + 0.5 + face.getStepY() * 0.5,
            pos.getZ() + 0.5 + face.getStepZ() * 0.5);
        return new BlockPlaceContext(
            context.getLevel(),
            context.getPlayer(),
            context.getHand(),
            context.getItemInHand(),
            new BlockHitResult(location, face, pos, false));
    }

    @Override
    public BlockPos getClickedPos() {
        return replaceClicked ? super.getClickedPos() : relativePos;
    }

    public boolean canPlace() {
        return replaceClicked || replaceable(getClickedPos());
    }

    public boolean replacingClickedOnBlock() {
        return replaceClicked;
    }

    public Direction getNearestLookingDirection() {
        return getPlayer() == null ? getClickedFace().getOpposite() : Direction.orderedByNearest(getPlayer())[0];
    }

    public Direction getNearestLookingVerticalDirection() {
        return getPlayer() != null && getPlayer().rotationPitch < 0 ? Direction.UP : Direction.DOWN;
    }

    public Direction[] getNearestLookingDirections() {
        if (getPlayer() == null) return Direction.values();
        Direction[] looking = Direction.orderedByNearest(getPlayer());
        if (replaceClicked) return looking;
        List<Direction> ordered = new ArrayList<>(List.of(looking));
        Direction against = getClickedFace().getOpposite();
        ordered.remove(against);
        ordered.add(0, against);
        return ordered.toArray(Direction[]::new);
    }
}
