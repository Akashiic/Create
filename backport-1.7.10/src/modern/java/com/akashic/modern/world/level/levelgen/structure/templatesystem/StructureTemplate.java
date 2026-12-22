package com.akashic.modern.world.level.levelgen.structure.templatesystem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSkull;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.apache.logging.log4j.LogManager;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.HolderGetter;
import com.akashic.modern.core.Vec3i;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.Clearable;
import com.akashic.modern.world.level.EmptyBlockGetter;
import com.akashic.modern.world.level.block.BlockLogic;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.Mirror;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.levelgen.structure.BoundingBox;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

/** Pedaço de mundo guardado: blocos, dados deles e entidades. É o conteúdo de um arquivo {@code .nbt} de estrutura. */
public class StructureTemplate {

    /** Versão de dados do Minecraft 1.21.1, para o jogo moderno não tentar converter o que o port grava. */
    private static final int DATA_VERSION = 3955;

    private static final Direction[] WATER_SOURCES = { Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH,
        Direction.WEST };

    /** @param nbt dados da entidade de bloco, ou {@code null} */
    public record StructureBlockInfo(BlockPos pos, BlockState state, NBTTagCompound nbt) {

        @Override
        public String toString() {
            return "<StructureBlockInfo | " + pos + " | " + state + " | " + nbt + ">";
        }
    }

    public static class StructureEntityInfo {

        public final Vec3 pos;
        public final BlockPos blockPos;
        public final NBTTagCompound nbt;

        public StructureEntityInfo(Vec3 pos, BlockPos blockPos, NBTTagCompound nbt) {
            this.pos = pos;
            this.blockPos = blockPos;
            this.nbt = nbt;
        }
    }

    public static final class Palette {

        private final List<StructureBlockInfo> blocks;

        private Palette(List<StructureBlockInfo> blocks) {
            this.blocks = blocks;
        }

        public List<StructureBlockInfo> blocks() {
            return blocks;
        }

        public List<StructureBlockInfo> blocks(Block block) {
            return blocks.stream()
                .filter(
                    b -> b.state.is(block))
                .toList();
        }
    }

    private static final ThreadLocal<Boolean> PLACING = ThreadLocal.withInitial(() -> false);

    private final List<Palette> palettes = new ArrayList<>();
    private final List<StructureEntityInfo> entities = new ArrayList<>();
    private Vec3i size = Vec3i.ZERO;
    private String author = "?";

    public Vec3i getSize() {
        return size;
    }

