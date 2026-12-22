package com.akashic.modern.world.level.virtual;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.level.block.EntityBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.ticks.TickPriority;
import com.google.common.collect.ImmutableSetMultimap;

/**
 * Mundo que só existe na memória. É um {@link World} de verdade para os blocos e para os outros mods, mas nada dele é
 * gravado, nenhum evento anuncia a sua criação e nenhum chunk do mundo de origem é carregado.
 *
 * <p>
 * As filhas dizem o que há em cada lugar pelos métodos modernos, com {@link BlockPos}. Os do 1.7.10, com três números,
 * são todos respondidos por eles, para que as duas formas nunca discordem. O que uma filha não responde se comporta
 * como a classe {@code Level} do jogo moderno: não faz nada.
 */
public abstract class VirtualLevel extends World {

    private final World origin;

    protected VirtualLevel(World origin) {
        super(
            new VirtualSaveHandler(origin),
            origin.getWorldInfo()
                .getWorldName(),
            (WorldSettings) null,
            new VirtualProvider(origin.provider),
            origin.theProfiler);
        this.origin = origin;
        isRemote = origin.isRemote;
        difficultySetting = origin.difficultySetting;
        worldScoreboard = origin.getScoreboard();
        // Quem não é o mundo principal nunca tem chuva nem escurece.
        skylightSubtracted = 0;
        prevRainingStrength = rainingStrength = 0;
        prevThunderingStrength = thunderingStrength = 0;
    }

    /** Entidade nova para o bloco, já na posição, mas ainda sem mundo. {@code null} se ele não tem. */
    protected TileEntity createBlockEntity(BlockPos pos, BlockState state) {
        TileEntity be = state.getBlock() instanceof EntityBlock e ? e.newBlockEntity(pos, state)
            : state.getBlock()
                .createTileEntity(this, state.getMeta());
        if (be != null) {
            be.xCoord = pos.getX();
            be.yCoord = pos.getY();
            be.zCoord = pos.getZ();
        }
        return be;
    }

    /** Diz se a entidade ainda serve depois de o bloco dela mudar. */
    protected boolean isStillValid(TileEntity be, BlockState before, BlockState after) {
        if (be.getType() != null) return be.getType()
            .isValid(after);
        return after.hasBlockEntity() && !be.shouldRefresh(
            before.getBlock(),
            after.getBlock(),
            before.getMeta(),
            after.getMeta(),
            this,
            be.xCoord,
            be.yCoord,
            be.zCoord);
    }

    // O que as filhas respondem

    @Override
    public abstract BlockState getBlockState(BlockPos pos);

    @Override
    public boolean setBlock(BlockPos pos, BlockState state, int flags) {
        return false;
    }

    @Override
    public TileEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public void setBlockEntity(TileEntity be) {}

    @Override
    public void removeBlockEntity(BlockPos pos) {}

    @Override
    public void blockEntityChanged(BlockPos pos) {}

    @Override
    public boolean destroyBlock(BlockPos pos, boolean drop) {
        return super.func_147480_a(pos.getX(), pos.getY(), pos.getZ(), drop);
    }

    @Override
    public boolean hasChunk(int x, int z) {
        return chunkProvider.chunkExists(x, z);
    }

    @Override
    public boolean isLoaded(BlockPos pos) {
        return hasChunkAt(pos);
    }

    @Override
    public int getMaxBuildHeight() {
        return getMinBuildHeight() + getHeight();
    }

    @Override
    public boolean isOutsideBuildHeight(BlockPos pos) {
        return isOutsideBuildHeight(pos.getY());
    }

    @Override
    public boolean isOutsideBuildHeight(int y) {
        return y < getMinBuildHeight() || y >= getMaxBuildHeight();
    }

    @Override
    public int getBrightness(EnumSkyBlock layer, BlockPos pos) {
        return 0;
    }

    @Override
    public int getRawBrightness(BlockPos pos, int darken) {
        return Math.max(getBrightness(EnumSkyBlock.Sky, pos) - darken, getBrightness(EnumSkyBlock.Block, pos));
    }

    @Override
    public int getMaxLocalRawBrightness(BlockPos pos) {
        return getRawBrightness(pos, skylightSubtracted);
    }

    @Override
    public boolean canSeeSky(BlockPos pos) {
        return getBrightness(EnumSkyBlock.Sky, pos) >= 15;
    }

