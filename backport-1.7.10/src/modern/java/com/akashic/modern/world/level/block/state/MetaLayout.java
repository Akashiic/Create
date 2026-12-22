package com.akashic.modern.world.level.block.state;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import net.minecraft.block.Block;

import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.Mirror;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.block.state.properties.DoorHingeSide;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.akashic.modern.world.level.block.state.properties.RailShape;

/**
 * O que cada metadata de 0 a 15 de um bloco do 1.7.10 quer dizer em propriedades modernas. Gravar é procurar o metadata
 * que diz o que foi pedido e muda o mínimo do resto; os bits que nenhuma propriedade explica nunca mudam.
 */
final class MetaLayout implements VanillaStates.Adapter {

    /**
     * @param values   valor em cada metadata; {@code null} onde o metadata não o diz
     * @param fallback valor onde {@code values} não diz nada; {@code null} se ali a propriedade não existe
     * @param partner  bloco que tem os valores que faltam a este, como a fornalha acesa para a apagada
     * @param weight   quanto um acerto vale na procura
     */
    private record Field(Property<?> property, Object[] values, Object fallback, Supplier<Block> partner, int keep,
        int weight, BiPredicate<Integer, Object> same) {

        Object at(int meta) {
            return values[meta] != null ? values[meta] : fallback;
        }

        boolean elsewhere(Object value) {
            return partner != null && !Arrays.asList(values)
                .contains(value) && !value.equals(fallback);
        }
    }

    private static final int METAS = 16;
    private static final Map<BooleanProperty, Direction> SIDES = Map.of(
        BlockStateProperties.NORTH,
        Direction.NORTH,
        BlockStateProperties.EAST,
        Direction.EAST,
        BlockStateProperties.SOUTH,
        Direction.SOUTH,
        BlockStateProperties.WEST,
        Direction.WEST);

    private final int defaultMeta;
    private final List<Field> fields = new ArrayList<>();
    private final List<List<Property<?>>> properties = new ArrayList<>();
    /** Bits que não pertencem a nenhuma propriedade, como o tipo da madeira. */
    private int hidden = METAS - 1;
    private int groupSize = METAS;

    /** @param defaultMeta metadata do estado que o jogo moderno usa como padrão */
    MetaLayout(int defaultMeta) {
        this.defaultMeta = defaultMeta;
    }

    /** Para o tipo do bloco que é uma faixa de metadatas, e não alguns bits: gravar nunca sai da faixa. */
    MetaLayout inGroupsOf(int size) {
        groupSize = size;
        return this;
    }

    private MetaLayout add(int mask, Field field) {
        hidden &= ~mask;
        fields.add(field);
        properties.clear();
        for (int meta = 0; meta < METAS; meta++) {
            List<Property<?>> present = new ArrayList<>();
            for (Field f : fields) if (f.at(meta) != null) present.add(f.property);
            properties.add(List.copyOf(present));
        }
        return this;
    }

    private MetaLayout add(Property<?> property, int mask, Object[] values, int weight) {
        return add(mask, new Field(property, values, null, null, 0, weight, (m, v) -> v.equals(values[m])));
    }

    private static Object[] spread(int mask, Object... table) {
        Object[] values = new Object[METAS];
        for (int meta = 0; meta < METAS; meta++) {
            int index = (meta & mask) >> Integer.numberOfTrailingZeros(mask);
            if (index < table.length) values[meta] = table[index];
        }
        return values;
    }

    /** @param table valor para cada número guardado em {@code mask}; {@code null} onde a propriedade não existe */
    @SafeVarargs
    final <T extends Comparable<T>> MetaLayout with(Property<T> property, int mask, T... table) {
        return add(property, mask, spread(mask, (Object[]) table), 1);
    }

    /** Como {@link #with}, para a propriedade que decide o sentido das outras, como a metade de uma porta. */
    @SafeVarargs
    final <T extends Comparable<T>> MetaLayout leading(Property<T> property, int mask, T... table) {
        return add(property, mask, spread(mask, (Object[]) table), METAS);
    }