    public Vec3i getSize(Rotation rotation) {
        return switch (rotation) {
            case CLOCKWISE_90, COUNTERCLOCKWISE_90 -> new Vec3i(size.getZ(), size.getY(), size.getX());
            default -> size;
        };
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getAuthor() {
        return author;
    }

    // ---- Do mundo para a estrutura

    /** @param ignored bloco que não é guardado, ou {@code null} */
    public void fillFromWorld(World level, BlockPos start, Vec3i size, boolean withEntities, Block ignored) {
        if (size.getX() < 1 || size.getY() < 1 || size.getZ() < 1) return;
        this.size = size;
        BlockPos end = start.offset(size)
            .offset(-1, -1, -1);
        List<StructureBlockInfo> found = new ArrayList<>();
        for (int y = start.getY(); y <= end.getY(); y++)
            for (int x = start.getX(); x <= end.getX(); x++) for (int z = start.getZ(); z <= end.getZ(); z++) {
                BlockPos pos = new BlockPos(x, y, z);
                BlockState state = level.getBlockState(pos);
                if (ignored != null && state.is(ignored)) continue;
                TileEntity be = level.getBlockEntity(pos);
                found.add(new StructureBlockInfo(pos.subtract(start), state, be == null ? null : save(be)));
            }
        palettes.clear();
        palettes.add(new Palette(inPlacingOrder(found)));
        entities.clear();
        if (withEntities) fillEntities(level, start, end);
    }

    /** Dados da entidade de bloco com o nome dela e sem a posição, que na estrutura é outra. */
    private static NBTTagCompound save(TileEntity be) {
        NBTTagCompound tag = (NBTTagCompound) be.saveWithId()
            .copy();
        for (String key : new String[] { "x", "y", "z" }) tag.removeTag(key);
        return tag;
    }

    private void fillEntities(World level, BlockPos start, BlockPos end) {
        for (Entity entity : level
            .getEntitiesOfClass(Entity.class, AABB.encapsulatingFullBlocks(start, end), e -> !(e instanceof EntityPlayer))) {
            NBTTagCompound tag = new NBTTagCompound();
            if (!entity.writeToNBTOptional(tag)) continue;
            Vec3 pos = new Vec3(
                entity.getX() - start.getX(),
                entity.getY() - start.getY(),
                entity.getZ() - start.getZ());
            BlockPos blockPos = entity instanceof EntityHanging hanging
                ? new BlockPos(hanging.field_146063_b, hanging.field_146064_c, hanging.field_146062_d).subtract(start)
                : BlockPos.containing(pos);
            entities.add(new StructureEntityInfo(pos, blockPos, tag));
        }
    }

    /** Cubos inteiros primeiro, depois os que se apoiam neles, e por último os que têm dados. */
    private static List<StructureBlockInfo> inPlacingOrder(List<StructureBlockInfo> blocks) {
        List<StructureBlockInfo> full = new ArrayList<>(), partial = new ArrayList<>(), withData = new ArrayList<>();
        for (StructureBlockInfo b : blocks) {
            if (b.nbt != null) withData.add(b);
            else if (b.state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) full.add(b);
            else partial.add(b);
        }
        Comparator<StructureBlockInfo> order = Comparator.<StructureBlockInfo>comparingInt(b -> b.pos.getY())
            .thenComparingInt(b -> b.pos.getX())
            .thenComparingInt(b -> b.pos.getZ());
        List<StructureBlockInfo> result = new ArrayList<>(blocks.size());
        for (List<StructureBlockInfo> group : List.of(full, partial, withData)) {
            group.sort(order);
            result.addAll(group);
        }
        return result;
    }

    // ---- Posições

    public static BlockPos calculateRelativePosition(StructurePlaceSettings settings, BlockPos pos) {
        return transform(pos, settings.getMirror(), settings.getRotation(), settings.getRotationPivot());
    }

    /** Espelha e depois gira uma posição em torno do eixo vertical que passa por {@code pivot}. */
    public static BlockPos transform(BlockPos pos, Mirror mirror, Rotation rotation, BlockPos pivot) {
        int x = (mirror == Mirror.FRONT_BACK ? -pos.getX() : pos.getX()) - pivot.getX();
        int z = (mirror == Mirror.LEFT_RIGHT ? -pos.getZ() : pos.getZ()) - pivot.getZ();
        int turnedX = switch (rotation) {
            case NONE -> x;
            case CLOCKWISE_90 -> -z;
            case CLOCKWISE_180 -> -x;
            case COUNTERCLOCKWISE_90 -> z;
        };
        int turnedZ = switch (rotation) {
            case NONE -> z;
            case CLOCKWISE_90 -> x;
            case CLOCKWISE_180 -> -z;
            case COUNTERCLOCKWISE_90 -> -x;
        };
        return new BlockPos(turnedX + pivot.getX(), pos.getY(), turnedZ + pivot.getZ());
    }

    /**
     * Como {@link #transform(BlockPos, Mirror, Rotation, BlockPos)} para um ponto. O centro de cada bloco acompanha o
     * bloco, por isso o eixo passa pelo meio do bloco {@code pivot}.
     */
    public static Vec3 transform(Vec3 pos, Mirror mirror, Rotation rotation, BlockPos pivot) {
        double x = (mirror == Mirror.FRONT_BACK ? 1 - pos.x : pos.x) - pivot.getX() - 0.5;
        double z = (mirror == Mirror.LEFT_RIGHT ? 1 - pos.z : pos.z) - pivot.getZ() - 0.5;
        double turnedX = switch (rotation) {
            case NONE -> x;
            case CLOCKWISE_90 -> -z;
            case CLOCKWISE_180 -> -x;
            case COUNTERCLOCKWISE_90 -> z;
        };
        double turnedZ = switch (rotation) {
            case NONE -> z;
            case CLOCKWISE_90 -> x;
            case CLOCKWISE_180 -> -z;
            case COUNTERCLOCKWISE_90 -> -x;
        };
        return new Vec3(turnedX + pivot.getX() + 0.5, pos.y, turnedZ + pivot.getZ() + 0.5);
    }

    public BoundingBox getBoundingBox(StructurePlaceSettings settings, BlockPos start) {
        BlockPos far = new BlockPos(size).offset(-1, -1, -1);
        return BoundingBox
            .fromCorners(
                calculateRelativePosition(settings, BlockPos.ZERO),
                calculateRelativePosition(settings, far))
            .move(start);
    }

    // ---- Da estrutura para o mundo

    /**
     * @param offset onde fica o canto da estrutura
     * @param pivot  repassado aos processadores
     * @return se algo foi posto
     */
    public boolean placeInWorld(World level, BlockPos offset, BlockPos pivot, StructurePlaceSettings settings,
        Random random, int flags) {
        if (palettes.isEmpty()) return false;
        List<StructureBlockInfo> blocks = palette(settings, offset).blocks();
        boolean hasEntities = !settings.isIgnoreEntities() && !entities.isEmpty();
        if (blocks.isEmpty() && !hasEntities || size.getX() < 1 || size.getY() < 1 || size.getZ() < 1) return false;

        List<StructureBlockInfo> placed = new ArrayList<>(blocks.size());
        Map<BlockPos, FluidState> flowing = new LinkedHashMap<>();
        Set<BlockPos> sources = new HashSet<>();
        List<StructureBlockInfo> processed = processBlockInfos(level, offset, pivot, settings, blocks, this);
        boolean nested = PLACING.get();
        PLACING.set(true);
        try {
            placeBlocks(level, processed, settings, flags, placed, flowing, sources);
        } finally {
            PLACING.set(nested);
        }
        floodFromNeighbours(level, flowing, sources);

        for (StructureBlockInfo info : placed) {
            BlockPos pos = info.pos;
            if (!settings.getKnownShape()) {
                BlockState state = level.getBlockState(pos);
                BlockState connected = BlockLogic.updateFromNeighbourShapes(state, level, pos);
                if (!state.equals(connected))
                    level.setBlock(pos, connected, flags & ~LevelExt.UPDATE_NEIGHBORS | LevelExt.UPDATE_KNOWN_SHAPE);
                level.updateNeighborsAt(
                    pos,
                    connected.getBlock());
            }
            if (info.nbt != null) {
                TileEntity be = level.getBlockEntity(pos);
                if (be != null) be.setChanged();
            }
        }
        if (hasEntities) addEntitiesToWorld(level, offset, settings);
        return true;
    }

    /**
     * Verdadeiro enquanto os blocos de uma estrutura entram no mundo. Até o último entrar ninguém é avisado de vizinho
     * novo: no 1.7.10, uma tocha avisada antes de o apoio dela chegar cai e larga o item.
     */
    public static boolean isPlacing() {
        return PLACING.get();
    }

    private static void placeBlocks(World level, List<StructureBlockInfo> blocks, StructurePlaceSettings settings,
        int flags, List<StructureBlockInfo> placed, Map<BlockPos, FluidState> flowing, Set<BlockPos> sources) {
        BoundingBox bounds = settings.getBoundingBox();
        for (StructureBlockInfo info : blocks) {
            BlockPos pos = info.pos;
            if (bounds != null && !bounds.isInside(pos)) continue;
            FluidState fluid = settings.shouldApplyWaterlogging() ? level.getFluidState(pos) : FluidState.EMPTY;
            BlockState state = info.state.mirror(settings.getMirror())
                .rotate(settings.getRotation());
            if (info.nbt != null) {
                // Sem isto, uma entidade de bloco igual que já estivesse ali soltaria ou manteria o conteúdo.
                Clearable.tryClear(level.getBlockEntity(pos));
                level.setBlock(
                    pos,
                    Blocks.BARRIER.defaultBlockState(),
                    LevelExt.UPDATE_INVISIBLE | LevelExt.UPDATE_KNOWN_SHAPE);
            }
            if (!level.setBlock(pos, state, flags)) continue;
            placed.add(info);
            if (info.nbt != null) {
                TileEntity be = level.getBlockEntity(pos);
                if (be != null) be.loadWithComponents(turnSkull(state, info.nbt, settings));
            }
            if (fluid.isEmpty()) continue;
            if (state.getFluidState()
                .isSource()) sources.add(pos);
            else if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
                if (fluid.isSource()) flood(level, pos, fluid);
                else flowing.put(pos, fluid);
            }
        }
    }

