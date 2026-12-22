package com.akashic.modern.ext;

import com.akashic.modern.world.entity.EntityType;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.HolderLookup;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.RegistryAccess;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticlePacket;
import com.akashic.modern.core.particles.ParticleSpawner;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundPacket;
import com.akashic.modern.sounds.SoundPlayer;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.world.TickRateManager;
import com.akashic.modern.world.item.alchemy.PotionBrewing;
import com.akashic.modern.world.item.crafting.RecipeManager;
import com.akashic.modern.world.level.ClipContext;
import com.akashic.modern.world.level.Dimensions;
import com.akashic.modern.world.level.RayCast;
import com.akashic.modern.world.level.block.BeehiveBlock;
import com.akashic.modern.world.level.block.LiquidBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.dimension.DimensionType;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.WaterBridge;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.ticks.LevelTicks;
import com.akashic.modern.world.ticks.TickPriority;
import com.akashic.modern.neoforge.capabilities.BlockCapability;
import com.akashic.modern.neoforge.capabilities.CapabilityListeners;
import com.akashic.modern.neoforge.capabilities.ICapabilityInvalidationListener;
import net.minecraft.world.EnumDifficulty;
import java.util.ArrayList;
import com.akashic.modern.core.Holder;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.damagesource.DamageSources;
import com.akashic.modern.world.level.border.WorldBorder;
import com.akashic.modern.world.level.saveddata.DimensionDataStorage;
import com.akashic.modern.world.level.levelgen.Heightmap;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;
import com.akashic.modern.world.level.block.LevelEvent;
import net.minecraft.util.DamageSource;
import net.minecraft.world.Explosion;
import com.akashic.modern.world.level.ExplosionInteraction;
import com.akashic.modern.world.level.ModernExplosion;
import com.akashic.modern.world.level.gameevent.GameEvent;

/** Métodos do jogo moderno acrescentados a {@link World}. */
public interface LevelExt {

