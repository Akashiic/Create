package com.akashic.modern.world.level.block.state;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.block.BlockBreakable;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fluids.BlockFluidFinite;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.IFluidBlock;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Flattening.FlatBlock;
import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.nbt.NbtCodec;
import com.akashic.modern.neoforge.common.ItemAbility;
import com.akashic.modern.neoforge.common.ToolStates;
import com.akashic.modern.network.VarInt;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.InteractionHand;
import com.akashic.modern.world.InteractionResult;
import com.akashic.modern.world.ItemInteractionResult;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import com.akashic.modern.world.item.context.UseOnContext;
import com.akashic.modern.world.level.EmptyBlockGetter;
import com.akashic.modern.world.level.block.BlockLogic;
import com.akashic.modern.world.level.block.Mirror;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.RenderShape;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.PaletteFormat;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.material.PushReaction;
import com.akashic.modern.world.level.storage.loot.LootParams;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;

/**
 * Estado de bloco imutável: um bloco mais o metadata, visto pelas propriedades. Serve também para blocos que não são
 * do port, caso em que não há propriedades (a menos que {@link VanillaStates} conheça o bloco).
 */
public final class BlockState implements StateHolder<Block, BlockState> {

    /** No formato do jogo moderno, o mesmo dos arquivos de dados e das estruturas. */
    public static final Codec<BlockState> CODEC = NbtCodec
        .of(tag -> PaletteFormat.read((NBTTagCompound) tag), PaletteFormat::write);
    public static final StreamCodec<ByteBuf, BlockState> STREAM_CODEC = StreamCodec.of((buffer, state) -> {
        VarInt.write(buffer, Block.getIdFromBlock(state.block));
        VarInt.write(buffer, state.meta << 1 | (state.waterlogged ? 1 : 0));
    }, buffer -> {
        Block block = Block.getBlockById(VarInt.read(buffer));
        int data = VarInt.read(buffer);
        BlockState state = of(block, data >> 1);
        return (data & 1) == 0 ? state : state.trySetValue(BlockStateProperties.WATERLOGGED, true);
    });

    private static final Map<Block, BlockState[]> PLAIN = new ConcurrentHashMap<>();

    private final Block block;
    private final int meta;
    private final boolean waterlogged;
    private final StateDefinition definition;
    private volatile ShapeCache cache;

    BlockState(Block block, int meta, boolean waterlogged, StateDefinition definition) {
        this.block = block;
        this.meta = meta;
        this.waterlogged = waterlogged;
        this.definition = definition;
    }

    public static BlockState of(Block block, int meta) {
        if (block instanceof FlatBlock flat) return flat.real();
        // O 1.7.10 tem um bloco para a água parada e outro para a que corre; no jogo moderno são o mesmo.
        if (block == Blocks.flowing_water) block = Blocks.water;
        else if (block == Blocks.flowing_lava) block = Blocks.lava;
        if (block instanceof ModernBlock modern) return modern.getStateDefinition().get(meta, false);
        if (meta < 0 || meta > 15) return new BlockState(block, meta, false, null);
        BlockState[] cache = PLAIN.computeIfAbsent(block, b -> new BlockState[16]);
        BlockState state = cache[meta];
        if (state == null) cache[meta] = state = new BlockState(block, meta, false, null);
        return state;
    }

    public static BlockState of(Block block) {
        return of(block, 0);
    }

    public Block getBlock() {
        return block;
    }

    @Override
    public Block getOwner() {
        return block;
    }

    public int getMeta() {
        return meta;
    }

    /** O mesmo bloco com outro metadata, sem mexer na água dentro dele. */
    public BlockState withMeta(int meta) {
        return definition == null ? of(block, meta) : definition.get(meta, waterlogged);
    }

    public boolean isWaterlogged() {
        return waterlogged;
    }

    public boolean is(Block other) {
        if (other instanceof FlatBlock flat) return flat.matches(this);
        return block == other || block == Blocks.water && other == Blocks.flowing_water
            || block == Blocks.lava && other == Blocks.flowing_lava;
    }

