package com.akashic.modern.world.level.block;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.storage.loot.LootParams;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;
import com.akashic.modern.world.phys.shapes.BooleanOp;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import com.akashic.modern.ext.LevelExt;

/** Métodos estáticos de {@code Block} no jogo moderno. */
public final class BlockLogic {

    private static final VoxelShape CENTER_SUPPORT = Shapes.box16(7, 0, 7, 9, 10, 9);
    private static final VoxelShape RIGID_SUPPORT = Shapes
        .join(Shapes.block(), Shapes.box16(2, 0, 2, 14, 16, 14), BooleanOp.ONLY_FIRST);

    private BlockLogic() {}

    public static void popResource(World level, BlockPos pos, ItemStack stack) {
        level.popResource(pos, stack);
    }

    public static List<ItemStack> getDrops(BlockState state, WorldServer level, BlockPos pos, TileEntity be) {
        return getDrops(state, level, pos, be, null, ItemStacks.EMPTY);
    }

    public static List<ItemStack> getDrops(BlockState state, WorldServer level, BlockPos pos, TileEntity be,
        Entity entity, ItemStack tool) {
        if (state.getBlock() instanceof ModernBlock modern) {
            LootParams.Builder params = BlockLoot.params(level, pos, state)
                .withParameter(LootContextParams.TOOL, tool)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, be)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, entity);
            return modern.getDrops(state, params);
        }
        return LegacyDrops.get(state, level, pos, entity, tool);
    }

    public static List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (state.getBlock() instanceof ModernBlock modern)
            return modern.getDrops(state, params.withParameter(LootContextParams.BLOCK_STATE, state));
        return LegacyDrops.get(
            state,
            params.getLevel(),
            BlockPos.containing(params.getParameter(LootContextParams.ORIGIN)),
            params.getOptionalParameter(LootContextParams.THIS_ENTITY),
            params.getParameter(LootContextParams.TOOL));
    }

    public static void dropResources(BlockState state, World level, BlockPos pos) {
        dropResources(state, level, pos, null, null, ItemStacks.EMPTY);
    }

    public static void dropResources(BlockState state, World level, BlockPos pos, TileEntity be) {
        dropResources(state, level, pos, be, null, ItemStacks.EMPTY);
    }

    public static void dropResources(BlockState state, World level, BlockPos pos, TileEntity be, Entity entity,
        ItemStack tool) {
        if (!(level instanceof WorldServer server)) return;
        for (ItemStack stack : getDrops(state, server, pos, be, entity, tool)) level.popResource(pos, stack);
        state.spawnAfterBreak(server, pos, tool, true);
    }

    /**
     * Número que guarda bloco e metadata, com 16 bits para cada um. Não é o que o 1.7.10 usa no evento de quebra, onde só
     * cabem 256 metadatas; {@code LevelExt.levelEvent} cuida disso.
     */
    public static int getId(BlockState state) {
        int id = Block.getIdFromBlock(state.getBlock());
        if (id > 0xFFFF) throw new IllegalArgumentException("Bloco com número acima de 65535: " + state);
        return id | state.getMeta() << 16;
    }

    public static BlockState stateById(int id) {
        Block block = Block.getBlockById(id & 0xFFFF);
        return BlockState.of(block == null ? net.minecraft.init.Blocks.air : block, id >>> 16);
    }

    public static Block byItem(Item item) {
        return item instanceof ItemBlock block ? block.field_150939_a : net.minecraft.init.Blocks.air;
    }

    public static boolean shouldRenderFace(BlockState state, IBlockAccess level, BlockPos pos, Direction face,
        BlockPos neighbor) {
        return ModernBlock.shouldRenderFace(state, level, pos, face, neighbor);
    }

    public static boolean isShapeFullBlock(VoxelShape shape) {
        return !Shapes.joinIsNotEmpty(Shapes.block(), shape, BooleanOp.NOT_SAME);
    }

    public static boolean isFaceFull(VoxelShape shape, Direction face) {
        return isShapeFullBlock(shape.getFaceShape(face));
    }

    public static boolean canSupportCenter(World level, BlockPos pos, Direction face) {
        BlockState state = level.getBlockState(pos);
        return !Shapes.joinIsNotEmpty(
            state.getBlockSupportShape(level, pos)
                .getFaceShape(face),
            CENTER_SUPPORT,
            BooleanOp.ONLY_SECOND);
    }

    public static boolean canSupportRigidBlock(IBlockAccess level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !Shapes.joinIsNotEmpty(
            state.getBlockSupportShape(level, pos)
                .getFaceShape(Direction.UP),
            RIGID_SUPPORT,
            BooleanOp.ONLY_SECOND);
    }

    /** Ajusta o estado aos seis vizinhos, na ordem do jogo. */
    public static BlockState updateFromNeighbourShapes(BlockState state, World level, BlockPos pos) {
        for (Direction d : ModernBlock.SHAPE_ORDER) {
            BlockPos other = pos.relative(d);
            state = state.updateShape(d, level.getBlockState(other), level, pos, other);
        }
        return state;
    }

    /** Põe o estado novo no lugar, ou quebra o bloco se ele virou ar. */
    public static void updateOrDestroy(BlockState before, BlockState after, World level, BlockPos pos, int flags) {
        if (after == before) return;
        if (!after.isAir()) level.setBlock(pos, after, flags & ~LevelExt.UPDATE_SUPPRESS_DROPS);
        else if (!level.isRemote) level.destroyBlock(pos, (flags & LevelExt.UPDATE_SUPPRESS_DROPS) == 0);
    }
}
