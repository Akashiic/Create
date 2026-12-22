package com.akashic.modern.world.level.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BooleanSupplier;
import java.util.function.ToIntFunction;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.DamageSource;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;

import com.akashic.modern.client.color.block.BlockColors;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.particle.BlockDestroyEffects;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.ItemInteractionResult;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.item.DyeColor;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.entity.projectile.Projectile;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.level.EmptyBlockGetter;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.StateDefinition;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.WaterBridge;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.material.PushReaction;
import com.akashic.modern.world.level.pathfinder.PathComputationType;
import com.akashic.modern.world.level.storage.loot.LootParams;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.BooleanOp;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.Explosion;
import net.minecraft.entity.EntityLiving;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.neoforge.common.ItemAbility;
import com.akashic.modern.world.level.pathfinder.PathType;
import java.util.function.Supplier;

/**
 * Bloco com a interface do jogo moderno sobre o {@link Block} do 1.7.10. As subclasses sobrescrevem os métodos que
 * recebem {@link BlockState}; os métodos do 1.7.10 estão aqui só para encaminhar as chamadas do jogo a eles.
 */
public class ModernBlock extends Block {

    /** Id do renderizador de modelos, definido pelo cliente. */
    public static int modelRenderId;

    private static final int NOT_PLACING = 1 << 31;
    private static final ThreadLocal<Integer> FLAGS = ThreadLocal.withInitial(() -> NOT_PLACING);
    private static final ThreadLocal<BlockState> REPLACED = new ThreadLocal<>();
    /** Entidade do bloco que um jogador acabou de quebrar, que já saiu do mundo quando os itens são pedidos. */
    private static final ThreadLocal<TileEntity> BROKEN = new ThreadLocal<>();
    /** Posição do bloco que um jogador está quebrando. */
    private static final ThreadLocal<BlockPos> HARVESTED = new ThreadLocal<>();

    // Ordem em que o jogo moderno avisa os vizinhos sobre mudança de forma.
    static final Direction[] SHAPE_ORDER = { Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH,
        Direction.DOWN, Direction.UP };
    private static final String[] TOOLS = { "pickaxe", "axe", "shovel", "hoe" };
    private static final int MAX_SHAPE_CHAIN = 512;
    private static final ThreadLocal<int[]> SHAPE_DEPTH = ThreadLocal.withInitial(() -> new int[1]);

    protected final Properties properties;
    protected final StateDefinition stateDefinition;
    private BlockState defaultState;
    private boolean solid;

    public ModernBlock(Properties properties) {
        super(properties.material());
        this.properties = properties;
        StateDefinition.Builder builder = StateDefinition.builder(this);
        createBlockStateDefinition(builder);
        stateDefinition = builder.create();
        defaultState = stateDefinition.any();

        setHardness(properties.destroyTime);
        // O 1.7.10 multiplica a resistência por 3 ao gravar e divide por 5 ao usar; aqui guarda-se o valor moderno.
        blockResistance = properties.explosionResistance * 5;
        slipperiness = properties.friction;
        if (properties.sound != null) stepSound = properties.sound.legacy();
        useNeighborBrightness = false;
    }

    /**
     * Calcula o que o 1.7.10 guarda por bloco e o jogo moderno por estado. As formas podem depender de outros blocos,
     * então isto roda depois que todos foram registrados.
     */
    public final void finishRegistration() {
        solid = properties.canOcclude && defaultState.isSolidRender()
            && stateDefinition.getPossibleStates()
                .stream()
                .allMatch(BlockState::isSolidRender);
        opaque = solid;
        // O jogo conta por bloco quantos sorteiam tique; os estados que não sorteiam são pulados em updateTick.
        updateRandomTicks();
        lightOpacity = defaultState.getLightBlock() >= 15 ? 255 : defaultState.getLightBlock();
        WaterBridge.get()
            .declare(this, stateDefinition.isWaterloggable());
    }

    /** Chave moderna do nome, sem o "tile." que o 1.7.10 poria na frente. */
    @Override
    public final String getUnlocalizedName() {
        return super.getUnlocalizedName().substring("tile.".length());
    }

    @Override
    public String getDescriptionId() {
        return getUnlocalizedName();
    }