    public boolean is(Predicate<BlockState> test) {
        return test.test(this);
    }

    public boolean is(TagKey<Block> tag) {
        return TagManager.contains(tag, block, meta);
    }

    public boolean isAir() {
        return block.getMaterial() == Material.air || block instanceof ModernBlock m && m.getProperties()
            .isAir();
    }

    public Material getMaterial() {
        return block.getMaterial();
    }

    public Collection<Property<?>> getProperties() {
        return definition != null ? definition.getProperties() : VanillaStates.properties(this);
    }

    public boolean hasProperty(Property<?> property) {
        return definition != null ? definition.has(property) : VanillaStates.has(this, property);
    }

    @SuppressWarnings("unchecked")
    public <T extends Comparable<T>> T getValue(Property<T> property) {
        if (definition == null) return VanillaStates.read(this, property);
        if (definition.isWaterloggable() && BlockStateProperties.WATERLOGGED.equals(property))
            return (T) Boolean.valueOf(waterlogged);
        return definition.read(meta, property);
    }

    public <T extends Comparable<T>> Optional<T> getOptionalValue(Property<T> property) {
        return hasProperty(property) ? Optional.of(getValue(property)) : Optional.empty();
    }

    public <T extends Comparable<T>, V extends T> BlockState setValue(Property<T> property, V value) {
        if (definition == null) return VanillaStates.write(this, property, value);
        if (definition.isWaterloggable() && BlockStateProperties.WATERLOGGED.equals(property))
            return definition.get(meta, (Boolean) (Object) value);
        return definition.get(definition.write(meta, property, value), waterlogged);
    }

    public <T extends Comparable<T>, V extends T> BlockState trySetValue(Property<T> property, V value) {
        return hasProperty(property) ? setValue(property, value) : this;
    }

    public <T extends Comparable<T>> BlockState cycle(Property<T> property) {
        List<T> values = property.getPossibleValues();
        return setValue(property, values.get((values.indexOf(getValue(property)) + 1) % values.size()));
    }

    /** Copia para este estado o valor de {@code property} em {@code from}, se ambos a tiverem. */
    public <T extends Comparable<T>> BlockState copyFrom(BlockState from, Property<T> property) {
        return hasProperty(property) && from.hasProperty(property) ? setValue(property, from.getValue(property)) : this;
    }

    public String valueName(Property<?> property) {
        return nameOf(property);
    }

    private <T extends Comparable<T>> String nameOf(Property<T> property) {
        return property.getName(getValue(property));
    }

    public boolean hasBlockEntity() {
        return block.hasTileEntity(meta);
    }

    public BlockState rotate(Rotation rotation) {
        return block instanceof ModernBlock m ? m.rotate(this, rotation) : VanillaStates.rotate(this, rotation);
    }

    public BlockState mirror(Mirror mirror) {
        return block instanceof ModernBlock m ? m.mirror(this, mirror) : VanillaStates.mirror(this, mirror);
    }

    public VoxelShape getShape(IBlockAccess level, BlockPos pos) {
        return getShape(level, pos, CollisionContext.empty());
    }

    public VoxelShape getShape(IBlockAccess level, BlockPos pos, CollisionContext context) {
        return block instanceof ModernBlock m ? m.getShape(this, level, pos, context)
            : VanillaStates.shape(this, level, pos);
    }

    public VoxelShape getCollisionShape(IBlockAccess level, BlockPos pos) {
        return getCollisionShape(level, pos, CollisionContext.empty());
    }

    public VoxelShape getCollisionShape(IBlockAccess level, BlockPos pos, CollisionContext context) {
        if (block instanceof ModernBlock m) return m.getCollisionShape(this, level, pos, context);
        return level instanceof World w ? VanillaStates.collision(this, w, pos) : Shapes.empty();
    }

    public boolean canBeReplaced() {
        return block.isReplaceable(EmptyBlockGetter.INSTANCE, 0, 0, 0);
    }

    /** Se dá lugar a um fluido despejado aqui: mato, tochas, trilhos e outras coisas sem corpo são levados por ele. */
    public boolean canBeReplaced(Fluid fluid) {
        return canBeReplaced() || !getMaterial().isSolid();
    }

