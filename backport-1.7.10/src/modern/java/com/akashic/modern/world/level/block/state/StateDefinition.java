package com.akashic.modern.world.level.block.state;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;

import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.Property;

/**
 * Conjunto de propriedades de um bloco e a tradução delas para metadata.
 *
 * <p>
 * Cada propriedade ocupa um campo de bits na ordem em que foi declarada, e o valor gravado é relativo ao estado
 * padrão, de modo que metadata 0 é sempre o estado padrão. Isso mantém o mundo estável quando uma propriedade nova é
 * acrescentada no fim. O limite é de 16 bits (EndlessIDs).
 *
 * <p>
 * {@code waterlogged} não ocupa metadata: a água é da NeoStates, que a guarda fora do bloco.
 */
public final class StateDefinition {

    public static final int MAX_BITS = 16;

    private final Block owner;
    private final Map<String, Property<?>> byName = new LinkedHashMap<>();
    private final List<Field> fields = new ArrayList<>();
    private final BlockState[] states;
    private final boolean waterloggable;
    private final int bits;
    private int[] defaults;

    private record Field(Property<?> property, int shift, int mask, int size) {}

    private StateDefinition(Block owner, Collection<Property<?>> properties) {
        this.owner = owner;
        int shift = 0;
        boolean water = false;
        for (Property<?> p : properties) {
            if (byName.put(p.getName(), p) != null)
                throw new IllegalArgumentException("Propriedade repetida em " + owner + ": " + p.getName());
            if (p.equals(BlockStateProperties.WATERLOGGED)) {
                water = true;
                continue;
            }
            int size = p.getPossibleValues().size();
            int width = size == 1 ? 0 : 32 - Integer.numberOfLeadingZeros(size - 1);
            fields.add(new Field(p, shift, (1 << width) - 1, size));
            shift += width;
        }
        if (shift > MAX_BITS)
            throw new IllegalArgumentException(owner + " precisa de " + shift + " bits de estado (máximo " + MAX_BITS + ")");
        bits = shift;
        waterloggable = water;
        defaults = new int[fields.size()];
        states = new BlockState[(1 << shift) << (water ? 1 : 0)];
    }

    public static Builder builder(Block owner) {
        return new Builder(owner);
    }

    public int getBits() {
        return bits;
    }

    public boolean isWaterloggable() {
        return waterloggable;
    }

    public Collection<Property<?>> getProperties() {
        return byName.values();
    }

    public Property<?> getProperty(String name) {
        return byName.get(name);
    }

    public BlockState any() {
        return get(0, false);
    }

    /** Só pode ser chamado enquanto o bloco está sendo construído, antes de qualquer estado ir para o mundo. */
    public BlockState setDefault(BlockState state) {
        int[] fresh = new int[fields.size()];
        for (int i = 0; i < fresh.length; i++) fresh[i] = index(fields.get(i), i, state.getMeta());
        defaults = fresh;
        java.util.Arrays.fill(states, null);
        return get(0, state.isWaterlogged());
    }

    public BlockState get(int meta, boolean waterlogged) {
        int slot = meta & (1 << bits) - 1;
        if (waterlogged && waterloggable) slot |= 1 << bits;
        BlockState state = states[slot];
        // Corrida entre threads de render só criaria um objeto repetido, e BlockState compara por valor.
        if (state == null) states[slot] = state = new BlockState(owner, slot & (1 << bits) - 1, waterlogged && waterloggable, this);
        return state;
    }

    private int index(Field field, int i, int meta) {
        int raw = meta >> field.shift & field.mask;
        return raw >= field.size ? defaults[i] : (raw + defaults[i]) % field.size;
    }

    boolean has(Property<?> property) {
        return property.equals(byName.get(property.getName()));
    }

    @SuppressWarnings("unchecked")
    <T extends Comparable<T>> T read(int meta, Property<T> property) {
        for (int i = 0; i < fields.size(); i++) {
            Field f = fields.get(i);
            if (f.property == property || f.property.equals(property))
                return (T) f.property.getPossibleValues().get(index(f, i, meta));
        }
        throw new IllegalArgumentException("Propriedade " + property + " não existe em " + owner);
    }

    <T extends Comparable<T>> int write(int meta, Property<T> property, T value) {
        for (int i = 0; i < fields.size(); i++) {
            Field f = fields.get(i);
            if (f.property != property && !f.property.equals(property)) continue;
            int index = property.indexOf(value);
            if (index < 0)
                throw new IllegalArgumentException("Valor " + value + " não é permitido para " + property + " em " + owner);
            int raw = Math.floorMod(index - defaults[i], f.size);
            return meta & ~(f.mask << f.shift) | raw << f.shift;
        }
        throw new IllegalArgumentException("Propriedade " + property + " não existe em " + owner);
    }

    /** Todos os estados possíveis, sem combinações inválidas de bits. */
    public List<BlockState> getPossibleStates() {
        List<BlockState> result = new ArrayList<>();
        for (int meta = 0; meta < 1 << bits; meta++) {
            boolean valid = true;
            for (Field f : fields) valid &= (meta >> f.shift & f.mask) < f.size;
            if (!valid) continue;
            result.add(get(meta, false));
            if (waterloggable) result.add(get(meta, true));
        }
        return result;
    }

    public static final class Builder {

        private final Block owner;
        private final List<Property<?>> properties = new ArrayList<>();

        private Builder(Block owner) {
            this.owner = owner;
        }

        public Builder add(Property<?>... added) {
            properties.addAll(List.of(added));
            return this;
        }

        public StateDefinition create() {
            return new StateDefinition(owner, properties);
        }
    }
}