    /** O número guardado em {@code mask}, somado a {@code first}. */
    MetaLayout number(Property<Integer> property, int mask, int first) {
        Object[] values = new Object[METAS];
        for (int meta = 0; meta < METAS; meta++) {
            Integer value = first + ((meta & mask) >> Integer.numberOfTrailingZeros(mask));
            if (property.getPossibleValues()
                .contains(value)) values[meta] = value;
        }
        return add(property, mask, values, 1);
    }

    MetaLayout flag(BooleanProperty property, int bit) {
        return with(property, bit, false, true);
    }

    /** Verdadeiro nos metadatas listados. */
    MetaLayout trueAt(BooleanProperty property, int... metas) {
        Object[] values = new Object[METAS];
        Arrays.fill(values, false);
        for (int meta : metas) values[meta] = true;
        return add(property, METAS - 1, values, 1);
    }

    /** Valor de uma metade só da tabela: {@code table} vale onde {@code meta & half == when}; no resto, o fixo. */
    @SafeVarargs
    final <T extends Comparable<T>> MetaLayout half(int half, int when, Property<T> property, T fallback, int mask,
        T... table) {
        Object[] values = spread(mask, (Object[]) table);
        for (int meta = 0; meta < METAS; meta++) if ((meta & half) != when) values[meta] = null;
        return add(mask, new Field(property, values, fallback, null, 0, 1, (m, v) -> v.equals(values[m])));
    }

    /** Propriedade que no 1.7.10 vem dos vizinhos, ou que ele não tem. Lê sempre o mesmo e ignora a gravação. */
    <T extends Comparable<T>> MetaLayout fixed(Property<T> property, T value) {
        return add(0, new Field(property, new Object[METAS], value, null, 0, 1, (m, v) -> false));
    }

    /**
     * Propriedade que no 1.7.10 é outro bloco.
     *
     * @param keep bits do metadata que os dois blocos têm em comum
     */
    <T extends Comparable<T>> MetaLayout other(Property<T> property, T value, int keep, Supplier<Block> partner) {
        return add(0, new Field(property, new Object[METAS], value, partner, keep, 1, (m, v) -> false));
    }

    /** Como {@link #with}, com os valores que faltam em outro bloco. */
    @SafeVarargs
    final <T extends Comparable<T>> MetaLayout withOther(Property<T> property, int mask, int keep,
        Supplier<Block> partner, T... table) {
        Object[] values = spread(mask, (Object[]) table);
        return add(mask, new Field(property, values, null, partner, keep, 1, (m, v) -> v.equals(values[m])));
    }

    /** A última propriedade acrescentada também aceita um metadata em que {@code same} é verdadeiro. */
    MetaLayout alsoWhen(BiPredicate<Integer, Object> same) {
        Field f = fields.remove(fields.size() - 1);
        return add(
            0,
            new Field(f.property, f.values, f.fallback, f.partner, f.keep, f.weight, (m, v) -> f.same.test(m, v) || same.test(m, v)));
    }

    private static boolean outside(BlockState state) {
        return state.getMeta() < 0 || state.getMeta() >= METAS;
    }

    private Field field(Property<?> property) {
        for (Field f : fields) if (f.property.equals(property)) return f;
        return null;
    }

    @Override
    public int defaultMeta() {
        return defaultMeta;
    }

    @Override
    public Collection<Property<?>> properties(BlockState state) {
        return outside(state) ? List.of() : properties.get(state.getMeta());
    }

    @Override
    public Object read(BlockState state, Property<?> property) {
        return field(property).at(state.getMeta());
    }

    @Override
    public boolean knows(BlockState state, Property<?> property) {
        return !outside(state) && field(property) != null;
    }

    @Override
    public int write(BlockState state, Property<?> property, Object value) {
        return find(state.getMeta(), Map.of(field(property), value), false);
    }

    @Override
    public BlockState with(BlockState state, Property<?> property, Object value) {
        return withNamed(state, p -> p.equals(property) ? value : null);
    }