    ResourceKey<World> OVERWORLD = Dimensions.key(0);
    ResourceKey<World> NETHER = Dimensions.key(-1);
    ResourceKey<World> END = Dimensions.key(1);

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
        BeehiveBlock.beforePlacing(world, pos, state);
        boolean changed = ModernBlock.withFlags(
            flags,
            () -> keepsBlockEntity(world, pos, state)
                ? world.setBlockMetadataWithNotify(pos.getX(), pos.getY(), pos.getZ(), state.getMeta(), flags)
                : world.setBlock(pos.getX(), pos.getY(), pos.getZ(), blockToPlace(state), state.getMeta(), flags));
        // A água só pode ser gravada depois do bloco: a NeoStates confere se ele a aceita, e o alaga sozinha quando ele
        // entra no lugar de uma fonte, mesmo que o estado peça um bloco seco.
        if (!(state.getBlock() instanceof ModernBlock modern) || !modern.getStateDefinition().isWaterloggable()
            || world.getBlock(pos.getX(), pos.getY(), pos.getZ()) != modern
            || WaterBridge.get().isWaterlogged(world, pos) == state.isWaterlogged()) return changed;
        WaterBridge.get().setWaterlogged(world, pos, state.isWaterlogged());
        if (!changed && (flags & UPDATE_NEIGHBORS) != 0)
            world.notifyBlockChange(pos.getX(), pos.getY(), pos.getZ(), modern);
        return true;
    }

    /**
     * Se só o metadata de um bloco com bloco de entidade vai mudar. O jogo moderno mantém o bloco de entidade nesse caso,
     * mas o {@code setBlock} do 1.7.10 trata a troca como quebra: um baú girado derrubaria o que tem dentro. Os blocos
     * do port já cuidam disso sozinhos.
     */
    private static boolean keepsBlockEntity(World world, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        return !(block instanceof ModernBlock) && world.getBlock(pos.getX(), pos.getY(), pos.getZ()) == block
            && block.hasTileEntity(state.getMeta())
            && world.getTileEntity(pos.getX(), pos.getY(), pos.getZ()) != null;
    }

    /** A água e a lava entram no mundo correndo, e param sozinhas quando não há para onde ir. */
    private static Block blockToPlace(BlockState state) {
        Block block = state.getBlock();
        if (block == Blocks.water) return Blocks.flowing_water;
        return block == Blocks.lava ? Blocks.flowing_lava : block;
    }

    default boolean setBlockAndUpdate(BlockPos pos, BlockState state) {
        return setBlock(pos, state, UPDATE_ALL);
    }

    default boolean removeBlock(BlockPos pos, boolean isMoving) {
        return setBlock(
            pos,
            self().getFluidState(pos).createLegacyBlock(),
            UPDATE_ALL | (isMoving ? UPDATE_MOVE_BY_PISTON : 0));
    }

    default boolean destroyBlock(BlockPos pos, boolean drop) {
        FluidState fluid = self().getFluidState(pos);
        boolean destroyed = self().func_147480_a(pos.getX(), pos.getY(), pos.getZ(), drop);
        // A água que estava dentro do bloco fica.
        if (destroyed && !fluid.isEmpty()) setBlock(pos, fluid.createLegacyBlock(), UPDATE_ALL);
        return destroyed;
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

    default boolean isOutsideBuildHeight(int y) {
        return y < 0 || y >= self().getHeight();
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

    /** Agenda o escoamento do fluido em {@code pos}, esteja ele num bloco líquido ou dentro de outro bloco. */
    default void scheduleTick(BlockPos pos, Fluid fluid, int delay) {
        Block block = self().getBlock(pos.getX(), pos.getY(), pos.getZ());
        if (block instanceof LiquidBlock) scheduleTick(pos, block, delay);
        else WaterBridge.get()
            .scheduleTick(self(), pos, delay);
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

    @SuppressWarnings("unchecked")
    default <T extends Entity> List<T> getEntities(EntityType<T> type, AABB box, Predicate<? super T> filter) {
        return (List<T>) getEntities((Entity) null, box, e -> e.getType() == type && filter.test((T) e));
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
        event = switch (event) {
            case LevelEvent.PARTICLES_DESTROY_BLOCK -> LevelEvent.DESTROY_BLOCK_STATE;
            case LevelEvent.PARTICLES_SHOOT_SMOKE -> LevelEvent.SHOOT_SMOKE_DIRECTION;
            default -> event;
        };
        self().playAuxSFXAtEntity(except, event, pos.getX(), pos.getY(), pos.getZ(), data);
    }

    /** Solta um item no centro do bloco, com o mesmo espalhamento do jogo moderno. */
    default void popResource(BlockPos pos, ItemStack stack) {
        World world = self();
        // Ao desfazer uma colocação cancelada, o bloco volta a ser item na mão do jogador; soltar outro duplicaria.
        if (world.isRemote || world.restoringBlockSnapshots || stack == null || stack.stackSize <= 0) return;
        if (!world.getGameRules().getGameRuleBooleanValue("doTileDrops")) return;
        double x = pos.getX() + 0.5 + (world.rand.nextDouble() - 0.5) * 0.5;
        double y = pos.getY() + 0.5 + (world.rand.nextDouble() - 0.5) * 0.5 - 0.125;
        double z = pos.getZ() + 0.5 + (world.rand.nextDouble() - 0.5) * 0.5;
        EntityItem entity = new EntityItem(world, x, y, z, stack);
        entity.delayBeforeCanPickup = 10;
        world.spawnEntityInWorld(entity);
    }

    default Random getRandom() {
        return self().rand;
    }

    default ResourceKey<World> dimension() {
        return Dimensions.key(self().provider.dimensionId);
    }

    default DimensionType dimensionType() {
        return DimensionType.of(self().provider);
    }

    default RegistryAccess registryAccess() {
        return RegistryAccess.GLOBAL;
    }

    default <T> HolderLookup<T> holderLookup(ResourceKey<? extends Registry<? extends T>> key) {
        return RegistryAccess.GLOBAL.lookupOrThrow(key);
    }

    default MinecraftServer getServer() {
        return self() instanceof WorldServer ? MinecraftServer.getServer() : null;
    }

    default TickRateManager tickRateManager() {
        return TickRateManager.NORMAL;
    }

    default LevelTicks<Block> getBlockTicks() {
        return LevelTicks.blocks(self());
    }

    /** Os líquidos do 1.7.10 correm pelas atualizações dos blocos deles. */
    default LevelTicks<Fluid> getFluidTicks() {
        return LevelTicks.fluids(self());
    }

    default void scheduleTick(BlockPos pos, Block block, int delay, TickPriority priority) {
        self().scheduleBlockUpdateWithPriority(pos.getX(), pos.getY(), pos.getZ(), block, delay, priority.getValue());
    }

    default void scheduleTick(BlockPos pos, Fluid fluid, int delay, TickPriority priority) {
        Block block = self().getBlock(pos.getX(), pos.getY(), pos.getZ());
        if (block instanceof LiquidBlock) scheduleTick(pos, block, delay, priority);
        else scheduleTick(pos, fluid, delay);
    }

    default BlockHitResult clip(ClipContext context) {
        return RayCast.clip(self(), context);
    }

    default Entity getEntity(UUID id) {
        for (Object e : self().loadedEntityList) if (((Entity) e).getUniqueID().equals(id)) return (Entity) e;
        return null;
    }

    default Entity getEntity(int id) {
        return self().getEntityByID(id);
    }

    default EntityPlayer getPlayerByUUID(UUID id) {
        return self().func_152378_a(id);
    }

    @SuppressWarnings("unchecked")
    default List<EntityPlayer> players() {
        return self().playerEntities;
    }

    default Chunk getChunkAt(BlockPos pos) {
        return self().getChunkFromBlockCoords(pos.getX(), pos.getZ());
    }

    default Chunk getChunk(int x, int z) {
        return self().getChunkFromChunkCoords(x, z);
    }

    default boolean hasChunk(int x, int z) {
        return self().getChunkProvider()
            .chunkExists(x, z);
    }

    default boolean hasChunkAt(BlockPos pos) {
        return hasChunk(pos.getX() >> 4, pos.getZ() >> 4);
    }

    default boolean isInWorldBounds(BlockPos pos) {
        return isInSpawnableBounds(pos);
    }

    static boolean isInSpawnableBounds(BlockPos pos) {
        return pos.getY() >= 0 && pos.getY() < 256
            && pos.getX() >= -30000000
            && pos.getZ() >= -30000000
            && pos.getX() < 30000000
            && pos.getZ() < 30000000;
    }

    default int getSeaLevel() {
        return 63;
    }

    default int getRawBrightness(BlockPos pos, int darken) {
        return self().getBlockLightValue_do(pos.getX(), pos.getY(), pos.getZ(), true);
    }

    default int getMaxLocalRawBrightness(BlockPos pos) {
        return self().getBlockLightValue(pos.getX(), pos.getY(), pos.getZ());
    }

    default void destroyBlockProgress(int breaker, BlockPos pos, int progress) {
        self().destroyBlockInWorldPartially(breaker, pos.getX(), pos.getY(), pos.getZ(), progress);
    }

    default boolean destroyBlock(BlockPos pos, boolean drop, Entity entity) {
        return destroyBlock(pos, drop);
    }

    default void addParticle(ParticleOptions particle, double x, double y, double z, double vx, double vy, double vz) {
        ParticleSpawner.get()
            .add(self(), particle, false, false, x, y, z, vx, vy, vz);
    }

    default void addParticle(ParticleOptions particle, boolean force, double x, double y, double z, double vx,
        double vy, double vz) {
        ParticleSpawner.get()
            .add(self(), particle, force, false, x, y, z, vx, vy, vz);
    }

    default void addAlwaysVisibleParticle(ParticleOptions particle, double x, double y, double z, double vx, double vy,
        double vz) {
        ParticleSpawner.get()
            .add(self(), particle, false, true, x, y, z, vx, vy, vz);
    }

    default void addAlwaysVisibleParticle(ParticleOptions particle, boolean force, double x, double y, double z,
        double vx, double vy, double vz) {
        ParticleSpawner.get()
            .add(self(), particle, force, true, x, y, z, vx, vy, vz);
    }

    /**
     * Manda as partículas do servidor para quem está a até 32 blocos.
     *
     * @param count quantas, espalhadas ao acaso; zero manda uma só, e então a distância é a velocidade dela
     * @return quantos jogadores as receberam
     */
    default int sendParticles(ParticleOptions particle, double x, double y, double z, int count, double dx, double dy,
        double dz, double speed) {
        ParticlePacket packet = new ParticlePacket(particle, false, x, y, z, count, dx, dy, dz, speed);
        int sent = 0;
        for (EntityPlayer player : players())
            if (player instanceof EntityPlayerMP receiver && packet.sendTo(receiver)) sent++;
        return sent;
    }

    /** Manda as partículas para um jogador só. Forçadas, chegam a até 512 blocos. */
    default boolean sendParticles(EntityPlayerMP player, ParticleOptions particle, boolean force, double x, double y,
        double z, int count, double dx, double dy, double dz, double speed) {
        return player.worldObj == self()
            && new ParticlePacket(particle, force, x, y, z, count, dx, dy, dz, speed).sendTo(player);
    }

    default void playSound(EntityPlayer except, BlockPos pos, SoundEvent sound, SoundSource source, float volume,
        float pitch) {
        playSound(except, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, source, volume, pitch);
    }

    default void playSound(EntityPlayer except, BlockPos pos, SoundEvent sound, SoundSource source) {
        playSound(except, pos, sound, source, 1, 1);
    }

    /** Só um jogador pode ter ouvido o som antes dos outros; vindo de qualquer outra entidade, todos ouvem. */
    default void playSound(Entity except, BlockPos pos, SoundEvent sound, SoundSource source, float volume,
        float pitch) {
        playSound(except instanceof EntityPlayer player ? player : null, pos, sound, source, volume, pitch);
    }

    default void playSound(EntityPlayer except, double x, double y, double z, SoundEvent sound, SoundSource source,
        float volume, float pitch) {
        playSeededSound(except, x, y, z, sound, source, volume, pitch, 0);
    }

    default void playSound(EntityPlayer except, double x, double y, double z, Holder<SoundEvent> sound,
        SoundSource source, float volume, float pitch) {
        playSeededSound(except, x, y, z, sound, source, volume, pitch, 0);
    }

    /** O som acompanha a entidade. */
    default void playSound(EntityPlayer except, Entity entity, SoundEvent sound, SoundSource source, float volume,
        float pitch) {
        playSeededSound(except, entity, sound, source, volume, pitch, 0);
    }

    /**
     * No servidor todos por perto ouvem, menos {@code except}. No cliente só soa se {@code except} é quem está jogando.
     *
     * @param seed no jogo moderno faz todos ouvirem a mesma variação do som; no 1.7.10 cada cliente sorteia a sua
     */
    default void playSeededSound(EntityPlayer except, double x, double y, double z, Holder<SoundEvent> sound,
        SoundSource source, float volume, float pitch, long seed) {
        World world = self();
        if (!world.isRemote) SoundPacket.send(world, except, x, y, z, sound.value(), source, volume, pitch);
        else if (SoundPlayer.get()
            .isLocalPlayer(except))
            SoundPlayer.get()
                .play(world, x, y, z, sound.value(), source, volume, pitch, false);
    }

    default void playSeededSound(EntityPlayer except, Entity entity, Holder<SoundEvent> sound, SoundSource source,
        float volume, float pitch, long seed) {
        if (!self().isRemote) SoundPacket.send(except, entity, sound.value(), source, volume, pitch);
        else if (SoundPlayer.get()
            .isLocalPlayer(except))
            SoundPlayer.get()
                .play(entity, sound.value(), source, volume, pitch);
    }

    /** Só soa no cliente. */
    default void playLocalSound(double x, double y, double z, SoundEvent sound, SoundSource source, float volume,
        float pitch, boolean distanceDelay) {
        SoundPlayer.get()
            .play(self(), x, y, z, sound, source, volume, pitch, distanceDelay);
    }

    default void playLocalSound(BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch,
        boolean distanceDelay) {
        playLocalSound(
            pos.getX() + 0.5,
            pos.getY() + 0.5,
            pos.getZ() + 0.5,
            sound,
            source,
            volume,
            pitch,
            distanceDelay);
    }

    default void levelEvent(int event, BlockPos pos, int data) {
        levelEvent(null, event, pos, data);
    }

    default boolean noCollision(Entity entity) {
        return noCollision(entity, AABB.of(entity.boundingBox));
    }

    default boolean isStateAtPosition(BlockPos pos, Predicate<BlockState> test) {
        return test.test(self().getBlockState(pos));
    }

    default BlockPos getSharedSpawnPos() {
        return new BlockPos(
            self().getWorldInfo()
                .getSpawnX(),
            self().getWorldInfo()
                .getSpawnY(),
            self().getWorldInfo()
                .getSpawnZ());
    }

    default Vec3 getBlockCenter(BlockPos pos) {
        return Vec3.atCenterOf(pos);
    }

    default void neighborChanged(BlockState state, BlockPos pos, Block block, BlockPos from, boolean isMoving) {
        if (state.getBlock() instanceof ModernBlock modern)
            modern.neighborChanged(state, (World) this, pos, block, from, isMoving);
        else state.getBlock()
            .onNeighborBlockChange((World) this, pos.getX(), pos.getY(), pos.getZ(), block);
    }

    /** Como no original, os cantos têm de vir em ordem: com eles trocados nenhum chunk é conferido. */
    default boolean hasChunksAt(BlockPos from, BlockPos to) {
        if (to.getY() < 0 || from.getY() >= 256) return false;
        for (int x = from.getX() >> 4; x <= to.getX() >> 4; x++)
            for (int z = from.getZ() >> 4; z <= to.getZ() >> 4; z++) if (!hasChunk(x, z)) return false;
        return true;
    }

    /** Avisa os vizinhos de um bloco. Só o servidor faz isso. */
    default void blockUpdated(BlockPos pos, Block block) {
        if (!self().isRemote) updateNeighborsAt(pos, block);
    }

    /** @return {@code null} se o bloco não oferece a capacidade */
    default <T, C> T getCapability(BlockCapability<T, C> capability, BlockPos pos, C context) {
        return capability.getCapability(self(), pos, null, null, context);
    }

    /** O mesmo, para quem já tem o estado e a entidade do bloco. Os dois podem ser {@code null}. */
    default <T, C> T getCapability(BlockCapability<T, C> capability, BlockPos pos, BlockState state, TileEntity be,
        C context) {
        return capability.getCapability(self(), pos, state, be, context);
    }

    default <T> T getCapability(BlockCapability<T, Void> capability, BlockPos pos) {
        return getCapability(capability, pos, null);
    }

    /** Avisa quem guardou uma capacidade deste bloco de que ela mudou. */
    default void invalidateCapabilities(BlockPos pos) {
        CapabilityListeners.invalidate(self(), pos);
    }

    /** O ouvinte tem de ficar guardado por quem o criou, senão some. */
    default void registerCapabilityListener(BlockPos pos, ICapabilityInvalidationListener listener) {
        CapabilityListeners.of(self())
            .add(pos, listener);
    }

    default RecipeManager getRecipeManager() {
        return RecipeManager.get();
    }

    default PotionBrewing potionBrewing() {
        return PotionBrewing.get();
    }

    /** Recalcula a luz do bloco e do céu em volta de {@code pos}. */
    default void checkLight(BlockPos pos) {
        self().func_147451_t(pos.getX(), pos.getY(), pos.getZ());
    }

    /** Diz se todos os chunks até {@code range} blocos de {@code pos} estão carregados. */
    default boolean isAreaLoaded(BlockPos pos, int range) {
        return self().doChunksNearChunkExist(pos.getX(), pos.getY(), pos.getZ(), range);
    }

    /** Diz se as entidades em {@code pos} estão rodando: no 1.7.10, as de todo chunk carregado. */
    default boolean isPositionEntityTicking(BlockPos pos) {
        return isLoaded(pos);
    }

    /** O jogador mais próximo que passa no teste, até {@code distance} blocos; negativa não limita. */
    default EntityPlayer getNearestPlayer(double x, double y, double z, double distance, Predicate<Entity> test) {
        EntityPlayer nearest = null;
        double best = -1;
        for (Object o : self().playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            if (test != null && !test.test(player)) continue;
            double d = player.getDistanceSq(x, y, z);
            if ((distance < 0 || d < distance * distance) && (best < 0 || d < best)) {
                best = d;
                nearest = player;
            }
        }
        return nearest;
    }

    default EntityPlayer getNearestPlayer(Entity entity, double distance) {
        return self().getClosestPlayerToEntity(entity, distance);
    }

    default boolean hasNearbyAlivePlayer(double x, double y, double z, double distance) {
        return getNearestPlayer(x, y, z, distance, e -> !e.isSpectator() && e.isEntityAlive()) != null;
    }

    default WorldBorder getWorldBorder() {
        return WorldBorder.INSTANCE;
    }

    default EnumDifficulty getDifficulty() {
        return self().difficultySetting;
    }

    default DamageSources damageSources() {
        return DamageSources.INSTANCE;
    }

    default DimensionDataStorage getDataStorage() {
        return DimensionDataStorage.of((WorldServer) self());
    }

    default <T> Holder<T> holderOrThrow(ResourceKey<T> key) {
        return RegistryAccess.GLOBAL.holderOrThrow(key);
    }

    default int getHeight(Heightmap.Types type, int x, int z) {
        return Heightmap.height(self(), type, x, z);
    }

    /** Pede o redesenho de um bloco que mudou de aparência sem mudar no mundo. */
    default void setBlocksDirty(BlockPos pos, BlockState before, BlockState after) {
        if (before != after) self().markBlockRangeForRenderUpdate(
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            pos.getX(),
            pos.getY(),
            pos.getZ());
    }

    /** Avisa de uma troca de bloco que já foi feita. */
    default void markAndNotifyBlock(BlockPos pos, Chunk chunk, BlockState before, BlockState after, int flags,
        int limit) {
        self().markAndNotifyBlock(
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            chunk,
            before.getBlock(),
            after.getBlock(),
            flags);
    }

    /** Diz se nenhuma entidade ocupa o lugar que o bloco teria. */
    default boolean isUnobstructed(BlockState state, BlockPos pos, CollisionContext context) {
        for (AABB box : state.getCollisionShape(self(), pos, context)
            .toAabbs()) if (!self().checkNoEntityCollision(
                box.move(pos)
                    .toLegacy()))
                return false;
        return true;
    }

    /** Caixas dos blocos que encostam em {@code box}. */
    @SuppressWarnings("unchecked")
    default Iterable<VoxelShape> getBlockCollisions(Entity entity, AABB box) {
        List<AxisAlignedBB> found = new ArrayList<>();
        AxisAlignedBB mask = box.toLegacy();
        for (int x = Mth.floor(box.minX); x < Mth.floor(box.maxX + 1); x++)
            for (int z = Mth.floor(box.minZ); z < Mth.floor(box.maxZ + 1); z++) {
                if (!hasChunk(x >> 4, z >> 4)) continue;
                for (int y = Mth.floor(box.minY) - 1; y < Mth.floor(box.maxY + 1); y++) self().getBlock(x, y, z)
                    .addCollisionBoxesToList(self(), x, y, z, mask, found, entity);
            }
        return found.stream()
            .map(b -> Shapes.create(AABB.of(b)))
            .toList();
    }

    /** Caixas das entidades em que {@code entity} esbarra dentro de {@code box}. */
    default List<VoxelShape> getEntityCollisions(Entity entity, AABB box) {
        List<VoxelShape> found = new ArrayList<>();
        for (Entity other : getEntities(entity, box.inflate(0.25))) {
            AxisAlignedBB own = other.getBoundingBox();
            if (own != null && own.intersectsWith(box.toLegacy())) found.add(Shapes.create(AABB.of(own)));
            AxisAlignedBB given = entity == null ? null : entity.getCollisionBox(other);
            if (given != null && given.intersectsWith(box.toLegacy())) found.add(Shapes.create(AABB.of(given)));
        }
        return found;
    }

    /** Coloca no mundo a entidade e tudo o que está montado nela. */
    default boolean tryAddFreshEntityWithPassengers(Entity entity) {
        boolean added = false;
        for (Entity e : entity.getSelfAndPassengers()) added |= addFreshEntity(e);
        return added;
    }

    default void addFreshEntityWithPassengers(Entity entity) {
        tryAddFreshEntityWithPassengers(entity);
    }

    default Explosion explode(Entity source, double x, double y, double z, float radius,
        ExplosionInteraction interaction) {
        return explode(source, null, null, x, y, z, radius, false, interaction);
    }

    default Explosion explode(Entity source, double x, double y, double z, float radius, boolean fire,
        ExplosionInteraction interaction) {
        return explode(source, null, null, x, y, z, radius, fire, interaction);
    }

    /** @param calculator sempre {@code null}: o Create não muda a resistência dos blocos */
    default Explosion explode(Entity source, DamageSource damage, Object calculator, double x, double y, double z,
        float radius, boolean fire, ExplosionInteraction interaction) {
        return ModernExplosion.explode(self(), source, damage, x, y, z, radius, fire, interaction);
    }

    /** Vibrações para sculk, que o 1.7.10 não tem. */
    default void gameEvent(Entity source, GameEvent event, BlockPos pos) {}

    default void gameEvent(Entity source, GameEvent event, Vec3 pos) {}

    default void gameEvent(GameEvent event, BlockPos pos, GameEvent.Context context) {}
}