    /** O crânio de chão guarda para onde olha no bloco de entidade, e não no bloco como no jogo moderno. */
    private static NBTTagCompound turnSkull(BlockState state, NBTTagCompound nbt, StructurePlaceSettings settings) {
        if (!(state.getBlock() instanceof BlockSkull) || !nbt.hasKey("Rot")) return nbt;
        NBTTagCompound turned = (NBTTagCompound) nbt.copy();
        int mirrored = settings.getMirror()
            .mirror(nbt.getByte("Rot") & 15, 16);
        turned.setByte(
            "Rot",
            (byte) settings.getRotation()
                .rotate(mirrored, 16));
        return turned;
    }

    private static void flood(World level, BlockPos pos, FluidState fluid) {
        if (!fluid.is(Fluids.WATER)) return;
        level.setBlock(
            pos,
            level.getBlockState(pos)
                .trySetValue(BlockStateProperties.WATERLOGGED, true),
            LevelExt.UPDATE_ALL);
    }

    /** Onde passava água corrente ao lado de uma fonte, o bloco posto fica com água. */
    private static void floodFromNeighbours(World level, Map<BlockPos, FluidState> flowing, Set<BlockPos> sources) {
        boolean changed = true;
        while (changed && !flowing.isEmpty()) changed = flowing.entrySet()
            .removeIf(e -> {
                for (Direction side : WATER_SOURCES) {
                    BlockPos other = e.getKey()
                        .relative(side);
                    FluidState fluid = level.getFluidState(other);
                    if (!fluid.isSource() || sources.contains(other)) continue;
                    flood(level, e.getKey(), fluid);
                    return true;
                }
                return false;
            });
    }

