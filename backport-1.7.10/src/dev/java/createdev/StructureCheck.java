package createdev;

import static createdev.ServerChecks.say;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.Vec3i;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.nbt.NbtAccounter;
import com.akashic.modern.nbt.NbtIo;
import com.akashic.modern.world.level.block.Mirror;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * Abre todos os {@code .nbt} do jar oficial do Create ({@code -Dcreate.officialJar}), diz o que se perdeu na leitura, põe
 * cada um no mundo nos oito jeitos de virar e confere bloco por bloco.
 */
final class StructureCheck {

    /** Logo acima do chão do mundo plano, que sustenta o que se apoia embaixo. */
    private static final BlockPos AT = new BlockPos(100, 4, 100);

    private final WorldServer world;
    private final Map<String, Integer> unknown = new TreeMap<>(), lost = new TreeMap<>(), fallen = new TreeMap<>(),
        changed = new TreeMap<>();
    private String removing = "";
    private final Map<String, Set<String>> errors = new TreeMap<>();

    private StructureCheck(WorldServer world) {
        this.world = world;
    }

    static void run(WorldServer world) {
        try {
            new StructureCheck(world).all();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private void all() throws IOException {
        int files = 0, compared = 0;
        fill(64, -1, -1, Blocks.stone);
        try (ZipFile jar = new ZipFile(System.getProperty("create.officialJar"))) {
            for (Enumeration<? extends ZipEntry> all = jar.entries(); all.hasMoreElements();) {
                ZipEntry entry = all.nextElement();
                if (!entry.getName()
                    .endsWith(".nbt")) continue;
                NBTTagCompound tag = NbtIo.readCompressed(jar.getInputStream(entry), NbtAccounter.unlimitedHeap());
                read(tag);
                standIns(tag);
                try {
                    StructureTemplate template = new StructureTemplate();
                    template.load(BuiltInRegistries.BLOCK.asLookup(), tag);
                    template = copy(template);
                    for (Rotation rotation : Rotation.values())
                        for (Mirror mirror : new Mirror[] { Mirror.NONE, Mirror.LEFT_RIGHT })
                            compared += place(entry.getName(), template, rotation, mirror);
                    files++;
                } catch (Throwable e) {
                    broken(entry.getName(), e);
                }
            }
        }
        say("estruturas: %d arquivos, %d blocos conferidos no mundo", files, compared);
        errors.forEach((error, where) -> say("erro em %s: %s", where, error));
        say("nomes sem bloco: %s", unknown);
        say("propriedades perdidas na leitura: %s", lost);
        say("blocos que caíram: %s", fallen);
        say("blocos que o jogo mudou ao serem postos: %s", changed);
    }

    /** Pedra no lugar dos blocos do Create que ainda não existem, para o que se apoia neles não cair. */
    private static void standIns(NBTTagCompound tag) {
        NBTTagList palette = tag.getTagList("palette", 10);
        for (int i = 0; i < palette.tagCount(); i++) {
            NBTTagCompound entry = palette.getCompoundTagAt(i);
            String name = entry.getString("Name");
            if (name.startsWith("minecraft:") || Block.blockRegistry.containsKey(name)) continue;
            entry.setString("Name", "minecraft:stone");
            entry.removeTag("Properties");
        }
    }

    private void read(NBTTagCompound tag) {
        NBTTagList palette = tag.getTagList("palette", 10);
        for (int i = 0; i < palette.tagCount(); i++) {
            NBTTagCompound entry = palette.getCompoundTagAt(i), properties = entry.getCompoundTag("Properties");
            String name = entry.getString("Name");
            if (!name.startsWith("minecraft:")) continue;
            if (Flattening.blockState(new ResourceLocation(name)) == null) {
                unknown.merge(name.substring(10), 1, Integer::sum);
                continue;
            }
            BlockState state = single(tag, i);
            if (state == null) continue;
            for (Object key : properties.func_150296_c()) {
                String wanted = properties.getString((String) key), found = "nada";
                for (Property<?> p : state.getProperties()) if (p.getName()
                    .equals(key)) found = state.valueName(p);
                if (!found.equals(wanted)) lost.merge(name.substring(10) + " " + key + " " + wanted + "→" + found, 1, Integer::sum);
            }
        }
    }

    /** O estado que a leitura dá para uma linha da paleta. */
    private static BlockState single(NBTTagCompound tag, int index) {
        NBTTagCompound small = (NBTTagCompound) tag.copy();
        NBTTagList blocks = tag.getTagList("blocks", 10), kept = new NBTTagList();
        for (int i = 0; i < blocks.tagCount() && kept.tagCount() == 0; i++) if (blocks.getCompoundTagAt(i)
            .getInteger("state") == index) kept.appendTag(
                blocks.getCompoundTagAt(i)
                    .copy());
        if (kept.tagCount() == 0) return null;
        small.setTag("blocks", kept);
        StructureTemplate template = new StructureTemplate();
        template.load(BuiltInRegistries.BLOCK.asLookup(), small);
        return StructureTemplateAccess.first(template);
    }

    /** Passa pelo formato de arquivo do port, para conferir a gravação também. */
    private static StructureTemplate copy(StructureTemplate template) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        NbtIo.writeCompressed(template.save(new NBTTagCompound()), out);
        StructureTemplate again = new StructureTemplate();
        again.load(
            BuiltInRegistries.BLOCK.asLookup(),
            NbtIo.readCompressed(new ByteArrayInputStream(out.toByteArray()), NbtAccounter.unlimitedHeap()));
        return again;
    }

    /** Junta os erros iguais: o que importa é a causa e o primeiro método do Create na pilha. */
    private void broken(String file, Throwable e) {
        while (e.getCause() != null) e = e.getCause();
        StringBuilder at = new StringBuilder();
        for (StackTraceElement frame : e.getStackTrace()) if (frame.getClassName()
            .startsWith("com.simibubi")) {
                at.append(" em ")
                    .append(frame);
                break;
            }
        errors.computeIfAbsent(
            String.valueOf(e)
                .replaceAll("\\s+", " ") + at,
            k -> new TreeSet<>())
            .add(file.substring(file.lastIndexOf('/') + 1));
    }

    private int place(String file, StructureTemplate template, Rotation rotation, Mirror mirror) {
        StructurePlaceSettings settings = new StructurePlaceSettings().setRotation(rotation)
            .setMirror(mirror)
            .setIgnoreEntities(true);
        Vec3i size = template.getSize(rotation);
        int reach = Math.max(size.getX(), size.getZ());
        String turn = Boolean.getBoolean("createdev.turns") ? " " + rotation + " " + mirror : "";
        try {
            template.placeInWorld(world, AT, AT, settings, new Random(1), 2);
        } catch (Throwable e) {
            broken(file, e);
            fill(reach, 0, size.getY(), Blocks.air);
            return 0;
        }
        int compared = 0;
        for (StructureBlockInfo info : StructureTemplateAccess.blocks(template)) {
            BlockPos pos = StructureTemplate.calculateRelativePosition(settings, info.pos())
                .offset(AT);
            BlockState wanted = info.state()
                .mirror(mirror)
                .rotate(rotation), found = world.getBlockState(pos);
            compared++;
            if (found.getBlock() == Blocks.air && wanted.getBlock() != Blocks.air) fallen
                .merge(name(wanted.getBlock()) + " em " + file + turn, 1, Integer::sum);
            else if (!wanted.equals(found)) changed.merge(
                name(wanted.getBlock()) + ":" + wanted.getMeta() + "→" + name(found.getBlock()) + ":" + found.getMeta()
                    + (turn.isEmpty() ? "" : " em " + file + turn + " " + info.pos() + " " + wanted + " → " + found),
                1,
                Integer::sum);
        }
        removing = file.substring(file.lastIndexOf('/') + 1) + turn;
        fill(reach, 0, size.getY(), Blocks.air);
        return compared;
    }

    private void fill(int reach, int from, int to, Block block) {
        for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) for (int y = to; y >= from; y--)
            try {
                world.setBlock(AT.getX() + x, AT.getY() + y, AT.getZ() + z, block, 0, 2);
            } catch (Throwable e) {
                broken("remoção de " + removing, e);
            }
    }

    private static String name(Block block) {
        return Block.blockRegistry.getNameForObject(block)
            .replace("minecraft:", "");
    }
}
