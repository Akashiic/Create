package com.akashic.modern.ext;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.WaterBridge;
import com.akashic.modern.world.phys.AABB;

/** Métodos do jogo moderno acrescentados a {@link World}. */
public interface LevelExt {

    int UPDATE_NEIGHBORS = 1;
    int UPDATE_CLIENTS = 2;
    int UPDATE_INVISIBLE = 4;
    int UPDATE_IMMEDIATE = 8;
    int UPDATE_KNOWN_SHAPE = 16;
    int UPDATE_SUPPRESS_DROPS = 32;
    int UPDATE_MOVE_BY_PISTON = 64;
    int UPDATE_ALL = 3;
    int UPDATE_ALL_IMMEDIATE = 11;

    private World self() {
        return (World) this;
    }

    default boolean setBlock(BlockPos pos, BlockState state, int flags) {
        World world = self();
        boolean waterChanged = false;
        if (state.getBlock() instanceof ModernBlock modern && modern.getStateDefinition().isWaterloggable()) {
            waterChanged = WaterBridge.get().isWaterlogged(world, pos) != state.isWaterlogged();
        }
        boolean changed = ModernBlock.withFlags(
            flags,
            () -> world.setBlock(pos.getX(), pos.getY(), pos.getZ(), state.getBlock(), state.getMeta(), flags));
        // A água só pode ser gravada depois do bloco, porque a NeoStates confere se ele a aceita.
        if (waterChanged && !world.isRemote) WaterBridge.get().setWaterlogged(world, pos, state.isWaterlogged());
        return changed || waterChanged;
    }

    default boolean setBlockAndUpdate(BlockPos pos, BlockState state) {
        return setBlock(pos, state, UPDATE_ALL);
    }

    default boolean removeBlock(BlockPos pos, boolean isMoving) {
        return setBlock(pos, BlockState.of(Blocks.air), UPDATE_ALL | (isMoving ? UPDATE_MOVE_BY_PISTON : 0));
    }

    default boolean destroyBlock(BlockPos pos, boolean drop) {
        return self().func_147480_a(pos.getX(), pos.getY(), pos.getZ(), drop);
    }

    default void setBlockEntity(TileEntity be) {
        self().setTileEntity(be.xCoord, be.yCoord, be.zCoord, be);
    }

    default void removeBlockEntity(BlockPos pos) {
        self().removeTileEntity(pos.getX(), pos.getY(), pos.getZ());
    }

    default boolean isLoaded(BlockPos pos) {
        return self().blockExists(pos.getX(), pos.getY(), pos.getZ());
    }

    default boolean isOutsideBuildHeight(BlockPos pos) {
        return pos.getY() < 0 || pos.getY() >= self().getHeight();
    }

    default int getMinBuildHeight() {
        return 0;
    }

    default int getMaxBuildHeight() {
        return self().getHeight();
    }

    default long getGameTime() {
        return self().getTotalWorldTime();
    }

    default long getDayTime() {
        return self().getWorldTime();
    }

    default void updateNeighborsAt(BlockPos pos, Block block) {
        self().notifyBlocksOfNeighborChange(pos.getX(), pos.getY(), pos.getZ(), block);
    }

    default void updateNeighborsAtExceptFromFacing(BlockPos pos, Block block, Direction skip) {
        self().notifyBlocksOfNeighborChange(pos.getX(), pos.getY(), pos.getZ(), block, skip.get3DDataValue());
    }

    default void neighborChanged(BlockPos pos, Block block, BlockPos from) {
        self().notifyBlockOfNeighborChange(pos.getX(), pos.getY(), pos.getZ(), block);
    }

    default void updateNeighbourForOutputSignal(BlockPos pos, Block block) {
        self().func_147453_f(pos.getX(), pos.getY(), pos.getZ(), block);
    }

    default void sendBlockUpdated(BlockPos pos, BlockState before, BlockState after, int flags) {
        self().markBlockForUpdate(pos.getX(), pos.getY(), pos.getZ());
    }

    default void blockEntityChanged(BlockPos pos) {
        TileEntity be = self().getBlockEntity(pos);
        self().markTileEntityChunkModified(pos.getX(), pos.getY(), pos.getZ(), be);
    }

    default void scheduleTick(BlockPos pos, Block block, int delay) {
        self().scheduleBlockUpdate(pos.getX(), pos.getY(), pos.getZ(), block, delay);
    }

    default void blockEvent(BlockPos pos, Block block, int id, int param) {
        self().addBlockEvent(pos.getX(), pos.getY(), pos.getZ(), block, id, param);
    }

    /** Sinal que o bloco em {@code pos} emite para quem está do lado {@code side}, no sentido do jogo moderno. */
    default int getSignal(BlockPos pos, Direction side) {
        return self().getIndirectPowerLevelTo(pos.getX(), pos.getY(), pos.getZ(), side.get3DDataValue());
    }