    /** Leva os blocos às posições do mundo e passa cada um pelos processadores. O estado ainda não é girado. */
    public static List<StructureBlockInfo> processBlockInfos(World level, BlockPos offset, BlockPos pivot,
        StructurePlaceSettings settings, List<StructureBlockInfo> blocks, StructureTemplate template) {
        List<StructureBlockInfo> result = new ArrayList<>(blocks.size());
        for (StructureBlockInfo raw : blocks) {
            StructureBlockInfo info = new StructureBlockInfo(
                calculateRelativePosition(settings, raw.pos).offset(offset),
                raw.state,
                raw.nbt == null ? null : (NBTTagCompound) raw.nbt.copy());
            for (StructureProcessor processor : settings.getProcessors()) {
                info = processor.process(level, offset, pivot, raw, info, settings, template);
                if (info == null) break;
            }
            if (info != null) result.add(info);
        }
        return result;
    }

    private void addEntitiesToWorld(World level, BlockPos offset, StructurePlaceSettings settings) {
        for (StructureEntityInfo raw : entities) {
            StructureEntityInfo info = new StructureEntityInfo(
                transform(raw.pos, settings.getMirror(), settings.getRotation(), settings.getRotationPivot())
                    .add(offset.getX(), offset.getY(), offset.getZ()),
                calculateRelativePosition(settings, raw.blockPos).offset(offset),
                (NBTTagCompound) raw.nbt.copy());
            for (StructureProcessor processor : settings.getProcessors()) {
                info = processor.processEntity(level, offset, raw, info, settings, this);
                if (info == null) break;
            }
            BoundingBox bounds = settings.getBoundingBox();
            if (info == null || bounds != null && !bounds.isInside(info.blockPos)) continue;
            Entity entity = create(level, info);
            if (entity == null) continue;
            float yaw = entity.rotate(settings.getRotation()) + entity.mirror(settings.getMirror()) - entity.rotationYaw;
            if (entity instanceof EntityHanging hanging) hang(hanging, info.blockPos, settings);
            else entity.moveTo(info.pos.x, info.pos.y, info.pos.z, yaw, entity.rotationPitch);
            level.addFreshEntity(entity);
        }
    }

