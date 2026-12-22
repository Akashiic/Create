package com.akashic.modern.world.level.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.ToIntFunction;

import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.ItemInteractionResult;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/**
 * Bloco com a interface do jogo moderno sobre o {@link Block} do 1.7.10. As subclasses sobrescrevem os métodos que
 * recebem {@link BlockState}; os métodos do 1.7.10 estão aqui só para encaminhar as chamadas do jogo a eles.
 */
public abstract class ModernBlock extends Block {

    /** Id do renderizador de modelos, definido pelo cliente. */
    public static int modelRenderId;

    private static final ThreadLocal<Integer> FLAGS = ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<BlockState> REPLACED = new ThreadLocal<>();

    // Ordem em que o jogo moderno avisa os vizinhos sobre mudança de forma.
    private static final Direction[] SHAPE_ORDER = { Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH,
        Direction.DOWN, Direction.UP };
    private static final int MAX_SHAPE_CHAIN = 512;
    private static final ThreadLocal<int[]> SHAPE_DEPTH = ThreadLocal.withInitial(() -> new int[1]);

    protected final Properties properties;
    private final StateDefinition stateDefinition;
    private BlockState defaultState;

    protected ModernBlock(Properties properties) {
        super(properties.material);
        this.properties = properties;
        StateDefinition.Builder builder = StateDefinition.builder(this);
        createBlockStateDefinition(builder);
        stateDefinition = builder.create();
        defaultState = stateDefinition.any();

        setHardness(properties.destroyTime);
        // O 1.7.10 multiplica a resistência por 3 ao gravar e divide por 5 ao usar; aqui guarda-se o valor moderno.
        blockResistance = properties.explosionResistance * 5;
        slipperiness = properties.friction;
        if (properties.sound != null) stepSound = properties.sound;
        if (properties.randomTicks) setTickRandomly(true);
        opaque = isOpaqueCube();
        lightOpacity = opaque ? 255 : 0;
        useNeighborBrightness = !opaque;
    }

    // Estado

    protected void createBlockStateDefinition(StateDefinition.Builder builder) {}

    public final StateDefinition getStateDefinition() {
        return stateDefinition;
    }

    protected final void registerDefaultState(BlockState state) {
        defaultState = stateDefinition.setDefault(state);
    }

    @Override
    public final BlockState defaultBlockState() {
        return defaultState;
    }

    public final BlockState stateOf(int meta) {
        return stateDefinition.get(meta, false);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return state;
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state;
    }

    // Forma

