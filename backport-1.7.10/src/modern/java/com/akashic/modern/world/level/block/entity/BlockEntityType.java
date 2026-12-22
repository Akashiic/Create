package com.akashic.modern.world.level.block.entity;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntityEnchantmentTable;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Tipo de entidade de bloco. Várias podem usar a mesma classe, o que o registro de TileEntity do 1.7.10 não permite,
 * então as do port são gravadas e recriadas por aqui.
 */
public class BlockEntityType<T extends TileEntity> {

    /** As das classes do 1.7.10, que não sabem o próprio tipo. */
    private static final Map<Class<?>, BlockEntityType<?>> LEGACY = new HashMap<>();

    // As que o port traz. Os blocos entram depois, quando são registrados.
    public static final BlockEntityType<CampfireBlockEntity> CAMPFIRE = own("campfire", CampfireBlockEntity::new);
    public static final BlockEntityType<BellBlockEntity> BELL = own("bell", BellBlockEntity::new);
    public static final BlockEntityType<LecternBlockEntity> LECTERN = own("lectern", LecternBlockEntity::new);

    // As do 1.7.10 que o Create distingue pelo tipo.
    public static final BlockEntityType<TileEntitySign> SIGN = legacy(
        "sign",
        TileEntitySign.class,
        TileEntitySign::new,
        Blocks.standing_sign,
        Blocks.wall_sign);
    public static final BlockEntityType<TileEntityCommandBlock> COMMAND_BLOCK = legacy(
        "command_block",
        TileEntityCommandBlock.class,
        TileEntityCommandBlock::new,
        Blocks.command_block);
    public static final BlockEntityType<TileEntityEnchantmentTable> ENCHANTING_TABLE = legacy(
        "enchanting_table",
        TileEntityEnchantmentTable.class,
        TileEntityEnchantmentTable::new,
        Blocks.enchanting_table);

    private static <T extends TileEntity> BlockEntityType<T> own(String name, BlockEntitySupplier<T> factory) {
        return Registry
            .register(BuiltInRegistries.BLOCK_ENTITY_TYPE, new ResourceLocation(name), new BlockEntityType<>(factory, Set.of()));
    }

    private static <T extends TileEntity> BlockEntityType<T> legacy(String name, Class<T> type, Supplier<T> factory,
        Block... blocks) {
        BlockEntityType<T> made = new BlockEntityType<>((pos, state) -> {
            T be = factory.get();
            be.xCoord = pos.getX();
            be.yCoord = pos.getY();
            be.zCoord = pos.getZ();
            return be;
        }, Set.of(blocks));
        LEGACY.put(type, made);
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, new ResourceLocation(name), made);
    }

    /** O tipo de uma entidade que não é do port, ou {@code null} se ninguém pergunta por ele. */
    public static BlockEntityType<?> ofLegacy(TileEntity be) {
        for (Class<?> c = be.getClass(); c != TileEntity.class && c != null; c = c.getSuperclass()) {
            BlockEntityType<?> type = LEGACY.get(c);
            if (type != null) return type;
        }
        return null;
    }

    @FunctionalInterface
    public interface BlockEntitySupplier<T extends TileEntity> {

        T create(BlockPos pos, BlockState state);
    }

    /** Recebe a classe de cada tipo quando ele cria a primeira entidade. Definido pelo cliente. */
    public static Consumer<Class<?>> onFirstCreated = type -> {};

    private final BlockEntitySupplier<? extends T> factory;
    private final Set<Block> validBlocks;
    private boolean created;

    public BlockEntityType(BlockEntitySupplier<? extends T> factory, Set<Block> validBlocks) {
        this.factory = factory;
        this.validBlocks = new LinkedHashSet<>(validBlocks);
    }

    /** Nome com que as entidades são gravadas. */
    public static ResourceLocation getKey(BlockEntityType<?> type) {
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type);
    }

    public T create(BlockPos pos, BlockState state) {
        T be = factory.create(pos, state);
        if (!created && be != null) {
            created = true;
            onFirstCreated.accept(be.getClass());
        }
        return be;
    }

    public boolean isValid(BlockState state) {
        return validBlocks.contains(state.getBlock());
    }

    /** Acrescenta blocos que usam este tipo. */
    public void addValidBlocks(Block... blocks) {
        validBlocks.addAll(List.of(blocks));
    }

    public Set<Block> getValidBlocks() {
        return validBlocks;
    }

    /** A entidade em {@code pos}, se for deste tipo. */
    @SuppressWarnings("unchecked")
    public T getBlockEntity(IBlockAccess level, BlockPos pos) {
        TileEntity be = level.getBlockEntity(pos);
        return be != null && be.getType() == this ? (T) be : null;
    }

    /**
     * Recria a entidade gravada em {@code tag}, sem ler os dados ainda: o estado do bloco só é conhecido quando ela
     * entra no chunk, e é aí que {@link ModernBlockEntity} os lê.
     */
    public static TileEntity loadDeferred(NBTTagCompound tag) {
        String id = tag.getString("id");
        if (id.indexOf(':') < 0) return null;
        BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(new ResourceLocation(id));
        if (type == null || type.validBlocks.isEmpty()) return null;
        BlockPos pos = new BlockPos(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"));
        TileEntity be = type.create(
            pos,
            type.validBlocks.iterator()
                .next()
                .defaultBlockState());
        if (be instanceof ModernBlockEntity modern) modern.deferLoad(tag);
        else be.readFromNBT(tag);
        return be;
    }

    @Override
    public String toString() {
        return "BlockEntityType[" + getKey(this) + "]";
    }

    public static final class Builder<T extends TileEntity> {

        private final BlockEntitySupplier<? extends T> factory;
        private final Set<Block> blocks;

        private Builder(BlockEntitySupplier<? extends T> factory, Set<Block> blocks) {
            this.factory = factory;
            this.blocks = blocks;
        }

        public static <T extends TileEntity> Builder<T> of(BlockEntitySupplier<? extends T> factory, Block... blocks) {
            return new Builder<>(factory, new LinkedHashSet<>(List.of(blocks)));
        }

        public BlockEntityType<T> build(Object dataType) {
            return new BlockEntityType<>(factory, blocks);
        }
    }
}
