package com.akashic.modern.world.level.block.entity;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToIntFunction;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.component.DataComponentPatch;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.component.ItemComponents;
import com.akashic.modern.core.component.PatchedDataComponentMap;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.nbt.NbtOps;
import com.akashic.modern.neoforge.capabilities.LegacyItemAccess;
import com.akashic.modern.world.level.block.EntityBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.AABB;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Entidade de bloco com a interface do jogo moderno sobre o {@link TileEntity} do 1.7.10: guarda posição e estado do
 * bloco, e é criada e lida pelo {@link BlockEntityType}.
 */
public abstract class ModernBlockEntity extends TileEntity implements ModernBlock.BlockChangeListener {

    private static final String PERSISTENT = "NeoForgeData";

    /** Até que distância, em blocos, cada entidade é desenhada. Definido pelo cliente. */
    public static ToIntFunction<ModernBlockEntity> renderDistance = be -> 64;
    /** Caixa do desenho de cada entidade. Definido pelo cliente, porque o renderizador pode querer outra. */
    public static Function<ModernBlockEntity, AABB> renderBounds = ModernBlockEntity::getRenderBounds;

    private static final Logger LOGGER = LogManager.getLogger("Create");

    private final BlockEntityType<?> type;
    protected World level;
    protected BlockPos worldPosition;

    private BlockState blockState;
    private boolean stateStale;
    private NBTTagCompound pending;
    private BlockEntityTicker<TileEntity> ticker;
    private Block tickerBlock;
    private boolean loaded;
    private AABB renderBoundingBox;
    private NBTTagCompound persistentData;
    private DataComponentMap components = DataComponentMap.EMPTY;