    @Override
    public void checkLight(BlockPos pos) {}

    @Override
    public boolean addFreshEntity(Entity entity) {
        return false;
    }

    @Override
    public List<Entity> getEntities(Entity except, AABB box, Predicate<? super Entity> filter) {
        return new ArrayList<>();
    }

    @Override
    public <T extends Entity> List<T> getEntitiesOfClass(Class<T> type, AABB box, Predicate<? super T> filter) {
        return new ArrayList<>();
    }

    @Override
    public Entity getEntity(int id) {
        return null;
    }

    @Override
    public void sendBlockUpdated(BlockPos pos, BlockState before, BlockState after, int flags) {}

    @Override
    public void setBlocksDirty(BlockPos pos, BlockState before, BlockState after) {}

    @Override
    public void updateNeighborsAt(BlockPos pos, Block block) {}

    @Override
    public void updateNeighborsAtExceptFromFacing(BlockPos pos, Block block, Direction skip) {}

    @Override
    public void neighborChanged(BlockPos pos, Block block, BlockPos from) {}

    @Override
    public void neighborChanged(BlockState state, BlockPos pos, Block block, BlockPos from, boolean isMoving) {}

    @Override
    public void updateNeighbourForOutputSignal(BlockPos pos, Block block) {}

    @Override
    public void scheduleTick(BlockPos pos, Block block, int delay) {}

    @Override
    public void scheduleTick(BlockPos pos, Block block, int delay, TickPriority priority) {}

    @Override
    public void scheduleTick(BlockPos pos, Fluid fluid, int delay) {}

    @Override
    public void scheduleTick(BlockPos pos, Fluid fluid, int delay, TickPriority priority) {}

    @Override
    public void blockEvent(BlockPos pos, Block block, int id, int param) {
        super.addBlockEvent(pos.getX(), pos.getY(), pos.getZ(), block, id, param);
    }

    @Override
    public void levelEvent(EntityPlayer except, int event, BlockPos pos, int data) {}

    @Override
    public void destroyBlockProgress(int breaker, BlockPos pos, int progress) {}

    @Override
    public void playSound(EntityPlayer except, double x, double y, double z, String sound, float volume, float pitch) {}

    @Override
    public void playLocalSound(double x, double y, double z, String sound, float volume, float pitch,
        boolean distanceDelay) {}

    @Override
    public void playSeededSound(EntityPlayer except, double x, double y, double z, Holder<SoundEvent> sound,
        SoundSource source, float volume, float pitch, long seed) {}

    @Override
    public void playSeededSound(EntityPlayer except, Entity entity, Holder<SoundEvent> sound, SoundSource source,
        float volume, float pitch, long seed) {}

    @Override
    public void playLocalSound(double x, double y, double z, SoundEvent sound, SoundSource source, float volume,
        float pitch, boolean distanceDelay) {}

    @Override
    public void addParticle(ParticleOptions particle, double x, double y, double z, double vx, double vy, double vz) {}

    @Override
    public void addParticle(ParticleOptions particle, boolean force, double x, double y, double z, double vx,
        double vy, double vz) {}

    @Override
    public void addAlwaysVisibleParticle(ParticleOptions particle, double x, double y, double z, double vx, double vy,
        double vz) {}

    @Override
    public void addAlwaysVisibleParticle(ParticleOptions particle, boolean force, double x, double y, double z,
        double vx, double vy, double vz) {}

    // As perguntas do 1.7.10, respondidas pelos métodos de cima

    @Override
    public final Block getBlock(int x, int y, int z) {
        return getBlockState(new BlockPos(x, y, z)).getBlock();
    }

    @Override
    public final int getBlockMetadata(int x, int y, int z) {
        return getBlockState(new BlockPos(x, y, z)).getMeta();
    }

    @Override
    public final TileEntity getTileEntity(int x, int y, int z) {
        return getBlockEntity(new BlockPos(x, y, z));
    }

    @Override
    public final boolean setBlock(int x, int y, int z, Block block, int meta, int flags) {
        return setBlock(new BlockPos(x, y, z), BlockState.of(block, meta), flags);
    }