    default int getDirectSignal(BlockPos pos, Direction side) {
        return self().isBlockProvidingPowerTo(pos.getX(), pos.getY(), pos.getZ(), side.get3DDataValue());
    }

    default int getDirectSignalTo(BlockPos pos) {
        return self().getBlockPowerInput(pos.getX(), pos.getY(), pos.getZ());
    }

    default boolean hasSignal(BlockPos pos, Direction side) {
        return getSignal(pos, side) > 0;
    }

    default boolean hasNeighborSignal(BlockPos pos) {
        return self().isBlockIndirectlyGettingPowered(pos.getX(), pos.getY(), pos.getZ());
    }

    default int getBestNeighborSignal(BlockPos pos) {
        return self().getStrongestIndirectPower(pos.getX(), pos.getY(), pos.getZ());
    }

    default int getBrightness(EnumSkyBlock layer, BlockPos pos) {
        return self().getSavedLightValue(layer, pos.getX(), pos.getY(), pos.getZ());
    }

    default boolean canSeeSky(BlockPos pos) {
        return self().canBlockSeeTheSky(pos.getX(), pos.getY(), pos.getZ());
    }

    default boolean isRainingAt(BlockPos pos) {
        return self().canLightningStrikeAt(pos.getX(), pos.getY(), pos.getZ());
    }

    default boolean mayInteract(EntityPlayer player, BlockPos pos) {
        return self().canMineBlock(player, pos.getX(), pos.getY(), pos.getZ());
    }

    default boolean addFreshEntity(Entity entity) {
        return self().spawnEntityInWorld(entity);
    }

    default List<Entity> getEntities(Entity except, AABB box) {
        return getEntities(except, box, e -> true);
    }

    default List<Entity> getEntities(Entity except, AABB box, Predicate<? super Entity> filter) {
        return self().getEntitiesWithinAABBExcludingEntity(except, box.toLegacy(), filter::test);
    }

    default <T extends Entity> List<T> getEntitiesOfClass(Class<T> type, AABB box) {
        return getEntitiesOfClass(type, box, e -> true);
    }

    @SuppressWarnings("unchecked")
    default <T extends Entity> List<T> getEntitiesOfClass(Class<T> type, AABB box, Predicate<? super T> filter) {
        AxisAlignedBB legacy = box.toLegacy();
        return self().selectEntitiesWithinAABB(type, legacy, e -> filter.test((T) e));
    }

    default boolean noCollision(AABB box) {
        return noCollision(null, box);
    }

    default boolean noCollision(Entity entity, AABB box) {
        World world = self();
        return (entity == null ? world.func_147461_a(box.toLegacy())
            : world.getCollidingBoundingBoxes(entity, box.toLegacy())).isEmpty();
    }

    default void playSound(EntityPlayer except, BlockPos pos, String sound, float volume, float pitch) {
        playSound(except, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, volume, pitch);
    }

    default void playSound(EntityPlayer except, double x, double y, double z, String sound, float volume,
        float pitch) {
        World world = self();
        // Como no jogo moderno: no servidor todos ouvem menos `except`; no cliente só ouve quem causou.
        if (world.isRemote) world.playSound(x, y, z, sound, volume, pitch, false);
        else if (except == null) world.playSoundEffect(x, y, z, sound, volume, pitch);
        else ModernBlock.playSoundExcept(world, except, x, y, z, sound, volume, pitch);
    }

    default void playLocalSound(double x, double y, double z, String sound, float volume, float pitch,
        boolean distanceDelay) {
        self().playSound(x, y, z, sound, volume, pitch, distanceDelay);
    }

    default void levelEvent(EntityPlayer except, int event, BlockPos pos, int data) {
        self().playAuxSFXAtEntity(except, event, pos.getX(), pos.getY(), pos.getZ(), data);
    }

    /** Solta um item no centro do bloco, com o mesmo espalhamento do jogo moderno. */
    default void popResource(BlockPos pos, ItemStack stack) {
        World world = self();
        if (world.isRemote || stack == null || stack.stackSize <= 0) return;
        if (!world.getGameRules().getGameRuleBooleanValue("doTileDrops")) return;
        double x = pos.getX() + 0.5 + (world.rand.nextDouble() - 0.5) * 0.5;
        double y = pos.getY() + 0.5 + (world.rand.nextDouble() - 0.5) * 0.5 - 0.125;
        double z = pos.getZ() + 0.5 + (world.rand.nextDouble() - 0.5) * 0.5;
        EntityItem entity = new EntityItem(world, x, y, z, stack);
        entity.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(entity);
    }
}