    public final Properties getProperties() {
        return properties;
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

    /** Parte da forma que esconde as faces dos vizinhos. */
    public VoxelShape getOcclusionShape(BlockState state, IBlockAccess level, BlockPos pos) {
        return getShape(state, level, pos, CollisionContext.empty());
    }

    /** Forma em que outros blocos podem se apoiar. */
    public VoxelShape getBlockSupportShape(BlockState state, IBlockAccess level, BlockPos pos) {
        return getCollisionShape(state, level, pos, CollisionContext.empty());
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

    public FluidState getFluidState(BlockState state) {
        return state.isWaterlogged() ? Fluids.WATER.getSource(false) : FluidState.EMPTY;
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

    public void tick(BlockState state, WorldServer level, BlockPos pos, Random random) {}

    public void randomTick(BlockState state, WorldServer level, BlockPos pos, Random random) {
        tick(state, level, pos, random);
    }

    /** O 1.7.10 pergunta uma vez por bloco, e não por estado, se ele recebe tiques aleatórios. */
    public final void updateRandomTicks() {
        setTickRandomly(
            stateDefinition.getPossibleStates()
                .stream()
                .anyMatch(this::isRandomlyTicking));
    }

    public boolean isRandomlyTicking(BlockState state) {
        return properties.randomTicks;
    }

    /** Este bloco com as propriedades que os dois têm em comum. */
    public final BlockState withPropertiesOf(BlockState state) {
        BlockState own = defaultBlockState();
        for (Property<?> property : state.getProperties()) if (own.hasProperty(property)) own = own.copyFrom(state, property);
        return own;
    }

    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {}

    public void setPlacedBy(World level, BlockPos pos, BlockState state, EntityLivingBase placer, ItemStack stack) {}

    public BlockState playerWillDestroy(World level, BlockPos pos, BlockState state, EntityPlayer player) {
        return state;
    }

    /** Remove o bloco que um jogador quebrou. {@code false} cancela a quebra. */
    public boolean onDestroyedByPlayer(BlockState state, World level, BlockPos pos, EntityPlayer player,
        boolean willHarvest, FluidState fluid) {
        return level.setBlock(pos, fluid.createLegacyBlock(), LevelExt.UPDATE_ALL);
    }

    /** Dá ao mundo o que um jogador colheu. O bloco já saiu; {@code be} é a entidade que ele tinha. */
    public void playerDestroy(World level, EntityPlayer player, BlockPos pos, BlockState state, TileEntity be,
        ItemStack tool) {
        player.addStat(StatList.mineBlockStatArray[getIdFromBlock(this)], 1);
        player.addExhaustion(0.005F);
        dropResources(state, level, pos, be, player, tool);
    }

    public static void dropResources(BlockState state, World level, BlockPos pos, TileEntity be, Entity entity,
        ItemStack tool) {
        if (!(level instanceof WorldServer server) || !(state.getBlock() instanceof ModernBlock block)) return;
        LootParams.Builder params = BlockLoot.params(server, pos, state)
            .withParameter(LootContextParams.TOOL, tool)
            .withOptionalParameter(LootContextParams.THIS_ENTITY, entity)
            .withOptionalParameter(LootContextParams.BLOCK_ENTITY, be);
        ArrayList<ItemStack> drops = new ArrayList<>(block.getDrops(state, params));
        drops.removeIf(ItemStack::isEmpty);
        EntityPlayer player = entity instanceof EntityPlayer p ? p : null;
        ItemStack held = ItemStacks.unwrap(tool);
        boolean silk = EnchantmentHelper.getEnchantmentLevel(Enchantment.silkTouch.effectId, held) > 0;
        int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantment.fortune.effectId, held);
        float chance = ForgeEventFactory.fireBlockHarvesting(
            drops,
            level,
            block,
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            state.getMeta(),
            silk ? 0 : fortune,
            1,
            silk,
            player);
        for (ItemStack stack : drops) if (level.rand.nextFloat() <= chance) level.popResource(pos, stack);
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

    /** Um projétil acertou o bloco. O que ele faz ao acertar acontece depois. */
    public void onProjectileHit(World level, BlockState state, BlockHitResult hit, Projectile projectile) {}

    public void entityInside(BlockState state, World level, BlockPos pos, Entity entity) {}

    public void stepOn(World level, BlockPos pos, BlockState state, Entity entity) {}

    /** Alguém caiu aqui. Só quem chama {@code causeFallDamage} machuca. */
    public void fallOn(World level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, 1, DamageSource.fall);
    }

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

    /** Diz se quem lê sinal através deste bloco também vê o que o alimenta. */
    public boolean shouldCheckWeakPower(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return state.isRedstoneConductor(level, pos);
    }

    /** A entidade de bloco em {@code neighbor} mudou. */
    public void onNeighborChange(BlockState state, World level, BlockPos pos, BlockPos neighbor) {}

    /** O que aparece além dos itens quando o bloco é quebrado, como experiência. */
    public void spawnAfterBreak(BlockState state, WorldServer level, BlockPos pos, ItemStack tool,
        boolean experience) {}

    // Aparência e propriedades por estado

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    public com.akashic.modern.world.level.block.SoundType getSoundType(BlockState state, World level, BlockPos pos, Entity entity) {
        return properties.sound;
    }

    public float getFriction(BlockState state, World level, BlockPos pos, Entity entity) {
        return slipperiness;
    }

    /** Luz que o bloco deixa passar para o sombreado suave dos vizinhos. */
    public float getShadeBrightness(BlockState state, IBlockAccess level, BlockPos pos) {
        return state.isCollisionShapeFullBlock(level, pos) ? 0.2F : 1;
    }

    public boolean propagatesSkylightDown(BlockState state, IBlockAccess level, BlockPos pos) {
        return !Shapes.isBlock(getShape(state, level, pos, CollisionContext.empty())) && getFluidState(state).isEmpty();
    }

    public int getLightBlock(BlockState state, IBlockAccess level, BlockPos pos) {
        if (state.isSolidRender()) return 15;
        return propagatesSkylightDown(state, level, pos) ? 0 : 1;
    }

    public boolean isPathfindable(BlockState state, PathComputationType type) {
        return switch (type) {
            case LAND, AIR -> !state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            case WATER -> getFluidState(state).is(Fluids.WATER);
        };
    }

    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        ItemStack stack = context.getItemInHand();
        return state.canBeReplaced() && (stack.isEmpty() || stack.getItem() != asItem());
    }

    public boolean isFlammable(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return getFlammability(state, level, pos, side) > 0;
    }

    public int getFlammability(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return Blocks.fire.getFlammability(this);
    }

    public int getFireSpreadSpeed(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return Blocks.fire.getEncouragement(this);
    }

    /** Aceita que o vizinho decida esconder faces deste bloco. */
    public boolean supportsExternalFaceHiding(BlockState state) {
        return false;
    }

    public boolean hidesNeighborFace(IBlockAccess level, BlockPos pos, BlockState state, BlockState neighborState,
        Direction side) {
        return false;
    }

    public int getLightEmission(BlockState state, IBlockAccess level, BlockPos pos) {
        return properties.lightEmission.applyAsInt(state);
    }

    public boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return false;
    }

