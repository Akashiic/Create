package com.akashic.modern.world.level.block.entity;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import net.minecraft.block.Block;
import net.minecraft.block.BlockJukebox;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntityComparator;
import net.minecraft.tileentity.TileEntityDaylightDetector;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.tileentity.TileEntityEnchantmentTable;
import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.WritableRegistry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * Tipo de entidade de bloco. Várias podem usar a mesma classe, o que o registro de TileEntity do 1.7.10 não permite,
 * então as do port são gravadas e recriadas por aqui.
 */
public class BlockEntityType<T extends TileEntity> {

    @FunctionalInterface
    public interface BlockEntitySupplier<T extends TileEntity> {

        T create(BlockPos pos, BlockState state);
    }

    /** Os tipos das entidades que não são do port, pela classe delas. */
    private static final Map<Class<?>, BlockEntityType<?>> LEGACY = new LinkedHashMap<>();
    private static final Map<String, BlockEntityType<?>> VANILLA = new LinkedHashMap<>();

    public static final BlockEntityType<TileEntityFurnace> FURNACE = vanilla("furnace", TileEntityFurnace.class);
    public static final BlockEntityType<TileEntityChest> CHEST = vanilla("chest", TileEntityChest.class);
    public static final BlockEntityType<TileEntityEnderChest> ENDER_CHEST = vanilla(
        "ender_chest",
        TileEntityEnderChest.class);
    public static final BlockEntityType<BlockJukebox.TileEntityJukebox> JUKEBOX = vanilla(
        "jukebox",
        BlockJukebox.TileEntityJukebox.class);
    public static final BlockEntityType<TileEntityDispenser> DISPENSER = vanilla(
        "dispenser",
        TileEntityDispenser.class);
    public static final BlockEntityType<TileEntityDropper> DROPPER = vanilla("dropper", TileEntityDropper.class);
    public static final BlockEntityType<TileEntitySign> SIGN = vanilla(
        "sign",
        TileEntitySign.class,
        Blocks.standing_sign,
        Blocks.wall_sign);
    public static final BlockEntityType<TileEntityMobSpawner> MOB_SPAWNER = vanilla(
        "mob_spawner",
        TileEntityMobSpawner.class);
    public static final BlockEntityType<TileEntityPiston> PISTON = vanilla("piston", TileEntityPiston.class);
    public static final BlockEntityType<TileEntityBrewingStand> BREWING_STAND = vanilla(
        "brewing_stand",
        TileEntityBrewingStand.class);
    public static final BlockEntityType<TileEntityEnchantmentTable> ENCHANTING_TABLE = vanilla(
        "enchanting_table",
        TileEntityEnchantmentTable.class,
        Blocks.enchanting_table);
    public static final BlockEntityType<TileEntityEndPortal> END_PORTAL = vanilla(
        "end_portal",
        TileEntityEndPortal.class);
    public static final BlockEntityType<TileEntityCommandBlock> COMMAND_BLOCK = vanilla(
        "command_block",
        TileEntityCommandBlock.class,
        Blocks.command_block);
    public static final BlockEntityType<TileEntityBeacon> BEACON = vanilla("beacon", TileEntityBeacon.class);
    public static final BlockEntityType<TileEntitySkull> SKULL = vanilla("skull", TileEntitySkull.class);
    public static final BlockEntityType<TileEntityDaylightDetector> DAYLIGHT_DETECTOR = vanilla(
        "daylight_detector",
        TileEntityDaylightDetector.class);
    public static final BlockEntityType<TileEntityHopper> HOPPER = vanilla("hopper", TileEntityHopper.class);
    public static final BlockEntityType<TileEntityComparator> COMPARATOR = vanilla(
        "comparator",
        TileEntityComparator.class);

    // As que o 1.7.10 não tem e o port traz. Os blocos entram depois, quando são registrados.
    public static final BlockEntityType<CampfireBlockEntity> CAMPFIRE = own("campfire", CampfireBlockEntity::new);
    public static final BlockEntityType<BellBlockEntity> BELL = own("bell", BellBlockEntity::new);
    public static final BlockEntityType<LecternBlockEntity> LECTERN = own("lectern", LecternBlockEntity::new);

    /** Recebe a classe de cada tipo quando ele cria a primeira entidade. Definido pelo cliente. */
    public static Consumer<Class<?>> onFirstCreated = type -> {};

    private final BlockEntitySupplier<? extends T> factory;
    private final Set<Block> validBlocks;
    private boolean created;

    public BlockEntityType(BlockEntitySupplier<? extends T> factory, Set<Block> validBlocks) {
        this.factory = factory;
        this.validBlocks = new LinkedHashSet<>(validBlocks);
    }

    private static <T extends TileEntity> BlockEntityType<T> vanilla(String name, Class<T> type, Block... blocks) {
        BlockEntityType<T> created = legacy(type, blocks);
        VANILLA.put(name, created);
        LEGACY.put(type, created);
        return created;
    }

    private static <T extends TileEntity> BlockEntityType<T> own(String name, BlockEntitySupplier<T> factory) {
        BlockEntityType<T> created = new BlockEntityType<>(factory, Set.of());
        VANILLA.put(name, created);
        return created;
    }

    private static <T extends TileEntity> BlockEntityType<T> legacy(Class<T> type, Block... blocks) {
        return new BlockEntityType<>((pos, state) -> {
            try {
                T be = type.getDeclaredConstructor()
                    .newInstance();
                be.xCoord = pos.getX();
                be.yCoord = pos.getY();
                be.zCoord = pos.getZ();
                return be;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("A entidade de bloco " + type.getName() + " não pode ser criada", e);
            }
        }, Set.of(blocks));
    }

    /** Os tipos do próprio jogo, pelo nome moderno. O registro os recebe daqui. */
    public static Map<String, BlockEntityType<?>> vanilla() {
        return VANILLA;
    }

    /** Tipo de uma entidade que não é do port. As de outros mods ganham o seu na primeira vez em que alguém pergunta. */
    public static BlockEntityType<?> ofLegacy(Class<? extends TileEntity> type) {
        synchronized (LEGACY) {
            BlockEntityType<?> known = LEGACY.get(type);
            if (known == null) {
                known = legacy(type);
                LEGACY.put(type, known);
                ((WritableRegistry<BlockEntityType<?>>) BuiltInRegistries.BLOCK_ENTITY_TYPE).add(
                    new ResourceLocation(
                        "legacy",
                        type.getName()
                            .toLowerCase(Locale.ROOT)
                            .replace('$', '.')),
                    known);
            }
            return known;
        }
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
        Collections.addAll(validBlocks, blocks);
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
            return new Builder<>(factory, new LinkedHashSet<>(java.util.List.of(blocks)));
        }

        public BlockEntityType<T> build(Object dataType) {
            return new BlockEntityType<>(factory, blocks);
        }
    }
}