    private static Entity create(World level, StructureEntityInfo info) {
        NBTTagCompound tag = info.nbt;
        tag.setTag("Pos", doubles(info.pos.x, info.pos.y, info.pos.z));
        // Cada cópia é outra entidade.
        for (String key : new String[] { "UUID", "UUIDMost", "UUIDLeast" }) tag.removeTag(key);
        try {
            return EntityList.createEntityFromNBT(tag, level);
        } catch (RuntimeException e) {
            LogManager.getLogger("Create")
                .warn("Entidade inválida na estrutura: {}", tag.getString("id"), e);
            return null;
        }
    }

    /** Quadros e molduras guardam o bloco e o lado em que estão presos em vez de uma posição livre. */
    private static void hang(EntityHanging entity, BlockPos pos, StructurePlaceSettings settings) {
        entity.field_146063_b = pos.getX();
        entity.field_146064_c = pos.getY();
        entity.field_146062_d = pos.getZ();
        Direction side = settings.getRotation()
            .rotate(
                settings.getMirror()
                    .mirror(Direction.from2DDataValue(entity.hangingDirection)));
        entity.setDirection(side.get2DDataValue());
    }

    private Palette palette(StructurePlaceSettings settings, BlockPos pos) {
        return palettes.size() == 1 ? palettes.get(0)
            : palettes.get(
                settings.getRandom(pos)
                    .nextInt(palettes.size()));
    }

    public List<StructureBlockInfo> filterBlocks(BlockPos offset, StructurePlaceSettings settings, Block block) {
        if (palettes.isEmpty()) return List.of();
        List<StructureBlockInfo> result = new ArrayList<>();
        for (StructureBlockInfo b : palette(settings, offset).blocks(block)) result.add(
            new StructureBlockInfo(
                calculateRelativePosition(settings, b.pos).offset(offset),
                b.state.rotate(settings.getRotation()),
                b.nbt));
        return result;
    }

    // ---- Arquivo