    public FluidState getFluidState() {
        if (block instanceof ModernBlock m) return m.getFluidState(this);
        if (block instanceof BlockLiquid) {
            return FluidState.ofBlockLevel(getMaterial() == Material.water ? Fluids.WATER : Fluids.LAVA, meta);
        }
        if (block instanceof IFluidBlock f && f.getFluid() != null) {
            // Os fluidos finitos do Forge contam ao contrário: o número cresce com a quantidade, e só o cheio é fonte.
            if (block instanceof BlockFluidFinite) return meta >= 7 ? FluidState.source(f.getFluid())
                : new FluidState(
                    f.getFluid()
                        .getFlowing(),
                    meta + 1,
                    false);
            return FluidState.ofBlockLevel(f.getFluid(), meta);
        }
        return FluidState.EMPTY;
    }

    public RenderShape getRenderShape() {
        if (block instanceof ModernBlock m) return m.getRenderShape(this);
        // O líquido não tem modelo: é desenhado à parte, pelo FluidState.
        return block.getRenderType() == -1 || !getFluidState().isEmpty() ? RenderShape.INVISIBLE
            : RenderShape.MODEL;
    }

    public SoundType getSoundType() {
        return SoundType.of(block.stepSound);
    }

    public PushReaction getPistonPushReaction() {
        if (block instanceof ModernBlock m) return m.getPistonPushReaction(this);
        return switch (block.getMobilityFlag()) {
            case 1 -> PushReaction.DESTROY;
            case 2 -> PushReaction.BLOCK;
            default -> PushReaction.NORMAL;
        };
    }

    private ShapeCache cache() {
        ShapeCache c = cache;
        if (c == null) cache = c = new ShapeCache(this);
        return c;
    }

    private boolean isDynamic() {
        return block instanceof ModernBlock m && m.getProperties()
            .isDynamicShape();
    }

    /** Diz se este estado pode esconder faces dos vizinhos. */
    public boolean canOcclude() {
        if (block instanceof ModernBlock m) return m.getProperties()
            .canOcclude();
        // Lajes e escadas também escondem o que está encostado no lado cheio delas.
        return block.isOpaqueCube() || block instanceof BlockSlab || block instanceof BlockStairs;
    }

    /** Cubo inteiro e opaco. */
    public boolean isSolidRender() {
        return block instanceof ModernBlock ? cache().solidRender : block.isOpaqueCube();
    }

    public int getLightBlock() {
        return block instanceof ModernBlock ? cache().lightBlock : Math.min(15, block.getLightOpacity());
    }

    public boolean isCollisionShapeFullBlock(IBlockAccess level, BlockPos pos) {
        if (!(block instanceof ModernBlock)) return block.isNormalCube(level, pos.getX(), pos.getY(), pos.getZ());
        return isDynamic() ? Shapes.isBlock(getCollisionShape(level, pos)) : cache().collisionFull;
    }

    /** Parte da face {@code side} do cubo que este bloco cobre. */
    public VoxelShape getFaceOcclusionShape(IBlockAccess level, BlockPos pos, Direction side) {
        if (block instanceof ModernBlock m) {
            if (canOcclude() && !isDynamic()) return cache().faces[side.ordinal()];
            return m.getOcclusionShape(this, level, pos)
                .getFaceShape(side);
        }
        if (block.isOpaqueCube()) return Shapes.block();
        return VanillaStates.shape(this, level, pos)
            .getFaceShape(side);
    }

    public boolean isFaceSturdy(IBlockAccess level, BlockPos pos, Direction side) {
        return block.isSideSolid(level, pos.getX(), pos.getY(), pos.getZ(), side.toForge());
    }

    public boolean isRedstoneConductor(IBlockAccess level, BlockPos pos) {
        return block.isNormalCube(level, pos.getX(), pos.getY(), pos.getZ());
    }

    public float getDestroySpeed(IBlockAccess level, BlockPos pos) {
        return block.getBlockHardness(level instanceof World w ? w : null, pos.getX(), pos.getY(), pos.getZ());
    }

