package com.akashic.modern.world.level.block.state;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.block.Block.SoundType;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.IFluidBlock;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.level.EmptyBlockGetter;
import com.akashic.modern.world.level.block.Mirror;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.RenderShape;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.level.material.PushReaction;
import com.akashic.modern.world.phys.shapes.CollisionContext;
import com.akashic.modern.world.phys.shapes.Shapes;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/**
 * Estado de bloco imutável: um bloco mais o metadata, visto pelas propriedades. Serve também para blocos que não são
 * do port, caso em que não há propriedades (a menos que {@link VanillaStates} conheça o bloco).
 */
public final class BlockState {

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

    public int getMeta() {
        return meta;
    }

    public boolean isWaterlogged() {
        return waterlogged;
    }

    public boolean is(Block other) {
        return block == other;
    }

    public boolean is(Predicate<BlockState> test) {
        return test.test(this);
    }

    public boolean is(TagKey<Block> tag) {
        return TagManager.contains(tag, block, meta);
    }

    public boolean isAir() {
        return block.getMaterial() == Material.air;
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

    public FluidState getFluidState() {
        if (block instanceof ModernBlock m) return m.getFluidState(this);
        if (block instanceof BlockLiquid) {
            Fluid fluid = getMaterial() == Material.water ? Fluids.WATER : Fluids.LAVA;
            return meta == 0 ? FluidState.source(fluid) : new FluidState(fluid, meta >= 8 ? 8 : 8 - meta, false);
        }
        if (block instanceof IFluidBlock f && f.getFluid() != null) return meta == 0 ? FluidState.source(f.getFluid())
            : new FluidState(f.getFluid(), Math.max(1, 8 - meta), false);
        return FluidState.EMPTY;
    }

    public RenderShape getRenderShape() {
        if (block instanceof ModernBlock m) return m.getRenderShape(this);
        return block.getRenderType() == -1 ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    public SoundType getSoundType() {
        return block.stepSound;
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

    public float getDestroySpeed(World level, BlockPos pos) {
        return block.getBlockHardness(level, pos.getX(), pos.getY(), pos.getZ());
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
}
