package com.akashic.modern.nbt;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagEnd;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;

/** Liga os codecs da Mojang ao NBT do 1.7.10. */
public class NbtOps implements DynamicOps<NBTBase> {

    public static final NbtOps INSTANCE = new NbtOps();

    /** Chave que guarda, dentro de um composto, um item de lista que não é composto. */
    private static final String WRAPPED = "";
    private static final NBTBase END = new NBTTagEnd();

    protected NbtOps() {}

    @Override
    public NBTBase empty() {
        return END;
    }

    @Override
    public NBTBase emptyMap() {
        return new NBTTagCompound();
    }

    @Override
    public NBTBase emptyList() {
        return new NBTTagList();
    }

    @Override
    public <U> U convertTo(DynamicOps<U> to, NBTBase tag) {
        return switch (tag) {
            case NBTTagByte n -> to.createByte(n.func_150290_f());
            case NBTTagShort n -> to.createShort(n.func_150289_e());
            case NBTTagInt n -> to.createInt(n.func_150287_d());
            case NBTTagLong n -> to.createLong(n.func_150291_c());
            case NBTTagFloat n -> to.createFloat(n.func_150288_h());
            case NBTTagDouble n -> to.createDouble(n.func_150286_g());
            case NBTTagString s -> to.createString(s.func_150285_a_());
            case NBTTagByteArray a -> to.createByteList(ByteBuffer.wrap(a.func_150292_c()));
            case NBTTagIntArray a -> to.createIntList(IntStream.of(a.func_150302_c()));
            case NBTTagList l -> convertList(to, l);
            case NBTTagCompound c -> convertMap(to, c);
            default -> to.empty();
        };
    }

    /** A DataFixerUpper que o GTNHLib traz não tem uma resposta padrão para este. */
    @Override
    public DataResult<Boolean> getBooleanValue(NBTBase tag) {
        return getNumberValue(tag).map(n -> n.byteValue() != 0);
    }

    @Override
    public DataResult<Boolean> getBooleanValue(NBTBase tag) {
        return getNumberValue(tag).map(number -> number.byteValue() != 0);
    }

    @Override
    public DataResult<Number> getNumberValue(NBTBase tag) {
        return switch (tag) {
            case NBTTagByte n -> DataResult.success(n.func_150290_f());
            case NBTTagShort n -> DataResult.success(n.func_150289_e());
            case NBTTagInt n -> DataResult.success(n.func_150287_d());
            case NBTTagLong n -> DataResult.success(n.func_150291_c());
            case NBTTagFloat n -> DataResult.success(n.func_150288_h());
            case NBTTagDouble n -> DataResult.success(n.func_150286_g());
            default -> DataResult.error(() -> "Não é número: " + tag);
        };
    }

    @Override
    public NBTBase createNumeric(Number n) {
        return new NBTTagDouble(n.doubleValue());
    }

    @Override
    public NBTBase createByte(byte v) {
        return new NBTTagByte(v);
    }

    @Override
    public NBTBase createShort(short v) {
        return new NBTTagShort(v);
    }

    @Override
    public NBTBase createInt(int v) {
        return new NBTTagInt(v);
    }

    @Override
    public NBTBase createLong(long v) {
        return new NBTTagLong(v);
    }

    @Override
    public NBTBase createFloat(float v) {
        return new NBTTagFloat(v);
    }

    @Override
    public NBTBase createDouble(double v) {
        return new NBTTagDouble(v);
    }

    @Override
    public NBTBase createBoolean(boolean v) {
        return new NBTTagByte((byte) (v ? 1 : 0));
    }

    @Override
    public DataResult<String> getStringValue(NBTBase tag) {
        return tag instanceof NBTTagString s ? DataResult.success(s.func_150285_a_())
            : DataResult.error(() -> "Não é texto: " + tag);
    }

    @Override
    public NBTBase createString(String v) {
        return new NBTTagString(v);
    }

    @Override
    public DataResult<NBTBase> mergeToList(NBTBase list, NBTBase value) {
        return mergeToList(list, List.of(value));
    }

    @Override
    public DataResult<NBTBase> mergeToList(NBTBase list, List<NBTBase> values) {
        if (list != END && !isList(list)) return DataResult.error(() -> "Não é lista: " + list, list);
        List<NBTBase> all = new ArrayList<>();
        if (list != END) elements(list).forEach(all::add);
        all.addAll(values);
        return DataResult.success(listOf(all));
    }

    /** As listas do NBT só guardam um tipo: quando ele varia, cada item vai dentro de um composto. */
    private static NBTTagList listOf(List<NBTBase> values) {
        boolean mixed = values.stream()
            .mapToInt(NBTBase::getId)
            .distinct()
            .count() > 1;
        NBTTagList list = new NBTTagList();
        for (NBTBase v : values) {
            boolean ambiguous = v instanceof NBTTagCompound c && isWrapped(c);
            if (ambiguous || mixed && !(v instanceof NBTTagCompound)) {
                NBTTagCompound box = new NBTTagCompound();
                box.setTag(WRAPPED, v);
                v = box;
            }
            list.appendTag(v);
        }
        return list;
    }

    private static boolean isWrapped(NBTTagCompound tag) {
        return tag.getAllKeys()
            .size() == 1 && tag.hasKey(WRAPPED);
    }

    private static boolean isList(NBTBase tag) {
        return tag instanceof NBTTagList || tag instanceof NBTTagByteArray || tag instanceof NBTTagIntArray;
    }