    protected ModernBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this.type = type;
        blockState = state;
        moveTo(pos);
    }

    private void moveTo(BlockPos pos) {
        worldPosition = pos.immutable();
        renderBoundingBox = null;
        xCoord = pos.getX();
        yCoord = pos.getY();
        zCoord = pos.getZ();
    }

    @Override
    public BlockEntityType<?> getType() {
        return type;
    }

    @Override
    public World getLevel() {
        return level;
    }

    @Override
    public boolean hasLevel() {
        return level != null;
    }

    public void setLevel(World level) {
        this.level = level;
        worldObj = level;
    }

    @Override
    public BlockPos getBlockPos() {
        // Outros mods mexem nas coordenadas direto quando movem blocos.
        if (worldPosition.getX() != xCoord || worldPosition.getY() != yCoord || worldPosition.getZ() != zCoord)
            moveTo(new BlockPos(xCoord, yCoord, zCoord));
        return worldPosition;
    }

    @Override
    public BlockState getBlockState() {
        if (stateStale && level != null && level.isLoaded(getBlockPos())) {
            BlockState now = level.getBlockState(worldPosition);
            // Durante a remoção o bloco novo já está no mundo, e quem é removido ainda precisa ver o próprio.
            if (type.isValid(now)) blockState = now;
            stateStale = false;
        }
        return blockState;
    }

    public void setBlockState(BlockState state) {
        blockState = state;
        stateStale = false;
    }

    @Override
    public void beforeBlockRemoved(BlockState oldState) {
        if (this instanceof LegacyItemAccess inventory) inventory.port$items()
            .drop();
        setBlockState(oldState);
    }

    // Leitura e gravação

    protected void loadAdditional(NBTTagCompound tag) {
        if (tag.hasKey(PERSISTENT, 10)) persistentData = tag.getCompoundTag(PERSISTENT);
    }

    protected void saveAdditional(NBTTagCompound tag) {
        if (persistentData != null) tag.setTag(PERSISTENT, persistentData.copy());
    }

    public final void loadWithComponents(NBTTagCompound tag) {
        loadAdditional(tag);
        components = tag.hasKey("components", 10) ? DataComponentMap.CODEC
            .parse(NbtOps.INSTANCE, tag.getCompoundTag("components"))
            .resultOrPartial(message -> LOGGER.warn("Dados perdidos em {}: {}", this, message))
            .orElse(DataComponentMap.EMPTY) : DataComponentMap.EMPTY;
    }

    public final void loadCustomOnly(NBTTagCompound tag) {
        loadAdditional(tag);
    }

    public final NBTTagCompound saveWithoutMetadata() {
        NBTTagCompound tag = saveCustomOnly();
        if (!components.isEmpty()) tag.setTag(
            "components",
            DataComponentMap.CODEC.encodeStart(NbtOps.INSTANCE, components)
                .getOrThrow());
        return tag;
    }

    /** Sem os dados que vieram do item e que o bloco não conhece. */
    public final NBTTagCompound saveCustomOnly() {
        NBTTagCompound tag = new NBTTagCompound();
        saveAdditional(tag);
        return tag;
    }

    /** Dados livres que outros mods penduram nesta entidade. */
    @Override
    public NBTTagCompound getPersistentData() {
        if (persistentData == null) persistentData = new NBTTagCompound();
        return persistentData;
    }

    public final NBTTagCompound saveWithId() {
        NBTTagCompound tag = saveWithoutMetadata();
        tag.setString("id", String.valueOf(BlockEntityType.getKey(type)));
        return tag;
    }

    public final NBTTagCompound saveWithFullMetadata() {
        NBTTagCompound tag = saveWithId();
        BlockPos pos = getBlockPos();
        tag.setInteger("x", pos.getX());
        tag.setInteger("y", pos.getY());
        tag.setInteger("z", pos.getZ());
        return tag;
    }

    /** Cria uma entidade completa a partir de NBT, para usos fora do mundo como estruturas montadas. */
    public static TileEntity loadStatic(BlockPos pos, BlockState state, NBTTagCompound tag) {
        BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE
            .get(new ResourceLocation(tag.getString("id")));
        if (type == null) {
            TileEntity be = TileEntity.createAndLoadEntity(tag);
            if (be != null) {
                be.xCoord = pos.getX();
                be.yCoord = pos.getY();
                be.zCoord = pos.getZ();
            }
            return be;
        }
        TileEntity be = type.create(pos, state);
        if (be instanceof ModernBlockEntity modern) modern.loadWithComponents(tag);
        return be;
    }

    public static BlockPos getPosFromTag(NBTTagCompound tag) {
        return new BlockPos(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"));
    }

    void deferLoad(NBTTagCompound tag) {
        pending = tag;
    }

    /** Chamado pelo mixin de Chunk logo antes de esta entidade entrar nele. */
    public final void enterChunk(Chunk chunk, int x, int y, int z) {
        moveTo(new BlockPos(chunk.xPosition * 16 + x, y, chunk.zPosition * 16 + z));
        BlockState here = BlockState.of(chunk.getBlock(x, y, z), chunk.getBlockMetadata(x, y, z));
        if (type.isValid(here)) blockState = here;
        // A água vem do mundo, que durante a carga ainda não tem este chunk.
        stateStale = true;
        if (pending == null) return;
        NBTTagCompound tag = pending;
        pending = null;
        loadWithComponents(tag);
    }

    @Override
    public final void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        getBlockPos();
        loadWithComponents(tag);
    }

    @Override
    public final void writeToNBT(NBTTagCompound tag) {
        NBTTagCompound saved = pending != null ? pending : saveWithFullMetadata();
        for (Object key : saved.func_150296_c()) tag.setTag((String) key, saved.getTag((String) key));
    }

    // Sincronização

    /** Dados que o cliente recebe quando o chunk chega e a cada atualização. */
    public NBTTagCompound getUpdateTag() {
        return new NBTTagCompound();
    }

    /** Lê o que {@link #getUpdateTag} mandou. */
    public void handleUpdateTag(NBTTagCompound tag) {
        loadWithComponents(tag);
    }

    /** Verdadeiro para as que avisam o cliente mesmo quando não sobrou dado nenhum para mandar. */
    protected boolean sendsUpdates() {
        return false;
    }

    @Override
    public final Packet getDescriptionPacket() {
        NBTTagCompound tag = getUpdateTag();
        if (tag == null || tag.hasNoTags() && !sendsUpdates()) return null;
        BlockPos pos = getBlockPos();
        return new S35PacketUpdateTileEntity(pos.getX(), pos.getY(), pos.getZ(), 0, tag);
    }

    @Override
    public final void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        handleUpdateTag(packet.func_148857_g());
    }

    @Override
    public void setChanged() {
        if (level != null) level.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
        if (level != null && !level.isRemote) level.updateNeighbourForOutputSignal(getBlockPos(), getBlockState().getBlock());
    }

    @Override
    public final void markDirty() {
        if (this instanceof LegacyItemAccess inventory) inventory.port$items()
            .settle();
        setChanged();
    }

    public boolean triggerEvent(int id, int param) {
        return false;
    }

    @Override
    public final boolean receiveClientEvent(int id, int param) {
        return triggerEvent(id, param);
    }

    // Ciclo de vida

    /** Primeira vez no mundo, com os vizinhos já acessíveis. */
    public void onLoad() {}

    public void onChunkUnloaded() {}

    public void setRemoved() {
        super.invalidate();
    }

    public void clearRemoved() {
        super.validate();
    }

    @Override
    public final void validate() {
        clearRemoved();
    }

    @Override
    public final void invalidate() {
        setRemoved();
    }

    @Override
    public final void onChunkUnload() {
        // No jogo moderno descarregar também remove; no 1.7.10 são eventos separados.
        onChunkUnloaded();
        setRemoved();
    }

    @SuppressWarnings("unchecked")
    private BlockEntityTicker<TileEntity> ticker() {
        Block block = getBlockState().getBlock();
        if (block != tickerBlock) {
            tickerBlock = block;
            ticker = block instanceof EntityBlock e
                ? (BlockEntityTicker<TileEntity>) e.getTicker(level, blockState, (BlockEntityType<TileEntity>) type)
                : null;
        }
        return ticker;
    }

    @Override
    public final boolean canUpdate() {
        // Sem mundo ainda não dá para saber se há o que rodar.
        return true;
    }

    @Override
    public final void updateEntity() {
        if (!loaded) {
            loaded = true;
            onLoad();
        }
        BlockEntityTicker<TileEntity> t = ticker();
        if (t != null) t.tick(level, getBlockPos(), blockState, this);
    }

    @Override
    public final void updateContainingBlockInfo() {
        super.updateContainingBlockInfo();
        stateStale = true;
    }

    @Override
    public final boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x,
        int y, int z) {
        return oldBlock != newBlock;
    }

    @Override
    public final void setWorldObj(World world) {
        setLevel(world);
    }

    /** Caixa em que o desenho precisa caber para não ser cortado. Fica guardada até {@link #invalidateRenderBoundingBox}. */
    public AABB getRenderBounds() {
        getBlockPos();
        AABB box = renderBoundingBox;
        if (box == null) renderBoundingBox = box = createRenderBoundingBox();
        return box;
    }

    protected AABB createRenderBoundingBox() {
        return new AABB(getBlockPos());
    }

    protected void invalidateRenderBoundingBox() {
        renderBoundingBox = null;
    }

    /** Verdadeiro se a classe calcula a própria caixa, que então pode mudar ou passar do bloco. */
    public static boolean hasOwnRenderBounds(Class<?> type) {
        for (Class<?> c = type; c != null && c != ModernBlockEntity.class; c = c.getSuperclass())
            for (var method : c.getDeclaredMethods()) if (method.getParameterCount() == 0 && !method.isSynthetic()
                && (method.getName()
                    .equals("createRenderBoundingBox")
                    || method.getName()
                        .equals("getRenderBounds")))
                return true;
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final double getMaxRenderDistanceSquared() {
        double distance = renderDistance.applyAsInt(this);
        return distance * distance;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public final AxisAlignedBB getRenderBoundingBox() {
        return renderBounds.apply(this)
            .toLegacy();
    }

    // Dados do item que virou o bloco, e que voltam para o item quando ele quebra

    /** Dados do item que o bloco só guarda, sem usar. */
    @Override
    public DataComponentMap components() {
        return components;
    }

    public void setComponents(DataComponentMap components) {
        this.components = components;
    }

    /** Lê os dados que o bloco usa. O que for lido daqui não fica em {@link #components()}. */
    protected void applyImplicitComponents(DataComponentInput input) {}

    /** Devolve os dados que {@link #applyImplicitComponents} leu. */
    protected void collectImplicitComponents(DataComponentMap.Builder components) {}

    /** Tira do NBT o que já vai nos dados do item. */
    public void removeComponentsFromTag(NBTTagCompound tag) {}

    @Override
    public final void applyComponentsFromItemStack(ItemStack stack) {
        applyComponents(ItemComponents.prototype(stack), stack.getComponentsPatch());
    }

    public final void applyComponents(DataComponentMap prototype, DataComponentPatch patch) {
        Set<DataComponentType<?>> used = new HashSet<>();
        used.add(DataComponents.BLOCK_ENTITY_DATA);
        DataComponentMap all = PatchedDataComponentMap.fromPatch(prototype, patch);
        applyImplicitComponents(new DataComponentInput() {

            @Override
            public <T> T get(DataComponentType<T> type) {
                used.add(type);
                return all.get(type);
            }

            @Override
            public <T> T getOrDefault(DataComponentType<? extends T> type, T fallback) {
                used.add(type);
                return all.getOrDefault(type, fallback);
            }
        });
        components = patch.forget(used::contains)
            .split()
            .added();
    }

    @Override
    public final DataComponentMap collectComponents() {
        DataComponentMap.Builder all = DataComponentMap.builder()
            .addAll(components);
        collectImplicitComponents(all);
        return all.build();
    }

    /** Dados do item, para a entidade tirar os que usa. */
    protected interface DataComponentInput {

        /** @return {@code null} se o item não tem o dado */
        <T> T get(DataComponentType<T> type);

        <T> T getOrDefault(DataComponentType<? extends T> type, T fallback);
    }

    /** Põe em um NBT solto o nome do tipo de entidade a que ele pertence. */
    public static void addEntityType(NBTTagCompound tag, BlockEntityType<?> type) {
        tag.setString("id", String.valueOf(BlockEntityType.getKey(type)));
    }
}