    public boolean canSurvive(World level, BlockPos pos) {
        return block instanceof ModernBlock m ? m.canSurvive(this, level, pos)
            : block.canBlockStay(level, pos.getX(), pos.getY(), pos.getZ());
    }

    /** Grava bloco por nome de registro, para sobreviver a mudanças de id numérico. */
    public NBTTagCompound writeNbt() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("Name", String.valueOf(Block.blockRegistry.getNameForObject(block)));
        if (meta != 0) tag.setInteger("Meta", meta);
        if (waterlogged) tag.setBoolean("Waterlogged", true);
        return tag;
    }

    public static BlockState readNbt(NBTTagCompound tag) {
        Object found = tag.hasKey("Name") ? Block.blockRegistry.getObject(tag.getString("Name")) : null;
        if (!(found instanceof Block b)) return of(Blocks.air);
        BlockState state = of(b, tag.getInteger("Meta"));
        return tag.getBoolean("Waterlogged") ? state.trySetValue(BlockStateProperties.WATERLOGGED, true) : state;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof BlockState s && s.block == block
            && s.meta == meta
            && s.waterlogged == waterlogged;
    }

    @Override
    public int hashCode() {
        return (System.identityHashCode(block) * 31 + meta) * 2 + (waterlogged ? 1 : 0);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(String.valueOf(Block.blockRegistry.getNameForObject(block)));
        if (definition == null) return meta == 0 ? sb.toString() : sb.append(':').append(meta).toString();
        sb.append('[');
        String sep = "";
        for (Property<?> p : getProperties()) {
            sb.append(sep).append(p.getName()).append('=').append(valueName(p));
            sep = ",";
        }
        return sb.append(']').toString();
    }

    /** Estado depois de mudar o vizinho de um lado. Blocos que não são do port não têm essa etapa. */
    public BlockState updateShape(Direction side, BlockState neighbor, World level, BlockPos pos, BlockPos neighborPos) {
        return block instanceof ModernBlock m ? m.updateShape(this, side, neighbor, level, pos, neighborPos) : this;
    }

    public void updateNeighbourShapes(World level, BlockPos pos, int flags) {
        ModernBlock.afterBlockChanged(level, pos, flags);
    }

    public VoxelShape getBlockSupportShape(IBlockAccess level, BlockPos pos) {
        if (block instanceof ModernBlock m) return m.getBlockSupportShape(this, level, pos);
        return level instanceof World world ? getCollisionShape(world, pos) : getShape(level, pos);
    }

    public VoxelShape getVisualShape(IBlockAccess level, BlockPos pos, CollisionContext context) {
        return block instanceof ModernBlock m ? m.getVisualShape(this, level, pos, context) : getShape(level, pos, context);
    }

    public VoxelShape getInteractionShape(IBlockAccess level, BlockPos pos) {
        return block instanceof ModernBlock m ? m.getInteractionShape(this, level, pos) : Shapes.empty();
    }

    public VoxelShape getOcclusionShape(IBlockAccess level, BlockPos pos) {
        return block instanceof ModernBlock m ? m.getOcclusionShape(this, level, pos)
            : block.isOpaqueCube() ? Shapes.block() : Shapes.empty();
    }

    public float getDestroyProgress(EntityPlayer player, IBlockAccess level, BlockPos pos) {
        return block.getPlayerRelativeBlockHardness(player, (World) level, pos.getX(), pos.getY(), pos.getZ());
    }

    public void spawnAfterBreak(WorldServer level, BlockPos pos, ItemStack tool, boolean experience) {
        if (block instanceof ModernBlock m) {
            m.spawnAfterBreak(this, level, pos, tool, experience);
            return;
        }
        if (!experience) return;
        int amount = block.getExpDrop(level, meta, 0);
        if (amount > 0) block.dropXpOnBlockBreak(level, pos.getX(), pos.getY(), pos.getZ(), amount);
    }

    public List<ItemStack> getDrops(LootParams.Builder params) {
        return BlockLogic.getDrops(this, params);
    }

    public ItemStack getCloneItemStack(HitResult target, World level, BlockPos pos, EntityPlayer player) {
        if (block instanceof ModernBlock m) return m.getCloneItemStack(this, target, level, pos, player);
        net.minecraft.item.Item item = block.getItem(level, pos.getX(), pos.getY(), pos.getZ());
        return item == null ? ItemStacks.EMPTY
            : new ItemStack(item, 1, block.getDamageValue(level, pos.getX(), pos.getY(), pos.getZ()));
    }

    public ItemInteractionResult useItemOn(ItemStack stack, World level, EntityPlayer player, InteractionHand hand,
        BlockHitResult hit) {
        return block instanceof ModernBlock m ? m.useItemOn(stack, this, level, hit.getBlockPos(), player, hand, hit)
            : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public InteractionResult useWithoutItem(World level, EntityPlayer player, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        if (block instanceof ModernBlock m) return m.useWithoutItem(this, level, pos, player, hit);
        com.akashic.modern.world.phys.Vec3 at = hit.getLocation();
        return block.onBlockActivated(
            level,
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            player,
            hit.getDirection()
                .get3DDataValue(),
            (float) (at.x - pos.getX()),
            (float) (at.y - pos.getY()),
            (float) (at.z - pos.getZ())) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    public void tick(WorldServer level, BlockPos pos, Random random) {
        block.updateTick(level, pos.getX(), pos.getY(), pos.getZ(), random);
    }

    public void randomTick(WorldServer level, BlockPos pos, Random random) {
        if (block instanceof ModernBlock m) m.randomTick(this, level, pos, random);
        else block.updateTick(level, pos.getX(), pos.getY(), pos.getZ(), random);
    }

    public boolean isRandomlyTicking() {
        return block instanceof ModernBlock m ? m.isRandomlyTicking(this) : block.getTickRandomly();
    }

    public void entityInside(World level, BlockPos pos, Entity entity) {
        block.onEntityCollidedWithBlock(level, pos.getX(), pos.getY(), pos.getZ(), entity);
    }

    public void onPlace(World level, BlockPos pos, BlockState old, boolean moving) {
        if (block instanceof ModernBlock m) m.onPlace(this, level, pos, old, moving);
    }

    public void onRemove(World level, BlockPos pos, BlockState next, boolean moving) {
        if (block instanceof ModernBlock m) m.onRemove(this, level, pos, next, moving);
    }

    public boolean liquid() {
        return getMaterial().isLiquid();
    }

    public boolean isSolid() {
        return getMaterial().blocksMovement();
    }

    public boolean blocksMotion() {
        return getMaterial().blocksMovement();
    }

    public boolean ignitedByLava() {
        return getMaterial().getCanBurn();
    }

    public boolean requiresCorrectToolForDrops() {
        return !getMaterial().isToolNotRequired();
    }

    public boolean isSignalSource() {
        return block.canProvidePower();
    }

    public int getSignal(IBlockAccess level, BlockPos pos, Direction side) {
        return block instanceof ModernBlock m ? m.getSignal(this, level, pos, side)
            : block.isProvidingWeakPower(level, pos.getX(), pos.getY(), pos.getZ(), side.get3DDataValue());
    }

    public int getDirectSignal(IBlockAccess level, BlockPos pos, Direction side) {
        return block instanceof ModernBlock m ? m.getDirectSignal(this, level, pos, side)
            : block.isProvidingStrongPower(level, pos.getX(), pos.getY(), pos.getZ(), side.get3DDataValue());
    }

    public boolean canRedstoneConnectTo(IBlockAccess level, BlockPos pos, Direction side) {
        if (block instanceof ModernBlock m) return m.canConnectRedstone(this, level, pos, side);
        return block.canConnectRedstone(level, pos.getX(), pos.getY(), pos.getZ(), side == null ? -1 : side.get2DDataValue());
    }

    public boolean hasAnalogOutputSignal() {
        return block.hasComparatorInputOverride();
    }

    public int getAnalogOutputSignal(World level, BlockPos pos) {
        return block instanceof ModernBlock m ? m.getAnalogOutputSignal(this, level, pos)
            : block.getComparatorInputOverride(level, pos.getX(), pos.getY(), pos.getZ(), 0);
    }

    public SoundType getSoundType(World level, BlockPos pos, Entity entity) {
        return block instanceof ModernBlock m ? m.getSoundType(this, level, pos, entity) : SoundType.of(block.stepSound);
    }

    public int getLightEmission(IBlockAccess level, BlockPos pos) {
        return block instanceof ModernBlock m ? m.getLightEmission(this, level, pos) : block.getLightValue();
    }

    public int getLightEmission() {
        return getLightEmission(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    public boolean propagatesSkylightDown(IBlockAccess level, BlockPos pos) {
        return block instanceof ModernBlock m ? m.propagatesSkylightDown(this, level, pos) : block.getLightOpacity() == 0;
    }

    public boolean canBeReplaced(BlockPlaceContext context) {
        return block instanceof ModernBlock m ? m.canBeReplaced(this, context) : canBeReplaced();
    }

    public boolean isSuffocating(IBlockAccess level, BlockPos pos) {
        return block instanceof ModernBlock m ? m.isSuffocating(this, level, pos) : block.isNormalCube();
    }

    public boolean isValidSpawn(IBlockAccess level, BlockPos pos, EntityType<?> type) {
        if (block instanceof ModernBlock m) return m.isValidSpawn(this, level, pos, type);
        return block.canCreatureSpawn(
            net.minecraft.entity.EnumCreatureType.monster,
            level,
            pos.getX(),
            pos.getY(),
            pos.getZ());
    }

    public Holder<Block> getBlockHolder() {
        return BuiltInRegistries.BLOCK.wrapAsHolder(block);
    }

    public java.util.stream.Stream<TagKey<Block>> getTags() {
        return TagManager.tagsOf(block, meta);
    }

    public Map<Property<?>, Comparable<?>> getValues() {
        Map<Property<?>, Comparable<?>> values = new java.util.LinkedHashMap<>();
        for (Property<?> p : getProperties()) values.put(p, getValue(p));
        return values;
    }

    /** Semente dos sorteios de modelo nesta posição. */
    public long getSeed(BlockPos pos) {
        return block instanceof ModernBlock modern ? modern.getSeed(this, pos) : Mth.getSeed(pos);
    }

    /** No que a ferramenta transforma este bloco, ou {@code null}. Sem {@code simulate}, pode já mudar o mundo em volta. */
    public BlockState getToolModifiedState(UseOnContext context, ItemAbility ability, boolean simulate) {
        return ToolStates.modified(this, context, ability, simulate);
    }

    /** Quanto o bloco ajuda uma mesa de encantamentos por perto. */
    public float getEnchantPowerBonus(World level, BlockPos pos) {
        return block instanceof ModernBlock modern ? modern.getEnchantPowerBonus(this, level, pos)
            : block.getEnchantPowerBonus(level, pos.getX(), pos.getY(), pos.getZ());
    }

    public int getLightBlock(IBlockAccess level, BlockPos pos) {
        return block instanceof ModernBlock m && isDynamic() ? m.getLightBlock(this, level, pos) : getLightBlock();
    }

    public BlockState rotate(World level, BlockPos pos, Rotation rotation) {
        return rotate(rotation);
    }

    /** Diz se um pistão ou uma máquina que puxa este bloco leva {@code other} junto. */
    public boolean canStickTo(BlockState other) {
        if (block instanceof ModernBlock m) return m.canStickTo(this, other);
        return Stickiness.canStick(this, other);
    }

    public boolean isStickyBlock() {
        return block instanceof ModernBlock m ? m.isStickyBlock(this) : Stickiness.isSticky(this);
    }

    public void updateIndirectNeighbourShapes(World level, BlockPos pos, int flags) {
        updateIndirectNeighbourShapes(level, pos, flags, 512);
    }

    public void updateIndirectNeighbourShapes(World level, BlockPos pos, int flags, int limit) {
        if (block instanceof ModernBlock m) m.updateIndirectNeighbourShapes(this, level, pos, flags, limit);
    }

    public float getFriction(World level, BlockPos pos, Entity entity) {
        return block instanceof ModernBlock m ? m.getFriction(this, level, pos, entity) : block.slipperiness;
    }

    /** Avisa que a entidade de bloco de {@code neighbor} mudou. */
    public void onNeighborChange(World level, BlockPos pos, BlockPos neighbor) {
        if (block instanceof ModernBlock m) m.onNeighborChange(this, level, pos, neighbor);
        else block.onNeighborChange(
            level,
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            neighbor.getX(),
            neighbor.getY(),
            neighbor.getZ());
    }

    public boolean getWeakChanges(World level, BlockPos pos) {
        return block.getWeakChanges(level, pos.getX(), pos.getY(), pos.getZ());
    }

    public void handleNeighborChanged(World level, BlockPos pos, Block source, BlockPos from, boolean isMoving) {
        level.neighborChanged(this, pos, source, from, isMoving);
    }

    public boolean skipRendering(BlockState adjacent, Direction direction) {
        if (block instanceof ModernBlock m) return m.skipRendering(this, adjacent, direction);
        // Vidro e gelo do 1.7.10 escondem a face encostada em outro igual dentro do próprio desenho.
        return block instanceof BlockBreakable && block == adjacent.block;
    }

    public boolean supportsExternalFaceHiding() {
        return !(block instanceof ModernBlock m) || m.supportsExternalFaceHiding(this);
    }

    public boolean hidesNeighborFace(IBlockAccess level, BlockPos pos, BlockState neighbor, Direction side) {
        return block instanceof ModernBlock m && m.hidesNeighborFace(level, pos, this, neighbor, side);
    }

    public boolean emissiveRendering(IBlockAccess level, BlockPos pos) {
        return block instanceof ModernBlock m && m.getProperties()
            .isEmissive(this, level, pos);
    }

    public BlockState getAppearance(IBlockAccess level, BlockPos pos, Direction side, BlockState queryState,
        BlockPos queryPos) {
        return block instanceof ModernBlock m ? m.getAppearance(this, level, pos, side, queryState, queryPos) : this;
    }

    public boolean canHarvestBlock(IBlockAccess level, BlockPos pos, EntityPlayer player) {
        if (block instanceof ModernBlock m) return m.canHarvestBlock(this, level, pos, player);
        return block.canHarvestBlock(player, meta);
    }

    public float getExplosionResistance(IBlockAccess level, BlockPos pos, Explosion explosion) {
        if (block instanceof ModernBlock m) return m.getExplosionResistance(this, level, pos, explosion);
        if (!(level instanceof World world) || explosion == null) return block.getExplosionResistance(null);
        return block.getExplosionResistance(
            explosion.exploder,
            world,
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            explosion.explosionX,
            explosion.explosionY,
            explosion.explosionZ);
    }

    /** @return verdadeiro se o bloco fez as próprias partículas de queda */
    public boolean addLandingEffects(WorldServer level, BlockPos pos, BlockState state, EntityLivingBase entity,
        int particles) {
        return block instanceof ModernBlock m && m.addLandingEffects(this, level, pos, state, entity, particles);
    }

    /** @return verdadeiro se o bloco fez as próprias partículas de corrida */
    public boolean addRunningEffects(World level, BlockPos pos, Entity entity) {
        return block instanceof ModernBlock m && m.addRunningEffects(this, level, pos, entity);
    }

    public boolean canEntityDestroy(IBlockAccess level, BlockPos pos, Entity entity) {
        return block.canEntityDestroy(level, pos.getX(), pos.getY(), pos.getZ(), entity);
    }

    public void attack(World level, BlockPos pos, EntityPlayer player) {
        block.onBlockClicked(level, pos.getX(), pos.getY(), pos.getZ(), player);
    }

    public boolean onDestroyedByPlayer(World level, BlockPos pos, EntityPlayer player, boolean willHarvest,
        FluidState fluid) {
        return block.removedByPlayer(level, player, pos.getX(), pos.getY(), pos.getZ(), willHarvest);
    }
}
