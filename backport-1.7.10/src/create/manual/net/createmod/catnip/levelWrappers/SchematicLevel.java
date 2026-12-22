package net.createmod.catnip.levelWrappers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.createmod.catnip.components.ComponentProcessors;
import net.createmod.catnip.math.BBHelper;
import net.createmod.ponder.Ponder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFurnace;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.levelgen.structure.BoundingBox;
import com.akashic.modern.world.ticks.LevelTicks;
import com.akashic.modern.world.ticks.TickPriority;

/** Mundo com os blocos e as entidades de um esquema ou de uma cena, e nada mais. */
public class SchematicLevel extends WrappedLevel implements SchematicLevelAccessor {

    protected Map<BlockPos, BlockState> blocks;
    protected Map<BlockPos, TileEntity> blockEntities;
    protected List<TileEntity> renderedBlockEntities;
    protected List<Entity> entities;
    protected BoundingBox bounds;

    public BlockPos anchor;
    public boolean renderMode;

    public SchematicLevel(World original) {
        this(BlockPos.ZERO, original);
    }

    public SchematicLevel(BlockPos anchor, World original) {
        super(original);
        this.blocks = new HashMap<>();
        this.blockEntities = new HashMap<>();
        this.bounds = new BoundingBox(BlockPos.ZERO);
        this.anchor = anchor;
        this.entities = new ArrayList<>();
        this.renderedBlockEntities = new ArrayList<>();
    }

    @Override
    public Set<BlockPos> getAllPositions() {
        return blocks.keySet();
    }

    @Override
    public boolean addFreshEntity(Entity entityIn) {
        if (entityIn instanceof EntityItemFrame itemFrame && itemFrame.getDisplayedItem() != null)
            itemFrame.setDisplayedItem(
                ComponentProcessors.withUnsafeComponentsDiscarded(itemFrame.getDisplayedItem()));
        // No original só o suporte de armaduras, que no 1.7.10 vem de outro mod.
        if (entityIn instanceof EntityLivingBase living) for (int slot = 0; slot < 5; slot++) {
            ItemStack stack = living.getEquipmentInSlot(slot);
            if (stack != null)
                living.setCurrentItemOrArmor(slot, ComponentProcessors.withUnsafeComponentsDiscarded(stack));
        }
        return entities.add(entityIn);
    }

    @Override
    public List<Entity> getEntityList() {
        return entities;
    }

    @Override
    public TileEntity getBlockEntity(BlockPos pos) {
        if (isOutsideBuildHeight(pos)) return null;
        if (blockEntities.containsKey(pos)) return blockEntities.get(pos);
        if (!blocks.containsKey(pos.subtract(anchor))) return null;

        BlockState blockState = getBlockState(pos);
        if (blockState.hasBlockEntity()) {
            try {
                BlockPos key = pos.immutable();
                TileEntity blockEntity = createBlockEntity(key, blockState);
                if (blockEntity != null) {
                    onBEadded(blockEntity, key);
                    blockEntities.put(key, blockEntity);
                    renderedBlockEntities.add(blockEntity);
                }
                return blockEntity;
            } catch (Exception e) {
                Ponder.LOGGER.debug("Could not create BlockEntity of block " + blockState, e);
            }
        }
        return null;
    }

    protected void onBEadded(TileEntity blockEntity, BlockPos pos) {
        blockEntity.setLevel(this);
    }

    @Override
    public BlockState getBlockState(BlockPos globalPos) {
        BlockPos pos = globalPos.subtract(anchor);

        if (pos.getY() - bounds.minY() == -1 && !renderMode) return Blocks.dirt.defaultBlockState();
        if (getBounds().isInside(pos) && blocks.containsKey(pos)) return processBlockStateForPrinting(blocks.get(pos));
        return Blocks.air.defaultBlockState();
    }

    @Override
    public Map<BlockPos, BlockState> getBlockMap() {
        return blocks;
    }

    @Override
    public BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return BiomeGenBase.plains;
    }

    @Override
    public int getBrightness(EnumSkyBlock lightLayer, BlockPos pos) {
        return 15;
    }

    @Override
    public int getRawBrightness(BlockPos pos, int darken) {
        return 15;
    }

    @Override
    public float getShade(Direction face, boolean hasShade) {
        return 1f;
    }

    @Override
    public boolean hasChunk(int x, int z) {
        return true;
    }

    @Override
    public int getHeightValue(int x, int z) {
        return getMinBuildHeight();
    }

    @Override
    public LevelTicks<Block> getBlockTicks() {
        return LevelTicks.blocks(this);
    }

    @Override
    public LevelTicks<Fluid> getFluidTicks() {
        return LevelTicks.fluids(this);
    }

    @Override
    public void scheduleTick(BlockPos pos, Block block, int delay) {}

    @Override
    public void scheduleTick(BlockPos pos, Block block, int delay, TickPriority priority) {}

    @Override
    public void scheduleTick(BlockPos pos, Fluid fluid, int delay) {}

    @Override
    public void scheduleTick(BlockPos pos, Fluid fluid, int delay, TickPriority priority) {}

    @Override
    public boolean destroyBlock(BlockPos pos, boolean drop) {
        return setBlock(pos, Blocks.air.defaultBlockState(), 3);
    }

    @Override
    public boolean removeBlock(BlockPos pos, boolean isMoving) {
        return setBlock(pos, Blocks.air.defaultBlockState(), 3);
    }

    @Override
    public boolean setBlock(BlockPos pos, BlockState state, int flags) {
        pos = pos.immutable()
            .subtract(anchor);
        bounds = BBHelper.encapsulate(bounds, pos);
        BlockState before = blocks.put(pos, state);
        if (blockEntities.containsKey(pos)) {
            TileEntity blockEntity = blockEntities.get(pos);
            if (!isStillValid(blockEntity, before == null ? Blocks.air.defaultBlockState() : before, state)) {
                blockEntities.remove(pos);
                renderedBlockEntities.remove(blockEntity);
            }
        }

        TileEntity blockEntity = getBlockEntity(pos);
        if (blockEntity != null) blockEntities.put(pos, blockEntity);

        return true;
    }

    /** As entidades dos blocos nascem dos blocos; o original também ignora as que lhe dão. */
    @Override
    public void setBlockEntity(TileEntity be) {}

    @Override
    public void removeBlockEntity(BlockPos pos) {}

    @Override
    public void blockEntityChanged(BlockPos pos) {}

    @Override
    public void sendBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags) {}

    @Override
    public BoundingBox getBounds() {
        return bounds;
    }

    @Override
    public void setBounds(BoundingBox bounds) {
        this.bounds = bounds;
    }

    @Override
    public Iterable<TileEntity> getBlockEntities() {
        return blockEntities.values();
    }

    @Override
    public Iterable<TileEntity> getRenderedBlockEntities() {
        return renderedBlockEntities;
    }

    protected BlockState processBlockStateForPrinting(BlockState state) {
        if (state.getBlock() == Blocks.lit_furnace) return BlockState.of(Blocks.furnace, state.getMeta());
        if (state.getBlock() instanceof BlockFurnace && state.hasProperty(BlockStateProperties.LIT))
            state = state.setValue(BlockStateProperties.LIT, false);
        return state;
    }

    @Override
    public WorldServer getLevel() {
        if (this.level instanceof WorldServer server) return server;
        throw new IllegalStateException("Cannot use IServerWorld#getWorld in a client environment");
    }
}