    public NBTTagCompound save(NBTTagCompound tag) {
        NBTTagList blocks = new NBTTagList(), palette = new NBTTagList();
        // Todas as paletas têm as mesmas posições; muda só o bloco em cada uma, e talvez a ordem.
        if (!palettes.isEmpty()) {
            Map<List<BlockState>, Integer> ids = new LinkedHashMap<>();
            List<Map<BlockPos, BlockState>> states = new ArrayList<>(palettes.size());
            for (Palette p : palettes) {
                Map<BlockPos, BlockState> byPos = new LinkedHashMap<>();
                for (StructureBlockInfo b : p.blocks) byPos.put(b.pos, b.state);
                states.add(byPos);
            }
            for (StructureBlockInfo info : palettes.get(0).blocks) {
                List<BlockState> variants = new ArrayList<>(palettes.size());
                for (Map<BlockPos, BlockState> byPos : states)
                    variants.add(byPos.getOrDefault(info.pos, info.state));
                NBTTagCompound entry = new NBTTagCompound();
                entry.setTag("pos", ints(info.pos.getX(), info.pos.getY(), info.pos.getZ()));
                entry.setInteger("state", ids.computeIfAbsent(variants, v -> ids.size()));
                if (info.nbt != null) entry.setTag("nbt", info.nbt);
                blocks.appendTag(entry);
            }
            if (palettes.size() == 1) {
                for (List<BlockState> v : ids.keySet()) palette.appendTag(PaletteFormat.write(v.get(0)));
            } else {
                NBTTagList all = new NBTTagList();
                for (int p = 0; p < palettes.size(); p++) {
                    NBTTagList one = new NBTTagList();
                    for (List<BlockState> v : ids.keySet()) one.appendTag(PaletteFormat.write(v.get(p)));
                    all.appendTag(one);
                }
                tag.setTag("palettes", all);
            }
        }
        if (palettes.size() <= 1) tag.setTag("palette", palette);
        tag.setTag("blocks", blocks);

        NBTTagList saved = new NBTTagList();
        for (StructureEntityInfo info : entities) {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setTag("pos", doubles(info.pos.x, info.pos.y, info.pos.z));
            entry.setTag("blockPos", ints(info.blockPos.getX(), info.blockPos.getY(), info.blockPos.getZ()));
            entry.setTag("nbt", info.nbt);
            saved.appendTag(entry);
        }
        tag.setTag("entities", saved);
        tag.setTag("size", ints(size.getX(), size.getY(), size.getZ()));
        tag.setInteger("DataVersion", DATA_VERSION);
        return tag;
    }

    /** @param lookup não usado: os blocos do 1.7.10 ficam num registro global */
    public void load(HolderGetter<Block> lookup, NBTTagCompound tag) {
        palettes.clear();
        entities.clear();
        NBTTagList s = tag.getList("size", 3);
        size = new Vec3i(s.getInt(0), s.getInt(1), s.getInt(2));

        NBTTagList blocks = tag.getList("blocks", 10);
        if (tag.hasKey("palettes", 9)) {
            NBTTagList all = tag.getList("palettes", 9);
            for (int i = 0; i < all.size(); i++) palettes.add(palette(all.getList(i), blocks));
        } else palettes.add(palette(tag.getList("palette", 10), blocks));

        NBTTagList saved = tag.getList("entities", 10);
        for (int i = 0; i < saved.size(); i++) {
            NBTTagCompound entry = saved.getCompound(i);
            if (!entry.hasKey("nbt")) continue;
            NBTTagList p = entry.getList("pos", 6), b = entry.getList("blockPos", 3);
            entities.add(
                new StructureEntityInfo(
                    new Vec3(p.getDouble(0), p.getDouble(1), p.getDouble(2)),
                    new BlockPos(b.getInt(0), b.getInt(1), b.getInt(2)),
                    entry.getCompoundTag("nbt")));
        }
    }

    private static Palette palette(NBTTagList entries, NBTTagList blocks) {
        List<BlockState> states = new ArrayList<>(entries.size());
        for (int i = 0; i < entries.size(); i++) states.add(PaletteFormat.read(entries.getCompound(i)));
        List<StructureBlockInfo> result = new ArrayList<>(blocks.size());
        for (int i = 0; i < blocks.size(); i++) {
            NBTTagCompound entry = blocks.getCompound(i);
            NBTTagList p = entry.getList("pos", 3);
            int id = entry.getInteger("state");
            result.add(
                new StructureBlockInfo(
                    new BlockPos(p.getInt(0), p.getInt(1), p.getInt(2)),
                    id >= 0 && id < states.size() ? states.get(id) : Blocks.AIR.defaultBlockState(),
                    entry.hasKey("nbt") ? entry.getCompoundTag("nbt") : null));
        }
        return new Palette(inPlacingOrder(result));
    }

    private static NBTTagList ints(int... values) {
        NBTTagList list = new NBTTagList();
        for (int v : values) list.appendTag(new NBTTagInt(v));
        return list;
    }

    private static NBTTagList doubles(double... values) {
        NBTTagList list = new NBTTagList();
        for (double v : values) list.appendTag(new NBTTagDouble(v));
        return list;
    }
}