    @Override
    public final boolean setBlockMetadataWithNotify(int x, int y, int z, int meta, int flags) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState before = getBlockState(pos);
        return before.getMeta() != meta && setBlock(pos, before.withMeta(meta), flags);
    }

    @Override
    public final boolean func_147480_a(int x, int y, int z, boolean drop) {
        return destroyBlock(new BlockPos(x, y, z), drop);
    }

    @Override
    public final void setTileEntity(int x, int y, int z, TileEntity be) {
        if (be == null) return;
        be.xCoord = x;
        be.yCoord = y;
        be.zCoord = z;
        setBlockEntity(be);
    }

    @Override
    public final void removeTileEntity(int x, int y, int z) {
        removeBlockEntity(new BlockPos(x, y, z));
    }

    @Override
    public final void markTileEntityChunkModified(int x, int y, int z, TileEntity be) {
        blockEntityChanged(new BlockPos(x, y, z));
    }

    @Override
    public void addTileEntity(TileEntity be) {}

    @Override
    public void func_147457_a(TileEntity be) {}

    @Override
    protected IChunkProvider createChunkProvider() {
        return new VirtualChunkProvider(this);
    }

    @Override
    protected final boolean chunkExists(int x, int z) {
        return hasChunk(x, z);
    }

    @Override
    public final boolean blockExists(int x, int y, int z) {
        return isLoaded(new BlockPos(x, y, z));
    }

    /** O original só olha alturas de 0 a 255, e aqui pode haver blocos fora delas. */
    @Override
    public boolean checkChunksExist(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        for (int x = minX >> 4; x <= maxX >> 4; x++)
            for (int z = minZ >> 4; z <= maxZ >> 4; z++) if (!hasChunk(x, z)) return false;
        return true;
    }

    @Override
    public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean unloaded) {
        return getBlock(x, y, z).isSideSolid(this, x, y, z, side);
    }

    @Override
    public boolean isBlockNormalCubeDefault(int x, int y, int z, boolean unloaded) {
        return getBlock(x, y, z).isNormalCube(this, x, y, z);
    }

    @Override
    public int getBlockLightOpacity(int x, int y, int z) {
        return getBlock(x, y, z).getLightOpacity(this, x, y, z);
    }

    @Override
    public final int getSavedLightValue(EnumSkyBlock layer, int x, int y, int z) {
        return getBrightness(layer, new BlockPos(x, y, z));
    }

    @Override
    public final int getSkyBlockTypeBrightness(EnumSkyBlock layer, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!getBlock(x, y, z).getUseNeighborBrightness()) return getBrightness(layer, pos);
        int light = 0;
        for (Direction side : Direction.values())
            if (side != Direction.DOWN) light = Math.max(light, getBrightness(layer, pos.relative(side)));
        return light;
    }

    @Override
    public final int getBlockLightValue(int x, int y, int z) {
        return getMaxLocalRawBrightness(new BlockPos(x, y, z));
    }

    @Override
    public final int getBlockLightValue_do(int x, int y, int z, boolean neighbors) {
        return getMaxLocalRawBrightness(new BlockPos(x, y, z));
    }

    @Override
    public final int getFullBlockLightValue(int x, int y, int z) {
        return getRawBrightness(new BlockPos(x, y, z), 0);
    }

    @Override
    public final boolean canBlockSeeTheSky(int x, int y, int z) {
        return canSeeSky(new BlockPos(x, y, z));
    }

    @Override
    public void setLightValue(EnumSkyBlock layer, int x, int y, int z, int value) {}

    @Override
    public boolean updateLightByType(EnumSkyBlock layer, int x, int y, int z) {
        return false;
    }

    @Override
    public final boolean func_147451_t(int x, int y, int z) {
        checkLight(new BlockPos(x, y, z));
        return false;
    }

    @Override
    public void func_147479_m(int x, int y, int z) {}

    @Override
    public int getHeightValue(int x, int z) {
        return getMinBuildHeight();
    }

    @Override
    public int getChunkHeightMapMinimum(int x, int z) {
        return getMinBuildHeight();
    }

    @Override
    public int getPrecipitationHeight(int x, int z) {
        return getHeightValue(x, z);
    }

    @Override
    public final boolean spawnEntityInWorld(Entity entity) {
        return addFreshEntity(entity);
    }

    @Override
    public final Entity getEntityByID(int id) {
        return getEntity(id);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public final List getEntitiesWithinAABBExcludingEntity(Entity except, AxisAlignedBB box, IEntitySelector filter) {
        return getEntities(except, AABB.of(box), e -> filter == null || filter.isEntityApplicable(e));
    }

    @Override
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public final List selectEntitiesWithinAABB(Class type, AxisAlignedBB box, IEntitySelector filter) {
        return getEntitiesOfClass(
            (Class<Entity>) type,
            AABB.of(box),
            e -> filter == null || filter.isEntityApplicable(e));
    }

    @Override
    public final void markBlockForUpdate(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = getBlockState(pos);
        sendBlockUpdated(pos, state, state, UPDATE_ALL);
    }

    @Override
    public void markBlockRangeForRenderUpdate(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {}

    @Override
    public void markBlocksDirtyVertical(int x, int z, int from, int to) {}

    @Override
    public void markAndNotifyBlock(int x, int y, int z, Chunk chunk, Block before, Block after, int flags) {}

    @Override
    public final void notifyBlocksOfNeighborChange(int x, int y, int z, Block block) {
        updateNeighborsAt(new BlockPos(x, y, z), block);
    }

    @Override
    public final void notifyBlocksOfNeighborChange(int x, int y, int z, Block block, int side) {
        updateNeighborsAtExceptFromFacing(new BlockPos(x, y, z), block, Direction.from3DDataValue(side));
    }

    @Override
    public final void notifyBlockOfNeighborChange(int x, int y, int z, Block block) {
        BlockPos pos = new BlockPos(x, y, z);
        neighborChanged(pos, block, pos);
    }

    @Override
    public final void func_147453_f(int x, int y, int z, Block block) {
        updateNeighbourForOutputSignal(new BlockPos(x, y, z), block);
    }

    @Override
    public final void scheduleBlockUpdate(int x, int y, int z, Block block, int delay) {
        scheduleTick(new BlockPos(x, y, z), block, delay);
    }

    @Override
    public final void scheduleBlockUpdateWithPriority(int x, int y, int z, Block block, int delay, int priority) {
        scheduleTick(new BlockPos(x, y, z), block, delay, TickPriority.byValue(priority));
    }

    @Override
    public final void addBlockEvent(int x, int y, int z, Block block, int id, int param) {
        blockEvent(new BlockPos(x, y, z), block, id, param);
    }

    @Override
    public final void playAuxSFX(int event, int x, int y, int z, int data) {
        levelEvent(null, event, new BlockPos(x, y, z), data);
    }

    @Override
    public final void playAuxSFXAtEntity(EntityPlayer except, int event, int x, int y, int z, int data) {
        levelEvent(except, event, new BlockPos(x, y, z), data);
    }

    @Override
    public final void destroyBlockInWorldPartially(int breaker, int x, int y, int z, int progress) {
        destroyBlockProgress(breaker, new BlockPos(x, y, z), progress);
    }

    @Override
    public void playSoundAtEntity(Entity entity, String sound, float volume, float pitch) {}

    @Override
    public void playSoundToNearExcept(EntityPlayer except, String sound, float volume, float pitch) {}

    @Override
    public void playSoundEffect(double x, double y, double z, String sound, float volume, float pitch) {}

    @Override
    public final void playSound(double x, double y, double z, String sound, float volume, float pitch,
        boolean distanceDelay) {
        playLocalSound(x, y, z, sound, volume, pitch, distanceDelay);
    }

    @Override
    public void playRecord(String record, int x, int y, int z) {}

    @Override
    public void playBroadcastSound(int event, int x, int y, int z, int data) {}

    @Override
    public void spawnParticle(String particle, double x, double y, double z, double vx, double vy, double vz) {}

    @Override
    public void tick() {}

    @Override
    public void updateEntities() {}

    @Override
    public void setItemData(String name, WorldSavedData data) {}

    @Override
    @SuppressWarnings("rawtypes")
    public WorldSavedData loadItemData(Class type, String name) {
        return null;
    }

    @Override
    public int getUniqueDataId(String key) {
        return 0;
    }

    @Override
    public ImmutableSetMultimap<ChunkCoordIntPair, Ticket> getPersistentChunks() {
        return ImmutableSetMultimap.of();
    }

    @Override
    protected int func_152379_p() {
        return 0;
    }

    /** Mundo de onde vêm a dimensão, a hora e as regras. */
    protected final World origin() {
        return origin;
    }
}