    public VoxelShape getShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    public VoxelShape getCollisionShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return properties.hasCollision ? getShape(state, level, pos, context) : Shapes.empty();
    }

    public VoxelShape getInteractionShape(BlockState state, IBlockAccess level, BlockPos pos) {
        return Shapes.empty();
    }

    public VoxelShape getVisualShape(BlockState state, IBlockAccess level, BlockPos pos, CollisionContext context) {
        return getCollisionShape(state, level, pos, context);
    }

    // Ciclo de vida

    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean isMoving) {}

    public void onRemove(BlockState state, World level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.hasBlockEntity() && !state.is(newState.getBlock())) level.removeBlockEntity(pos);
    }

    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, World level,
        BlockPos pos, BlockPos neighborPos) {
        return state;
    }

    public void updateIndirectNeighbourShapes(BlockState state, World level, BlockPos pos, int flags, int limit) {}

    public void neighborChanged(BlockState state, World level, BlockPos pos, Block block, BlockPos fromPos,
        boolean isMoving) {}

    public boolean canSurvive(BlockState state, World level, BlockPos pos) {
        return true;
    }

    public void tick(BlockState state, World level, BlockPos pos, Random random) {}

    public void randomTick(BlockState state, World level, BlockPos pos, Random random) {
        tick(state, level, pos, random);
    }

    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {}

    public void setPlacedBy(World level, BlockPos pos, BlockState state, EntityLivingBase placer, ItemStack stack) {}

    public BlockState playerWillDestroy(World level, BlockPos pos, BlockState state, EntityPlayer player) {
        return state;
    }

    public boolean triggerEvent(BlockState state, World level, BlockPos pos, int id, int param) {
        TileEntity be = level.getBlockEntity(pos);
        return be != null && be.receiveClientEvent(id, param);
    }

    // Interação

    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, World level, BlockPos pos,
        EntityPlayer player, InteractionHand hand, BlockHitResult hitResult) {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public InteractionResult useWithoutItem(BlockState state, World level, BlockPos pos, EntityPlayer player,
        BlockHitResult hitResult) {
        return InteractionResult.PASS;
    }

    public void attack(BlockState state, World level, BlockPos pos, EntityPlayer player) {}

    public void entityInside(BlockState state, World level, BlockPos pos, Entity entity) {}

    public void stepOn(World level, BlockPos pos, BlockState state, Entity entity) {}

    public void fallOn(World level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {}

    // Redstone. `side` segue o jogo moderno e o 1.7.10, que coincidem: aponta de quem lê para quem emite.

    public boolean isSignalSource(BlockState state) {
        return false;
    }

    public int getSignal(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return 0;
    }

    public int getDirectSignal(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return 0;
    }

    public boolean canConnectRedstone(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return isSignalSource(state) && side != null;
    }

    public boolean hasAnalogOutputSignal(BlockState state) {
        return false;
    }

    public int getAnalogOutputSignal(BlockState state, World level, BlockPos pos) {
        return 0;
    }

    // Aparência e propriedades por estado

    public int getLightEmission(BlockState state, IBlockAccess level, BlockPos pos) {
        return properties.lightEmission.applyAsInt(state);
    }

    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return false;
    }

    public ItemStack getCloneItemStack(BlockState state, MovingObjectPosition target, World level, BlockPos pos,
        EntityPlayer player) {
        return new ItemStack(this);
    }

    public List<ItemStack> getDrops(BlockState state, World level, BlockPos pos, TileEntity be, int fortune) {
        List<ItemStack> drops = new ArrayList<>();
        if (!properties.noDrops && Item.getItemFromBlock(this) != null) drops.add(new ItemStack(this));
        return drops;
    }

    public PushReaction getPistonPushReaction(BlockState state) {
        return properties.pushReaction;
    }

    public TileEntity newBlockEntity(BlockState state) {
        return null;
    }

    public boolean hasBlockEntity(BlockState state) {
        return false;
    }

    /** Falso para blocos desenhados só pelo renderizador da entidade de bloco. */
    public boolean hasModel(BlockState state) {
        return true;
    }

    // ---- Daqui para baixo, só encaminhamento do 1.7.10 ----

    /** Roda {@code action} guardando as flags do setBlock moderno, que os callbacks do 1.7.10 não recebem. */
    public static boolean withFlags(int flags, BooleanSupplier action) {
        int before = FLAGS.get();
        FLAGS.set(flags);
        try {
            return action.getAsBoolean();
        } finally {
            FLAGS.set(before);
        }
    }

    private static boolean isMoving() {
        return (FLAGS.get() & LevelExt.UPDATE_MOVE_BY_PISTON) != 0;
    }

    /** Chamado pelo mixin de World quando um bloco ou metadata mudou e os vizinhos já foram avisados. */
    public static void afterBlockChanged(World level, BlockPos pos, int flags) {
        if (level.isRemote || (flags & LevelExt.UPDATE_KNOWN_SHAPE) != 0) return;
        int[] depth = SHAPE_DEPTH.get();
        if (depth[0] >= MAX_SHAPE_CHAIN) return;
        depth[0]++;
        try {
            BlockState state = level.getBlockState(pos);
            for (Direction d : SHAPE_ORDER) {
                BlockPos at = pos.relative(d);
                if (level.isLoaded(at)) reshape(level, at, d.getOpposite(), state, pos, flags);
            }
            if (state.getBlock() instanceof ModernBlock m)
                m.updateIndirectNeighbourShapes(state, level, pos, flags, MAX_SHAPE_CHAIN - depth[0]);
        } finally {
            depth[0]--;
        }
    }

    private static void reshape(World level, BlockPos pos, Direction toNeighbor, BlockState neighbor,
        BlockPos neighborPos, int flags) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ModernBlock m)) return;
        BlockState updated = m.updateShape(state, toNeighbor, neighbor, level, pos, neighborPos);
        if (updated.equals(state)) return;
        if (updated.isAir()) level.destroyBlock(pos, (flags & LevelExt.UPDATE_SUPPRESS_DROPS) == 0);
        else level.setBlock(pos, updated, flags & ~(LevelExt.UPDATE_SUPPRESS_DROPS | LevelExt.UPDATE_NEIGHBORS)
            | LevelExt.UPDATE_CLIENTS);
    }

    public static void playSoundExcept(World level, EntityPlayer except, double x, double y, double z, String sound,
        float volume, float pitch) {
        double range = volume > 1 ? 16 * volume : 16;
        S29PacketSoundEffect packet = new S29PacketSoundEffect(sound, x, y, z, volume, pitch);
        for (Object o : level.playerEntities)
            if (o != except && o instanceof EntityPlayerMP p && p.getDistanceSq(x, y, z) < range * range)
                p.playerNetServerHandler.sendPacket(packet);
    }

    @Override
    public final void onBlockAdded(World level, int x, int y, int z) {
        BlockState old = REPLACED.get();
        REPLACED.remove();
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        onPlace(state, level, pos, old == null ? BlockState.of(Blocks.air) : old, isMoving());
    }

    @Override
    public final void breakBlock(World level, int x, int y, int z, Block block, int meta) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState old = stateOf(meta), now = level.getBlockState(pos);
        if (now.getBlock() != old.getBlock() && level.getBlockEntity(pos) instanceof BlockChangeListener be)
            be.beforeBlockRemoved(old);
        onRemove(old, level, pos, now, isMoving());
        // O onBlockAdded do novo bloco roda em seguida e não recebe o estado antigo.
        if (now.getBlock() instanceof ModernBlock) REPLACED.set(old);
    }

    @Override
    public final void onNeighborBlockChange(World level, int x, int y, int z, Block neighbor) {
        BlockPos pos = new BlockPos(x, y, z);
        neighborChanged(level.getBlockState(pos), level, pos, neighbor, pos, isMoving());
    }

    @Override
    public final boolean canBlockStay(World level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        return canSurvive(state.is(this) ? state : defaultBlockState(), level, pos);
    }

    @Override
    public final void updateTick(World level, int x, int y, int z, Random random) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        // O 1.7.10 usa o mesmo método para tique agendado e aleatório; quem distingue é o mixin de WorldServer.
        if (RandomTicks.active()) randomTick(state, level, pos, random);
        else tick(state, level, pos, random);
    }

    @Override
    public final void randomDisplayTick(World level, int x, int y, int z, Random random) {
        BlockPos pos = new BlockPos(x, y, z);
        animateTick(level.getBlockState(pos), level, pos, random);
    }

    @Override
    public final void onBlockHarvested(World level, int x, int y, int z, int meta, EntityPlayer player) {
        BlockPos pos = new BlockPos(x, y, z);
        playerWillDestroy(level, pos, level.getBlockState(pos), player);
    }

    @Override
    public final boolean onBlockEventReceived(World level, int x, int y, int z, int id, int param) {
        BlockPos pos = new BlockPos(x, y, z);
        return triggerEvent(level.getBlockState(pos), level, pos, id, param);
    }

    @Override
    public final boolean onBlockActivated(World level, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockHitResult hit = new BlockHitResult(
            new Vec3(x + hitX, y + hitY, z + hitZ),
            Direction.from3DDataValue(side),
            pos,
            false);
        for (InteractionHand hand : InteractionHand.values()) {
            BlockState state = level.getBlockState(pos);
            ItemInteractionResult result = useItemOn(
                player.getItemInHand(hand),
                state,
                level,
                pos,
                player,
                hand,
                hit);
            if (result.consumesAction()) return true;
            if (result == ItemInteractionResult.FAIL) return false;
            if (result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION && hand == InteractionHand.MAIN_HAND
                && useWithoutItem(state, level, pos, player, hit).consumesAction()) return true;
        }
        return false;
    }

    @Override
    public final void onBlockClicked(World level, int x, int y, int z, EntityPlayer player) {
        BlockPos pos = new BlockPos(x, y, z);
        attack(level.getBlockState(pos), level, pos, player);
    }

    @Override
    public final void onEntityCollidedWithBlock(World level, int x, int y, int z, Entity entity) {
        BlockPos pos = new BlockPos(x, y, z);
        entityInside(level.getBlockState(pos), level, pos, entity);
    }

    @Override
    public final void onEntityWalking(World level, int x, int y, int z, Entity entity) {
        BlockPos pos = new BlockPos(x, y, z);
        stepOn(level, pos, level.getBlockState(pos), entity);
    }

    @Override
    public final void onFallenUpon(World level, int x, int y, int z, Entity entity, float distance) {
        BlockPos pos = new BlockPos(x, y, z);
        fallOn(level, level.getBlockState(pos), pos, entity, distance);
    }

    @Override
    public final void addCollisionBoxesToList(World level, int x, int y, int z, AxisAlignedBB mask, List list,
        Entity collider) {
        BlockPos pos = new BlockPos(x, y, z);
        VoxelShape shape = getCollisionShape(
            level.getBlockState(pos),
            level,
            pos,
            CollisionContext.of(collider));
        for (AABB box : shape.toAabbs()) {
            AxisAlignedBB legacy = box.move(x, y, z).toLegacy();
            if (mask.intersectsWith(legacy)) list.add(legacy);
        }
    }

    @Override
    public final AxisAlignedBB getCollisionBoundingBoxFromPool(World level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        VoxelShape shape = getCollisionShape(level.getBlockState(pos), level, pos, CollisionContext.empty());
        return shape.isEmpty() ? null : shape.bounds().move(x, y, z).toLegacy();
    }

    @Override
    public AxisAlignedBB getSelectedBoundingBoxFromPool(World level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        VoxelShape shape = getShape(level.getBlockState(pos), level, pos, CollisionContext.empty());
        return (shape.isEmpty() ? new AABB(pos) : shape.bounds().move(x, y, z)).toLegacy();
    }

    @Override
    public final void setBlockBoundsBasedOnState(IBlockAccess level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        if (!state.is(this)) return;
        VoxelShape shape = getShape(state, level, pos, CollisionContext.empty());
        if (shape.isEmpty()) {
            setBlockBounds(0, 0, 0, 0, 0, 0);
            return;
        }
        AABB b = shape.bounds();
        setBlockBounds((float) b.minX, (float) b.minY, (float) b.minZ, (float) b.maxX, (float) b.maxY, (float) b.maxZ);
    }

    @Override
    public MovingObjectPosition collisionRayTrace(World level, int x, int y, int z, net.minecraft.util.Vec3 from,
        net.minecraft.util.Vec3 to) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        BlockHitResult hit = getShape(state, level, pos, CollisionContext.empty())
            .clip(Vec3.of(from), Vec3.of(to), pos);
        if (hit == null) return null;
        BlockHitResult inner = getInteractionShape(state, level, pos).clip(Vec3.of(from), Vec3.of(to), pos);
        if (inner != null && inner.getLocation().distanceToSqr(Vec3.of(from))
            < hit.getLocation().distanceToSqr(Vec3.of(from))) hit = hit.withDirection(inner.getDirection());
        return new MovingObjectPosition(x, y, z, hit.getDirection().get3DDataValue(), hit.getLocation().toLegacy());
    }

    @Override
    public final boolean canProvidePower() {
        return isSignalSource(defaultBlockState());
    }

    @Override
    public final int isProvidingWeakPower(IBlockAccess level, int x, int y, int z, int side) {
        BlockPos pos = new BlockPos(x, y, z);
        return getSignal(level.getBlockState(pos), level, pos, Direction.from3DDataValue(side));
    }

    @Override
    public final int isProvidingStrongPower(IBlockAccess level, int x, int y, int z, int side) {
        BlockPos pos = new BlockPos(x, y, z);
        return getDirectSignal(level.getBlockState(pos), level, pos, Direction.from3DDataValue(side));
    }

    @Override
    public final boolean canConnectRedstone(IBlockAccess level, int x, int y, int z, int side) {
        BlockPos pos = new BlockPos(x, y, z);
        // Aqui, e só aqui, o 1.7.10 numera os lados no sentido horário a partir do norte; -1 é "de cima ou de baixo".
        Direction direction = switch (side) {
            case 0 -> Direction.NORTH;
            case 1 -> Direction.EAST;
            case 2 -> Direction.SOUTH;
            case 3 -> Direction.WEST;
            default -> null;
        };
        return canConnectRedstone(level.getBlockState(pos), level, pos, direction);
    }

    @Override
    public final boolean hasComparatorInputOverride() {
        return hasAnalogOutputSignal(defaultBlockState());
    }

    @Override
    public final int getComparatorInputOverride(World level, int x, int y, int z, int side) {
        BlockPos pos = new BlockPos(x, y, z);
        return getAnalogOutputSignal(level.getBlockState(pos), level, pos);
    }

    @Override
    public final int getLightValue(IBlockAccess level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        return state.is(this) ? getLightEmission(state, level, pos) : state.getBlock().getLightValue(level, x, y, z);
    }

    @Override
    public final boolean shouldSideBeRendered(IBlockAccess level, int x, int y, int z, int side) {
        Direction direction = Direction.from3DDataValue(side);
        BlockPos neighborPos = new BlockPos(x, y, z);
        BlockPos pos = neighborPos.relative(direction.getOpposite());
        BlockState state = level.getBlockState(pos);
        BlockState neighbor = level.getBlockState(neighborPos);
        if (state.is(this) && skipRendering(state, neighbor, direction)) return false;
        return !neighbor.canOcclude();
    }

    @Override
    public final boolean isSideSolid(IBlockAccess level, int x, int y, int z, ForgeDirection side) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        Direction direction = Direction.of(side);
        return direction != null && isFaceSturdy(state, level, pos, direction);
    }

    public boolean isFaceSturdy(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return getCollisionShape(state, level, pos, CollisionContext.empty()).isFaceFull(side);
    }

    @Override
    public boolean isNormalCube(IBlockAccess level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        return properties.redstoneConductor.test(level.getBlockState(pos), level, pos);
    }

    // Chamados pelo construtor de Block, antes de `properties` existir.
    @Override
    public boolean isOpaqueCube() {
        return properties != null && properties.canOcclude && properties.fullCube;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return isOpaqueCube();
    }

    @Override
    public int getRenderType() {
        return modelRenderId;
    }

    @Override
    public final boolean canRenderInPass(int pass) {
        // Os modelos podem misturar camadas; o renderizador separa os quads de cada passada.
        return true;
    }

    @Override
    public MapColor getMapColor(int meta) {
        return properties.mapColor != null ? properties.mapColor : super.getMapColor(meta);
    }

    @Override
    public final int getMobilityFlag() {
        return switch (getPistonPushReaction(defaultBlockState())) {
            case DESTROY -> 1;
            case BLOCK -> 2;
            default -> 0;
        };
    }

    @Override
    public boolean canHarvestBlock(EntityPlayer player, int meta) {
        return !properties.requiresCorrectTool || super.canHarvestBlock(player, meta);
    }

    @Override
    public final ItemStack getPickBlock(MovingObjectPosition target, World level, int x, int y, int z,
        EntityPlayer player) {
        BlockPos pos = new BlockPos(x, y, z);
        return getCloneItemStack(level.getBlockState(pos), target, level, pos, player);
    }

    @Override
    public final ArrayList<ItemStack> getDrops(World level, int x, int y, int z, int meta, int fortune) {
        BlockPos pos = new BlockPos(x, y, z);
        return new ArrayList<>(getDrops(stateOf(meta), level, pos, level.getBlockEntity(pos), fortune));
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public final boolean hasTileEntity(int meta) {
        return stateDefinition != null && hasBlockEntity(stateOf(meta));
    }

    @Override
    public final TileEntity createTileEntity(World level, int meta) {
        return hasTileEntity(meta) ? newBlockEntity(stateOf(meta)) : null;
    }

    /** Entidade de bloco que precisa do estado antigo quando o bloco dela já saiu do mundo. */
    public interface BlockChangeListener {

        void beforeBlockRemoved(BlockState oldState);
    }

    public enum PushReaction {
        NORMAL,
        DESTROY,
        BLOCK,
        IGNORE,
        PUSH_ONLY
    }

    @FunctionalInterface
    public interface StatePredicate {

        boolean test(BlockState state, IBlockAccess level, BlockPos pos);
    }

    /** Propriedades fixas do bloco, com os nomes do jogo moderno. */
    public static class Properties {

        Material material = Material.rock;
        MapColor mapColor;
        Block.SoundType sound = Block.soundTypeStone;
        float destroyTime;
        float explosionResistance;
        float friction = 0.6F;
        boolean requiresCorrectTool;
        boolean hasCollision = true;
        boolean canOcclude = true;
        boolean fullCube = true;
        boolean randomTicks;
        boolean noDrops;
        PushReaction pushReaction = PushReaction.NORMAL;
        ToIntFunction<BlockState> lightEmission = s -> 0;
        StatePredicate redstoneConductor = (s, l, p) -> s.canOcclude();

        public static Properties of() {
            return new Properties();
        }

        /** Copia dureza, resistência, som, material e atrito de um bloco do jogo. */
        public static Properties ofFullCopy(Block block) {
            Properties p = new Properties();
            p.material = block.getMaterial();
            p.sound = block.stepSound;
            p.destroyTime = block.getBlockHardness(null, 0, 0, 0);
            p.explosionResistance = block.getExplosionResistance(null);
            p.friction = block.slipperiness;
            p.requiresCorrectTool = !block.getMaterial().isToolNotRequired();
            p.canOcclude = block.isOpaqueCube();
            return p;
        }

        public Properties material(Material v) {
            material = v;
            return this;
        }

        public Properties mapColor(MapColor v) {
            mapColor = v;
            return this;
        }

        public Properties sound(Block.SoundType v) {
            sound = v;
            return this;
        }

        public Properties strength(float hardness, float resistance) {
            destroyTime = hardness;
            explosionResistance = Math.max(0, resistance);
            return this;
        }

        public Properties strength(float value) {
            return strength(value, value);
        }

        public Properties instabreak() {
            return strength(0);
        }

        public Properties destroyTime(float v) {
            destroyTime = v;
            return this;
        }

        public Properties explosionResistance(float v) {
            explosionResistance = Math.max(0, v);
            return this;
        }

        public Properties friction(float v) {
            friction = v;
            return this;
        }

        public Properties requiresCorrectToolForDrops() {
            requiresCorrectTool = true;
            return this;
        }

        public Properties noCollission() {
            hasCollision = false;
            canOcclude = false;
            return this;
        }

        public Properties noOcclusion() {
            canOcclude = false;
            return this;
        }

        public Properties forceSolidOn() {
            return this;
        }

        /** Declara que a forma não é o cubo inteiro. No jogo moderno isso é deduzido; aqui precisa ser dito. */
        public Properties notFullCube() {
            fullCube = false;
            return this;
        }

        public Properties randomTicks() {
            randomTicks = true;
            return this;
        }

        public Properties noLootTable() {
            noDrops = true;
            return this;
        }

        public Properties lightLevel(ToIntFunction<BlockState> v) {
            lightEmission = v;
            return this;
        }

        public Properties pushReaction(PushReaction v) {
            pushReaction = v;
            return this;
        }

        public Properties isRedstoneConductor(StatePredicate v) {
            redstoneConductor = v;
            return this;
        }
    }
}