    public ItemStack getCloneItemStack(BlockState state, HitResult target, World level, BlockPos pos,
        EntityPlayer player) {
        return getCloneItemStack(level, pos, state);
    }

    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        if (properties.noDrops) return new ArrayList<>();
        return BlockLoot.get()
            .roll(this, state, params);
    }

    public PushReaction getPistonPushReaction(BlockState state) {
        return properties.pushReaction;
    }

    /** O que acontece com a velocidade de quem acabou de cair neste bloco. */
    public void updateEntityAfterFallOn(IBlockAccess level, Entity entity) {
        entity.motionY = 0;
    }

    public ItemStack getCloneItemStack(World level, BlockPos pos, BlockState state) {
        return new ItemStack(this);
    }

    /** Depois que o bloco saiu do mundo pelas mãos de um jogador. */
    public void destroy(World level, BlockPos pos, BlockState state) {}

    public boolean canStickTo(BlockState state, BlockState other) {
        return isStickyBlock(state) || other.isStickyBlock();
    }

    public boolean isStickyBlock(BlockState state) {
        return false;
    }

    /** O que este bloco aparenta ser para as texturas conectadas dos vizinhos. */
    public BlockState getAppearance(BlockState state, IBlockAccess level, BlockPos pos, Direction side,
        BlockState queryState, BlockPos queryPos) {
        return state;
    }

    public boolean canHarvestBlock(BlockState state, IBlockAccess level, BlockPos pos, EntityPlayer player) {
        return isHarvestTool(player, state.getMeta());
    }

    public float getExplosionResistance(BlockState state, IBlockAccess level, BlockPos pos, Explosion explosion) {
        return getExplosionResistance();
    }

    /** @return verdadeiro se o bloco fez as próprias partículas de queda */
    public boolean addLandingEffects(BlockState state, WorldServer level, BlockPos pos, BlockState state2,
        EntityLivingBase entity, int particles) {
        return false;
    }

    /** @return verdadeiro se o bloco fez as próprias partículas de corrida */
    public boolean addRunningEffects(BlockState state, World level, BlockPos pos, Entity entity) {
        return false;
    }

    public float getEnchantPowerBonus(BlockState state, World level, BlockPos pos) {
        return state.is(BlockTags.ENCHANTMENT_POWER_PROVIDER) ? 1 : 0;
    }

    public boolean canEntityDestroy(BlockState state, IBlockAccess level, BlockPos pos, Entity entity) {
        return super.canEntityDestroy(level, pos.getX(), pos.getY(), pos.getZ(), entity);
    }

    public float getDestroyProgress(BlockState state, EntityPlayer player, IBlockAccess level, BlockPos pos) {
        return super.getPlayerRelativeBlockHardness(player, (World) level, pos.getX(), pos.getY(), pos.getZ());
    }

    /** O que uma ferramenta faz deste bloco, ou {@code null} para o comportamento comum. */
    public BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility ability,
        boolean simulate) {
        return null;
    }

    /** Verdadeiro se a luz do bloco depende da entidade dele, e não só do estado. */
    public boolean hasDynamicLightEmission(BlockState state) {
        return false;
    }

    /** Verdadeiro para desenhar o fluido encostado neste bloco como visto através de vidro. */
    public boolean shouldDisplayFluidOverlay(BlockState state, IBlockAccess level, BlockPos pos, FluidState fluid) {
        return this instanceof TransparentBlock;
    }

    /** Como as criaturas tratam este bloco ao procurar caminho, ou {@code null} para o que a forma dele disser. */
    public PathType getBlockPathType(BlockState state, IBlockAccess level, BlockPos pos, EntityLiving mob) {
        return null;
    }

    /** Falso para blocos desenhados só pelo renderizador da entidade de bloco. */
    public final boolean hasModel(BlockState state) {
        return getRenderShape(state) == RenderShape.MODEL;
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

    /** Verdadeiro enquanto o setBlock moderno põe um estado que já diz tudo sobre o bloco. */
    public static boolean isPlacingState() {
        return FLAGS.get() != NOT_PLACING;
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
        BlockPos source = NeighborUpdates.source();
        neighborChanged(level.getBlockState(pos), level, pos, neighbor, source != null ? source : pos, isMoving());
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
        if (!(level instanceof WorldServer server)) return;
        if (RandomTicks.active()) {
            if (isRandomlyTicking(state)) randomTick(state, server, pos, random);
        } else tick(state, server, pos, random);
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
    public final boolean removedByPlayer(World level, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        BROKEN.set(willHarvest ? level.getBlockEntity(pos) : null);
        return onDestroyedByPlayer(state, level, pos, player, willHarvest, state.getFluidState());
    }

    @Override
    public final void harvestBlock(World level, EntityPlayer player, int x, int y, int z, int meta) {
        TileEntity be = BROKEN.get();
        BROKEN.remove();
        ItemStack tool = ItemStacks.wrap(player.getCurrentEquippedItem());
        playerDestroy(level, player, new BlockPos(x, y, z), stateOf(meta), be, tool);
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

    /** O 1.7.10 avisa o bloco e machuca à parte; aqui os dois são {@link #fallOn}, chamado na hora do dano. */
    @Override
    public final void onFallenUpon(World level, int x, int y, int z, Entity entity, float distance) {}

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
        return !state.is(this) || shouldRenderFace(state, level, pos, direction, neighborPos);
    }

    /** Diz se a face {@code face} de {@code state} aparece, dado o que está encostado nela. */
    public static boolean shouldRenderFace(BlockState state, IBlockAccess level, BlockPos pos, Direction face,
        BlockPos neighborPos) {
        BlockState neighbor = level.getBlockState(neighborPos);
        if (state.getBlock() instanceof ModernBlock m) {
            if (m.skipRendering(state, neighbor, face)) return false;
            if (m.supportsExternalFaceHiding(state) && neighbor.getBlock() instanceof ModernBlock n
                && n.hidesNeighborFace(level, neighborPos, neighbor, state, face.getOpposite())) return false;
        }
        if (!neighbor.canOcclude()) return true;
        VoxelShape own = state.getFaceOcclusionShape(level, pos, face);
        if (own.isEmpty()) return true;
        VoxelShape other = neighbor.getFaceOcclusionShape(level, neighborPos, face.getOpposite());
        return Shapes.joinIsNotEmpty(own, other, BooleanOp.ONLY_FIRST);
    }

    @Override
    public final boolean isSideSolid(IBlockAccess level, int x, int y, int z, ForgeDirection side) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        Direction direction = Direction.of(side);
        return direction != null && isFaceSturdy(state, level, pos, direction);
    }

    /** Tocha, lanterna e afins só pedem apoio no meio do topo, como a viga de metal tem. */
    @Override
    public final boolean canPlaceTorchOnTop(World level, int x, int y, int z) {
        return BlockLogic.canSupportCenter(level, new BlockPos(x, y, z), Direction.UP);
    }

    public boolean isFaceSturdy(BlockState state, IBlockAccess level, BlockPos pos, Direction side) {
        return getBlockSupportShape(state, level, pos).isFaceFull(side);
    }

    @Override
    public final boolean canCreatureSpawn(EnumCreatureType category, IBlockAccess level, int x, int y, int z) {
        // O 1.7.10 pergunta só pela categoria da criatura.
        BlockPos pos = new BlockPos(x, y, z);
        return isValidSpawn(level.getBlockState(pos), level, pos, null);
    }

    /** @param type nulo quando a pergunta vem do jogo, que não diz qual criatura quer nascer */
    public boolean isValidSpawn(BlockState state, IBlockAccess level, BlockPos pos, EntityType<?> type) {
        return properties.validSpawn.test(state, level, pos, type);
    }

    @Override
    public boolean isNormalCube(IBlockAccess level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        return properties.redstoneConductor.test(level.getBlockState(pos), level, pos);
    }

    public boolean isSuffocating(BlockState state, IBlockAccess level, BlockPos pos) {
        return properties.suffocating.test(state, level, pos);
    }

    @Override
    public final boolean isAir(IBlockAccess level, int x, int y, int z) {
        return properties.air;
    }

    /** O jogo só faz esta pergunta para sufocar quem está dentro do bloco e para cobrir a tela dele. */
    @Override
    public boolean isNormalCube() {
        return solid;
    }

    @Override
    public boolean isOpaqueCube() {
        return solid;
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
    @SideOnly(Side.CLIENT)
    public final int getRenderBlockPass() {
        // Sem isto o jogo pula a passada translúcida de um pedaço do mundo em que só os blocos do port têm o que desenhar nela.
        return opaque ? 0 : 1;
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
    public final int getLightOpacity(IBlockAccess level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        int light = state.is(this) ? getLightBlock(state, level, pos) : defaultState.getLightBlock();
        return light >= 15 ? 255 : light;
    }

    @Override
    public final float getAmbientOcclusionLightValue() {
        return getShadeBrightness(defaultState, EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    @Override
    public final boolean getBlocksMovement(IBlockAccess level, int x, int y, int z) {
        return isPathfindable(level.getBlockState(new BlockPos(x, y, z)), PathComputationType.LAND);
    }

    @Override
    public final boolean isReplaceable(IBlockAccess level, int x, int y, int z) {
        return properties.replaceable;
    }

    @Override
    public final boolean shouldCheckWeakPower(IBlockAccess level, int x, int y, int z, int side) {
        BlockPos pos = new BlockPos(x, y, z);
        return shouldCheckWeakPower(level.getBlockState(pos), level, pos, Direction.from3DDataValue(side));
    }

    @Override
    public final void onNeighborChange(IBlockAccess level, int x, int y, int z, int nx, int ny, int nz) {
        if (!(level instanceof World world)) return;
        BlockPos pos = new BlockPos(x, y, z);
        onNeighborChange(world.getBlockState(pos), world, pos, new BlockPos(nx, ny, nz));
    }

    @Override
    public final boolean isFlammable(IBlockAccess level, int x, int y, int z, ForgeDirection side) {
        BlockPos pos = new BlockPos(x, y, z);
        return isFlammable(level.getBlockState(pos), level, pos, Direction.of(side));
    }

    @Override
    public final int getFlammability(IBlockAccess level, int x, int y, int z, ForgeDirection side) {
        BlockPos pos = new BlockPos(x, y, z);
        return getFlammability(level.getBlockState(pos), level, pos, Direction.of(side));
    }

    @Override
    public final int getFireSpreadSpeed(IBlockAccess level, int x, int y, int z, ForgeDirection side) {
        BlockPos pos = new BlockPos(x, y, z);
        return getFireSpreadSpeed(level.getBlockState(pos), level, pos, Direction.of(side));
    }

    // Desenho

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return ModelManager.INSTANCE.getModel(BlockState.of(this, meta))
            .getParticleIcon();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final void registerBlockIcons(IIconRegister register) {}

    @Override
    @SideOnly(Side.CLIENT)
    public final int getRenderColor(int meta) {
        return BlockColors.INSTANCE.getColor(BlockState.of(this, meta), null, null, 0) & 0xFFFFFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final int colorMultiplier(IBlockAccess level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        return BlockColors.INSTANCE.getColor(level.getBlockState(pos), level, pos, 0) & 0xFFFFFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final boolean addHitEffects(World level, MovingObjectPosition target, EffectRenderer manager) {
        return BlockDestroyEffects.hit(level.getBlockState(BlockPos.of(target)), level, target, manager);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final boolean addDestroyEffects(World level, int x, int y, int z, int meta, EffectRenderer manager) {
        BlockDestroyEffects.destroy(BlockState.of(this, meta), level, new BlockPos(x, y, z), manager);
        return true;
    }

    // Ferramentas. No jogo moderno são tags, e um bloco pode aceitar mais de uma.

    private static TagKey<Block> toolTag(String tool) {
        return switch (tool) {
            case "pickaxe" -> BlockTags.MINEABLE_WITH_PICKAXE;
            case "axe" -> BlockTags.MINEABLE_WITH_AXE;
            case "shovel" -> BlockTags.MINEABLE_WITH_SHOVEL;
            case "hoe" -> BlockTags.MINEABLE_WITH_HOE;
            default -> null;
        };
    }

    @Override
    public final boolean isToolEffective(String tool, int meta) {
        TagKey<Block> tag = toolTag(tool);
        return tag != null && TagManager.contains(tag, this, meta);
    }

    @Override
    public final String getHarvestTool(int meta) {
        for (String tool : TOOLS) if (isToolEffective(tool, meta)) return tool;
        return null;
    }

    @Override
    public final int getHarvestLevel(int meta) {
        if (TagManager.contains(BlockTags.NEEDS_DIAMOND_TOOL, this, meta)) return 3;
        if (TagManager.contains(BlockTags.NEEDS_IRON_TOOL, this, meta)) return 2;
        return TagManager.contains(BlockTags.NEEDS_STONE_TOOL, this, meta) ? 1 : 0;
    }

    @Override
    public final boolean canHarvestBlock(EntityPlayer player, int meta) {
        BlockPos pos = HARVESTED.get();
        if (pos == null) return isHarvestTool(player, meta);
        BlockState state = player.worldObj.getBlockState(pos);
        return canHarvestBlock(state.is(this) ? state : stateOf(meta), player.worldObj, pos, player);
    }

    /** Roda {@code action} sabendo em que posição está o bloco, que o 1.7.10 não informa ao perguntar da ferramenta. */
    public static <T> T harvesting(BlockPos pos, Supplier<T> action) {
        BlockPos before = HARVESTED.get();
        HARVESTED.set(pos);
        try {
            return action.get();
        } finally {
            HARVESTED.set(before);
        }
    }

    private boolean isHarvestTool(EntityPlayer player, int meta) {
        if (!properties.requiresCorrectTool) return true;
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null) return false;
        for (Object tool : held.getItem().getToolClasses(held)) {
            if (isToolEffective((String) tool, meta)
                && held.getItem().getHarvestLevel(held, (String) tool) >= getHarvestLevel(meta)) return true;
        }
        return false;
    }

    @Override
    public final float getPlayerRelativeBlockHardness(EntityPlayer player, World level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        return harvesting(pos, () -> getDestroyProgress(level.getBlockState(pos), player, level, pos));
    }

    @Override
    public final float getExplosionResistance(Entity entity, World level, int x, int y, int z, double ex, double ey,
        double ez) {
        BlockPos pos = new BlockPos(x, y, z);
        return getExplosionResistance(level.getBlockState(pos), level, pos, new Explosion(level, entity, ex, ey, ez, 0));
    }

    @Override
    public final float getEnchantPowerBonus(World level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        return getEnchantPowerBonus(level.getBlockState(pos), level, pos);
    }

    @Override
    public final boolean canEntityDestroy(IBlockAccess level, int x, int y, int z, Entity entity) {
        BlockPos pos = new BlockPos(x, y, z);
        return canEntityDestroy(level.getBlockState(pos), level, pos, entity);
    }

    @Override
    public final void onBlockDestroyedByPlayer(World level, int x, int y, int z, int meta) {
        destroy(level, new BlockPos(x, y, z), stateOf(meta));
    }

    @Override
    public final ItemStack getPickBlock(MovingObjectPosition target, World level, int x, int y, int z,
        EntityPlayer player) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.getBlockState(pos);
        return ItemStacks.unwrap(getCloneItemStack(state, BlockHitResult.of(target), level, pos, player));
    }

    @Override
    public final ArrayList<ItemStack> getDrops(World level, int x, int y, int z, int meta, int fortune) {
        if (!(level instanceof WorldServer server)) return new ArrayList<>();
        BlockState state = stateOf(meta);
        return drops(state, legacyParams(server, new BlockPos(x, y, z), state, fortune));
    }

    private ArrayList<ItemStack> drops(BlockState state, LootParams.Builder params) {
        ArrayList<ItemStack> drops = new ArrayList<>(getDrops(state, params));
        drops.removeIf(ItemStack::isEmpty);
        return drops;
    }

    /** O 1.7.10 diz só o nível de fortuna; as tabelas querem uma ferramenta. */
    private static LootParams.Builder legacyParams(WorldServer level, BlockPos pos, BlockState state, int fortune) {
        LootParams.Builder params = BlockLoot.params(level, pos, state);
        if (fortune <= 0) return params;
        ItemStack tool = new ItemStack(Items.diamond_pickaxe);
        tool.addEnchantment(Enchantment.fortune, fortune);
        return params.withParameter(LootContextParams.TOOL, tool);
    }

    /** {@code chance} menor do que um vem das explosões. Quem sabe o que sobra de uma é a tabela do bloco. */
    @Override
    public final void dropBlockAsItemWithChance(World level, int x, int y, int z, int meta, float chance, int fortune) {
        if (!(level instanceof WorldServer server) || level.restoringBlockSnapshots || chance <= 0) return;
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = stateOf(meta);
        LootParams.Builder params = legacyParams(server, pos, state, fortune);
        if (chance < 1) params.withParameter(LootContextParams.EXPLOSION_RADIUS, 1 / chance);
        ArrayList<ItemStack> drops = drops(state, params);
        float kept = ForgeEventFactory
            .fireBlockHarvesting(drops, level, this, x, y, z, meta, fortune, 1, false, harvesters.get());
        for (ItemStack stack : drops) if (level.rand.nextFloat() <= kept) level.popResource(pos, stack);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public final boolean hasTileEntity(int meta) {
        return this instanceof EntityBlock;
    }

    @Override
    public final TileEntity createTileEntity(World level, int meta) {
        // A posição certa é dada quando a entidade entra no chunk.
        return this instanceof EntityBlock e ? e.newBlockEntity(BlockPos.ZERO, stateOf(meta)) : null;
    }

    /** Entidade de bloco que precisa do estado antigo quando o bloco dela já saiu do mundo. */
    public interface BlockChangeListener {

        void beforeBlockRemoved(BlockState oldState);
    }

    @FunctionalInterface
    public interface StateArgumentPredicate<A> {

        boolean test(BlockState state, IBlockAccess level, BlockPos pos, A argument);
    }

    @FunctionalInterface
    public interface StatePredicate {

        boolean test(BlockState state, IBlockAccess level, BlockPos pos);
    }

    /** Propriedades fixas do bloco, com os nomes do jogo moderno. */
    public static class Properties {

        Material material;
        MapColor mapColor;
        com.akashic.modern.world.level.block.SoundType sound = com.akashic.modern.world.level.block.SoundType.STONE;
        float destroyTime;
        float explosionResistance;
        float friction = 0.6F;
        boolean requiresCorrectTool;
        boolean hasCollision = true;
        boolean canOcclude = true;
        boolean replaceable;
        boolean forceSolidOff;
        boolean dynamicShape;
        boolean randomTicks;
        boolean noDrops;
        PushReaction pushReaction = PushReaction.NORMAL;
        ToIntFunction<BlockState> lightEmission = s -> 0;
        StatePredicate redstoneConductor = (s, l, p) -> s.isCollisionShapeFullBlock(l, p);
        StatePredicate suffocating = (s, l, p) -> s.blocksMotion() && s.isCollisionShapeFullBlock(l, p);
        StatePredicate viewBlocking;
        StatePredicate emissive = (s, l, p) -> false;
        StateArgumentPredicate<EntityType<?>> validSpawn = (s, l, p, type) -> s.isFaceSturdy(l, p, Direction.UP)
            && s.getLightEmission(l, p) < 14;
        boolean air;

        public static Properties of() {
            return new Properties();
        }

        /** Copia dureza, resistência, som, material e atrito de um bloco do jogo. */
        public static Properties ofFullCopy(Block block) {
            if (block instanceof ModernBlock modern) return modern.properties.copy();
            Properties p = new Properties();
            p.sound = com.akashic.modern.world.level.block.SoundType.of(block.stepSound);
            p.destroyTime = block.getBlockHardness(null, 0, 0, 0);
            p.explosionResistance = block.getExplosionResistance(null);
            p.friction = block.slipperiness;
            p.requiresCorrectTool = !block.getMaterial().isToolNotRequired();
            p.canOcclude = block.isOpaqueCube();
            return p;
        }

        private Properties copy() {
            Properties p = new Properties();
            p.material = material;
            p.mapColor = mapColor;
            p.sound = sound;
            p.destroyTime = destroyTime;
            p.explosionResistance = explosionResistance;
            p.friction = friction;
            p.requiresCorrectTool = requiresCorrectTool;
            p.hasCollision = hasCollision;
            p.canOcclude = canOcclude;
            p.replaceable = replaceable;
            p.forceSolidOff = forceSolidOff;
            p.dynamicShape = dynamicShape;
            p.randomTicks = randomTicks;
            p.noDrops = noDrops;
            p.pushReaction = pushReaction;
            p.lightEmission = lightEmission;
            p.redstoneConductor = redstoneConductor;
            p.suffocating = suffocating;
            p.viewBlocking = viewBlocking;
            p.validSpawn = validSpawn;
            p.air = air;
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

        public Properties mapColor(DyeColor v) {
            return mapColor(v.getMapColor());
        }

        public Properties sound(Block.SoundType v) {
            sound = com.akashic.modern.world.level.block.SoundType.of(v);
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

        public Properties forceSolidOff() {
            forceSolidOff = true;
            return this;
        }

        public Properties replaceable() {
            replaceable = true;
            return this;
        }

        /** A forma depende do mundo e não pode ser guardada por estado. */
        public Properties dynamicShape() {
            dynamicShape = true;
            return this;
        }

        public Properties ignitedByLava() {
            return this;
        }

        public boolean isAir() {
            return air;
        }

        public boolean isDynamicShape() {
            return dynamicShape;
        }

        public boolean canOcclude() {
            return canOcclude;
        }

        Material material() {
            if (material != null) return material;
            return hasCollision && !forceSolidOff ? ModernMaterial.SOLID : ModernMaterial.NON_SOLID;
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

        public Properties isSuffocating(StatePredicate v) {
            suffocating = v;
            return this;
        }

        /** Desenha o bloco com a luz no máximo. */
        public Properties emissiveRendering(StatePredicate v) {
            emissive = v;
            return this;
        }

        public boolean isEmissive(BlockState state, IBlockAccess level, BlockPos pos) {
            return emissive.test(state, level, pos);
        }

        public Properties isViewBlocking(StatePredicate v) {
            viewBlocking = v;
            return this;
        }

        public Properties isValidSpawn(StateArgumentPredicate<EntityType<?>> v) {
            validSpawn = v;
            return this;
        }

        /** Bloco que conta como ar para o jogo. */
        public Properties air() {
            air = true;
            return this;
        }
    }

    /** Semente do sorteio de variantes do modelo. */
    public long getSeed(BlockState state, BlockPos pos) {
        return Mth.getSeed(pos);
    }

    /** Blocos cheios em que cercas, muros e grades não se ligam. */
    public static boolean isExceptionForConnection(BlockState state) {
        Block block = state.getBlock();
        return block instanceof BlockLeavesBase || block == Blocks.pumpkin
            || block == Blocks.lit_pumpkin
            || block == Blocks.melon_block
            || state.is(com.akashic.modern.world.level.block.Blocks.BARRIER)
            || state.is(BlockTags.SHULKER_BOXES);
    }
}