    @Override
    public BlockState withNamed(BlockState state, Function<Property<?>, Object> values) {
        if (outside(state)) return state;
        Map<Field, Object> wanted = new IdentityHashMap<>();
        for (Field f : fields) {
            Object value = values.apply(f.property);
            if (value == null) continue;
            Block partner = f.elsewhere(value) ? f.partner.get() : null;
            // O outro bloco lê as mesmas propriedades, e nele este valor já não falta.
            if (partner != null) return VanillaStates.withNamed(BlockState.of(partner, state.getMeta() & f.keep), values);
            wanted.put(f, value);
        }
        return BlockState.of(state.getBlock(), find(state.getMeta(), wanted, false));
    }

    /** @param all se um metadata que não atende a tudo deve ser recusado */
    private int find(int meta, Map<Field, Object> wanted, boolean all) {
        int best = meta, bestScore = 0;
        for (int m = 0; m < METAS; m++) {
            if (((m ^ meta) & hidden) != 0 || m / groupSize != meta / groupSize) continue;
            int hits = 0, kept = 0;
            boolean missed = false, turned = false;
            for (Field f : fields) {
                Object value = wanted.get(f);
                if (value == null) {
                    Object now = f.at(meta);
                    if (Objects.equals(f.at(m), now) || now != null && f.same.test(m, now)) kept++;
                    // Sem pedido, uma metade de porta nunca vira a outra.
                    else if (f.weight > 1) turned = true;
                } else if (f.same.test(m, value)) hits += f.weight;
                else missed = true;
            }
            if (hits == 0 || turned || all && missed) continue;
            int score = hits * METAS + kept;
            // No empate, o que mexe em menos bits.
            if (score > bestScore || score == bestScore && Integer.bitCount(m ^ meta) < Integer.bitCount(best ^ meta)) {
                best = m;
                bestScore = score;
            }
        }
        return best;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return turn(state, rotation::rotate, r -> rotation.rotate(r, 16), false);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return turn(state, mirror::mirror, r -> mirror.mirror(r, 16), mirror != Mirror.NONE);
    }

    private BlockState turn(BlockState state, UnaryOperator<Direction> turn, IntUnaryOperator sixteenths,
        boolean mirrored) {
        if (outside(state)) return state;
        int meta = state.getMeta();
        Map<Field, Object> wanted = new IdentityHashMap<>();
        for (Field f : fields) {
            Object value = f.values[meta];
            if (value instanceof Direction d) wanted.put(f, turn.apply(d));
            else if (value instanceof Direction.Axis a) wanted.put(
                f,
                turn.apply(Direction.fromAxisAndDirection(a, Direction.AxisDirection.POSITIVE))
                    .getAxis());
            else if (value instanceof RailShape shape) wanted.put(f, turn(shape, turn));
            else if (value instanceof DoorHingeSide hinge && mirrored)
                wanted.put(f, hinge == DoorHingeSide.LEFT ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT);
            else if (value != null && f.property.equals(BlockStateProperties.ROTATION_16))
                wanted.put(f, sixteenths.applyAsInt((Integer) value));
            else if (value != null && SIDES.containsKey(f.property)) {
                Direction to = turn.apply(SIDES.get(f.property));
                for (Field side : fields) if (SIDES.get(side.property) == to) wanted.put(side, value);
            }
        }
        return wanted.isEmpty() ? state : BlockState.of(state.getBlock(), find(meta, wanted, true));
    }

    private static RailShape turn(RailShape shape, UnaryOperator<Direction> turn) {
        String[] words = shape.getSerializedName()
            .split("_");
        String second = turn.apply(Direction.byName(words[1]))
            .getName();
        if (shape.isAscending()) return shape("ascending_" + second);
        String first = turn.apply(Direction.byName(words[0]))
            .getName();
        RailShape turned = shape(first + "_" + second);
        return turned != null ? turned : shape(second + "_" + first);
    }

    private static RailShape shape(String name) {
        for (RailShape s : RailShape.values()) if (s.getSerializedName()
            .equals(name)) return s;
        return null;
    }
}
