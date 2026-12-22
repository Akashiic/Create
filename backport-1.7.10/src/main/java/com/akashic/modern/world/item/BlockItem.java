package com.akashic.modern.world.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.CollisionContext;

/** Item de um {@link ModernBlock}. A colocação segue os passos do jogo moderno. */
public class BlockItem extends ItemBlock {

    private final ModernBlock block;

    /** Construtor que o {@code GameRegistry.registerBlock} usa. */
    public BlockItem(Block block) {
        super(block);
        this.block = (ModernBlock) block;
    }

    public ModernBlock getBlock() {
        return block;
    }

    public InteractionResult useOn(UseOnContext context) {
        return place(new BlockPlaceContext(context));
    }

    public InteractionResult place(BlockPlaceContext context) {
        if (!context.canPlace()) return InteractionResult.FAIL;
        BlockPlaceContext updated = updatePlacementContext(context);
        if (updated == null) return InteractionResult.FAIL;
        BlockState state = getPlacementState(updated);
        if (state == null || !placeBlock(updated, state)) return InteractionResult.FAIL;

        World level = updated.getLevel();
        BlockPos pos = updated.getClickedPos();
        EntityPlayer player = updated.getPlayer();
        ItemStack stack = updated.getItemInHand();
        BlockState placed = level.getBlockState(pos);
        if (placed.is(state.getBlock())) {
            updateCustomBlockEntityTag(pos, level, player, stack, placed);
            if (placed.getBlock() instanceof ModernBlock m) m.setPlacedBy(level, pos, placed, player, stack);
        }
        Block.SoundType sound = placed.getBlock().stepSound;
        level.playSoundEffect(
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            sound.func_150496_b(),
            (sound.getVolume() + 1) / 2,
            sound.getPitch() * 0.8F);
        // No criativo o 1.7.10 devolve a quantidade depois de usar o item.
        stack.shrink(1);
        return InteractionResult.sidedSuccess(level.isRemote);
    }

    public BlockPlaceContext updatePlacementContext(BlockPlaceContext context) {
        return context;
    }

    protected boolean updateCustomBlockEntityTag(BlockPos pos, World level, EntityPlayer player, ItemStack stack,
        BlockState state) {
        return false;
    }

    protected BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = block.getStateForPlacement(context);
        return state != null && canPlace(context, state) ? state : null;
    }

    protected boolean mustSurvive() {
        return true;
    }

    protected boolean canPlace(BlockPlaceContext context, BlockState state) {
        World level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (level.isOutsideBuildHeight(pos)) return false;
        EntityPlayer player = context.getPlayer();
        if (player != null && !player.canPlayerEdit(
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            context.getClickedFace()
                .get3DDataValue(),
            context.getItemInHand())) return false;
        if (mustSurvive() && !state.canSurvive(level, pos)) return false;
        for (AABB box : state.getCollisionShape(level, pos, CollisionContext.of(player))
            .toAabbs()) {
            AxisAlignedBB moved = box.move(pos)
                .toLegacy();
            if (!level.checkNoEntityCollision(moved)) return false;
        }
        return true;
    }

    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        return context.getLevel()
            .setBlock(context.getClickedPos(), state, LevelExt.UPDATE_ALL_IMMEDIATE);
    }

    // Encaminhamento do 1.7.10

    @Override
    public final boolean onItemUse(ItemStack stack, EntityPlayer player, World level, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        BlockHitResult hit = new BlockHitResult(
            new Vec3(x + hitX, y + hitY, z + hitZ),
            Direction.from3DDataValue(side),
            new BlockPos(x, y, z),
            false);
        return useOn(new UseOnContext(level, player, InteractionHand.MAIN_HAND, stack, hit)).consumesAction();
    }

    @Override
    public boolean func_150936_a(World level, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
        // Pergunta que o cliente faz antes de onItemUse. A resposta de verdade é dada lá, com o ponto clicado.
        return true;
    }

    @Override
    public String getUnlocalizedName() {
        return block.getUnlocalizedName();
    }
}