    private static Stream<NBTBase> elements(NBTBase tag) {
        return switch (tag) {
            case NBTTagList l -> l.stream()
                .map(v -> v instanceof NBTTagCompound c && isWrapped(c) ? c.getTag(WRAPPED) : v);
            case NBTTagIntArray a -> IntStream.of(a.func_150302_c())
                .mapToObj(NBTTagInt::new);
            case NBTTagByteArray a -> IntStream.range(0, a.func_150292_c().length)
                .mapToObj(i -> new NBTTagByte(a.func_150292_c()[i]));
            default -> Stream.empty();
        };
    }

    @Override
    public DataResult<NBTBase> mergeToMap(NBTBase map, NBTBase key, NBTBase value) {
        if (map != END && !(map instanceof NBTTagCompound)) return DataResult.error(() -> "Não é composto: " + map, map);
        if (!(key instanceof NBTTagString s)) return DataResult.error(() -> "A chave não é texto: " + key, map);
        NBTTagCompound result = map == END ? new NBTTagCompound() : (NBTTagCompound) map.copy();
        result.setTag(s.func_150285_a_(), value);
        return DataResult.success(result);
    }

    @Override
    public DataResult<NBTBase> mergeToMap(NBTBase map, MapLike<NBTBase> values) {
        if (map != END && !(map instanceof NBTTagCompound)) return DataResult.error(() -> "Não é composto: " + map, map);
        NBTTagCompound result = map == END ? new NBTTagCompound() : (NBTTagCompound) map.copy();
        List<NBTBase> bad = new ArrayList<>();
        values.entries()
            .forEach(e -> {
                if (e.getFirst() instanceof NBTTagString s) result.setTag(s.func_150285_a_(), e.getSecond());
                else bad.add(e.getFirst());
            });
        return bad.isEmpty() ? DataResult.success(result)
            : DataResult.error(() -> "Chaves que não são texto: " + bad, result);
    }

    @Override
    public DataResult<Stream<Pair<NBTBase, NBTBase>>> getMapValues(NBTBase map) {
        return map instanceof NBTTagCompound c ? DataResult.success(
            new ArrayList<>(c.getAllKeys()).stream()
                .map(k -> Pair.of(createString(k), c.getTag(k))))
            : DataResult.error(() -> "Não é composto: " + map);
    }

    @Override
    public DataResult<Consumer<BiConsumer<NBTBase, NBTBase>>> getMapEntries(NBTBase map) {
        return map instanceof NBTTagCompound c ? DataResult.success(out -> {
            for (String k : new ArrayList<>(c.getAllKeys())) out.accept(createString(k), c.getTag(k));
        }) : DataResult.error(() -> "Não é composto: " + map);
    }

    @Override
    public DataResult<MapLike<NBTBase>> getMap(NBTBase map) {
        if (!(map instanceof NBTTagCompound c)) return DataResult.error(() -> "Não é composto: " + map);
        return DataResult.success(new MapLike<>() {

            @Override
            public NBTBase get(NBTBase key) {
                return key instanceof NBTTagString s ? get(s.func_150285_a_()) : null;
            }

            @Override
            public NBTBase get(String key) {
                return c.getTag(key);
            }

            @Override
            public Stream<Pair<NBTBase, NBTBase>> entries() {
                return getMapValues(c).getOrThrow();
            }

            @Override
            public String toString() {
                return "MapLike[" + c + "]";
            }
        });
    }

    @Override
    public NBTBase createMap(Stream<Pair<NBTBase, NBTBase>> map) {
        NBTTagCompound result = new NBTTagCompound();
        map.forEach(e -> result.setTag(((NBTTagString) e.getFirst()).func_150285_a_(), e.getSecond()));
        return result;
    }

    @Override
    public DataResult<Stream<NBTBase>> getStream(NBTBase tag) {
        return isList(tag) ? DataResult.success(elements(tag)) : DataResult.error(() -> "Não é lista: " + tag);
    }

    @Override
    public DataResult<Consumer<Consumer<NBTBase>>> getList(NBTBase tag) {
        return isList(tag) ? DataResult.success(out -> elements(tag).forEach(out))
            : DataResult.error(() -> "Não é lista: " + tag);
    }

    @Override
    public NBTBase createList(Stream<NBTBase> values) {
        return listOf(values.toList());
    }

    @Override
    public DataResult<ByteBuffer> getByteBuffer(NBTBase tag) {
        return tag instanceof NBTTagByteArray a ? DataResult.success(ByteBuffer.wrap(a.func_150292_c()))
            : DynamicOps.super.getByteBuffer(tag);
    }

    @Override
    public NBTBase createByteList(ByteBuffer data) {
        ByteBuffer copy = data.duplicate();
        byte[] bytes = new byte[copy.rewind()
            .remaining()];
        copy.get(bytes);
        return new NBTTagByteArray(bytes);
    }

    @Override
    public DataResult<IntStream> getIntStream(NBTBase tag) {
        return tag instanceof NBTTagIntArray a ? DataResult.success(IntStream.of(a.func_150302_c()))
            : DynamicOps.super.getIntStream(tag);
    }

    @Override
    public NBTBase createIntList(IntStream values) {
        return new NBTTagIntArray(values.toArray());
    }

    /** O 1.7.10 não tem vetor de longs, então vira lista. */
    @Override
    public NBTBase createLongList(LongStream values) {
        return createList(values.mapToObj(NBTTagLong::new));
    }

    @Override
    public NBTBase remove(NBTBase tag, String key) {
        if (!(tag instanceof NBTTagCompound c)) return tag;
        NBTTagCompound copy = (NBTTagCompound) c.copy();
        copy.removeTag(key);
        return copy;
    }

    @Override
    public String toString() {
        return "NBT";
    }
}
