package com.akashic.modern.neoforge.common;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.apache.commons.lang3.tuple.Pair;

import com.akashic.modern.neoforged.fml.config.IConfigSpec;
import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.EnumGetMethod;
import com.electronwill.nightconfig.core.InMemoryFormat;
import com.electronwill.nightconfig.core.UnmodifiableCommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;

/**
 * Descrição de uma configuração: que valores existem, o padrão e os limites de cada um. Os comentários que ela põe no
 * arquivo são os mesmos do NeoForge, letra por letra, porque a tela de configuração do Create os lê.
 */
public final class ModConfigSpec implements IConfigSpec {

    private final Config spec;
    private final Config values;
    private final Map<List<String>, String> levelComments;
    private final Map<List<String>, String> levelTranslationKeys;
    private volatile ILoadedConfig loaded;

    private ModConfigSpec(Config spec, Config values, Map<List<String>, String> levelComments,
        Map<List<String>, String> levelTranslationKeys) {
        this.spec = spec;
        this.values = values;
        this.levelComments = levelComments;
        this.levelTranslationKeys = levelTranslationKeys;
    }

    // Consulta

    /** Os {@link ValueSpec}, na árvore dos grupos. */
    public UnmodifiableConfig getSpec() {
        return spec;
    }

    /** Os {@link ConfigValue}, na árvore dos grupos. */
    public UnmodifiableConfig getValues() {
        return values;
    }

    public String getLevelComment(List<String> path) {
        return levelComments.get(path);
    }

    public String getLevelTranslationKey(List<String> path) {
        return levelTranslationKeys.get(path);
    }

    public boolean isLoaded() {
        return loaded != null;
    }

    @Override
    public boolean isEmpty() {
        return spec.isEmpty();
    }

    @Override
    public void acceptConfig(ILoadedConfig config) {
        loaded = config;
        // Um valor que só muda ao reiniciar o jogo, ou o mundo, continua o mesmo quando o arquivo muda.
        forget(values, config == null ? RestartType.WORLD : RestartType.NONE);
    }

    private static void forget(UnmodifiableConfig level, RestartType atMost) {
        for (Object value : level.valueMap()
            .values()) {
            if (value instanceof ConfigValue<?> v) {
                if (v.getSpec()
                    .restartType()
                    .compareTo(atMost) <= 0) v.clearCache();
            } else forget((UnmodifiableConfig) value, atMost);
        }
    }

    public void save() {
        loadedOrThrow().save();
    }

    private ILoadedConfig loadedOrThrow() {
        ILoadedConfig config = loaded;
        if (config == null) throw new IllegalStateException("A configuração ainda não foi lida");
        return config;
    }

    // Correção

    @Override
    public boolean isCorrect(UnmodifiableCommentedConfig config) {
        return isCorrect(spec, config, new ArrayList<>());
    }

    private boolean isCorrect(UnmodifiableConfig level, UnmodifiableCommentedConfig config, List<String> path) {
        for (Map.Entry<String, Object> e : level.valueMap()
            .entrySet()) {
            List<String> key = List.of(e.getKey());
            Object value = config.getRaw(key);
            path.add(e.getKey());
            String comment;
            if (e.getValue() instanceof ValueSpec v) {
                if (!v.test(value)) return false;
                comment = v.getComment();
            } else {
                if (!(value instanceof UnmodifiableCommentedConfig child)
                    || !isCorrect((UnmodifiableConfig) e.getValue(), child, path)) return false;
                comment = levelComments.get(path);
            }
            if (!sameText(config.getComment(key), comment)) return false;
            path.remove(path.size() - 1);
        }
        return level.valueMap()
            .keySet()
            .containsAll(
                config.valueMap()
                    .keySet());
    }

    @Override
    public void correct(CommentedConfig config) {
        correct(spec, config, new ArrayList<>());
    }

    private void correct(UnmodifiableConfig level, CommentedConfig config, List<String> path) {
        for (Map.Entry<String, Object> e : level.valueMap()
            .entrySet()) {
            List<String> key = List.of(e.getKey());
            Object value = config.getRaw(key);
            path.add(e.getKey());
            String comment;
            if (e.getValue() instanceof ValueSpec v) {
                if (!v.test(value)) config.set(key, v.correct(value));
                comment = v.getComment();
            } else {
                if (!(value instanceof CommentedConfig)) config.set(key, config.createSubConfig());
                correct((UnmodifiableConfig) e.getValue(), config.get(key), path);
                comment = levelComments.get(path);
            }
            if (!sameText(config.getComment(key), comment)) {
                if (comment == null) config.removeComment(key);
                else config.setComment(key, comment);
            }
            path.remove(path.size() - 1);
        }
        for (Iterator<String> names = config.valueMap()
            .keySet()
            .iterator(); names.hasNext();) {
            String name = names.next();
            if (level.valueMap()
                .containsKey(name)) continue;
            names.remove();
            config.removeComment(List.of(name));
        }
    }

    private static boolean sameText(String a, String b) {
        return Objects.equals(a == null ? "" : a.replace("\r\n", "\n"), b == null ? "" : b.replace("\r\n", "\n"));
    }

    private static List<String> split(String path) {
        return Arrays.asList(path.split("\\."));
    }

    /** O que é preciso reiniciar para um valor novo valer. */
    public enum RestartType {

        NONE,
        WORLD,
        GAME
    }

    /** Escreve a descrição, um valor por vez, na ordem em que eles aparecem no arquivo. */
    public static class Builder {

        private final Config spec = Config.of(LinkedHashMap::new, InMemoryFormat.withUniversalSupport());
        private final Map<List<String>, String> levelComments = new HashMap<>();
        private final Map<List<String>, String> levelTranslationKeys = new HashMap<>();
        private final List<String> currentPath = new ArrayList<>();
        private final List<ConfigValue<?>> values = new ArrayList<>();

        // O que foi pedido para o próximo valor ou grupo.
        private final List<String> comment = new ArrayList<>();
        private String translationKey;
        private RestartType restartType = RestartType.NONE;

        // Forma geral

        public <T> ConfigValue<T> define(List<String> path, ValueSpec value, Supplier<T> defaultSupplier) {
            List<String> full = add(path, value);
            return new ConfigValue<>(this, full, defaultSupplier);
        }

        private List<String> add(List<String> path, ValueSpec value) {
            List<String> full = new ArrayList<>(currentPath);
            full.addAll(path);
            if (spec.contains(full)) throw new IllegalStateException("Valor repetido: " + String.join(".", full));
            spec.set(full, value);
            comment.clear();
            translationKey = null;
            restartType = RestartType.NONE;
            return List.copyOf(full);
        }

        private ValueSpec spec(Supplier<?> defaultSupplier, Predicate<Object> validator, Class<?> clazz,
            Range<?> range) {
            Objects.requireNonNull(defaultSupplier);
            Objects.requireNonNull(validator);
            return new ValueSpec(
                defaultSupplier,
                validator,
                clazz,
                range,
                comment.isEmpty() ? null : String.join("\n", comment),
                translationKey,
                restartType);
        }

        // Qualquer tipo

        public <T> ConfigValue<T> define(String path, T defaultValue) {
            return define(split(path), defaultValue);
        }

        public <T> ConfigValue<T> define(List<String> path, T defaultValue) {
            return define(
                path,
                defaultValue,
                o -> o != null && defaultValue.getClass()
                    .isAssignableFrom(o.getClass()));
        }

        public <T> ConfigValue<T> define(String path, T defaultValue, Predicate<Object> validator) {
            return define(split(path), defaultValue, validator);
        }

        public <T> ConfigValue<T> define(List<String> path, T defaultValue, Predicate<Object> validator) {
            Objects.requireNonNull(defaultValue);
            return define(path, () -> defaultValue, validator);
        }

        public <T> ConfigValue<T> define(String path, Supplier<T> defaultSupplier, Predicate<Object> validator) {
            return define(split(path), defaultSupplier, validator);
        }

        public <T> ConfigValue<T> define(List<String> path, Supplier<T> defaultSupplier,
            Predicate<Object> validator) {
            return define(path, defaultSupplier, validator, Object.class);
        }

        public <T> ConfigValue<T> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator,
            Class<?> clazz) {
            return define(path, spec(defaultSupplier, validator, clazz, null), defaultSupplier);
        }

        public <T> ConfigValue<T> defineInList(String path, T defaultValue, Collection<? extends T> acceptable) {
            return defineInList(split(path), defaultValue, acceptable);
        }

        public <T> ConfigValue<T> defineInList(List<String> path, T defaultValue,
            Collection<? extends T> acceptable) {
            return define(path, defaultValue, acceptable::contains);
        }

        public <T> ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue,
            Predicate<Object> elementValidator) {
            return defineList(split(path), () -> defaultValue, elementValidator);
        }

        public <T> ConfigValue<List<? extends T>> defineList(List<String> path,
            Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator) {
            return defineList(path, defaultSupplier, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String path, List<? extends T> defaultValue,
            Predicate<Object> elementValidator) {
            return defineListAllowEmpty(split(path), () -> defaultValue, elementValidator);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(List<String> path,
            Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator) {
            return defineList(path, defaultSupplier, elementValidator, true);
        }

        /** Uma lista com alguns elementos errados perde só esses. */
        private <T> ConfigValue<List<? extends T>> defineList(List<String> path,
            Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator, boolean allowEmpty) {
            ValueSpec base = spec(
                defaultSupplier,
                o -> o instanceof List<?> list && (allowEmpty || !list.isEmpty())
                    && list.stream()
                        .allMatch(elementValidator),
                List.class,
                null);
            return define(path, new ValueSpec(base) {

                @Override
                public Object correct(Object value) {
                    if (!(value instanceof List<?> list)) return getDefault();
                    List<?> good = list.stream()
                        .filter(elementValidator)
                        .collect(Collectors.toCollection(ArrayList::new));
                    return good.isEmpty() && !(allowEmpty && list.isEmpty()) ? getDefault() : good;
                }
            }, defaultSupplier);
        }

        // Números

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(String path, V defaultValue, V min,
            V max, Class<V> clazz) {
            return defineInRange(split(path), () -> defaultValue, min, max, clazz);
        }

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(List<String> path,
            Supplier<V> defaultSupplier, V min, V max, Class<V> clazz) {
            return define(path, rangeSpec(defaultSupplier, min, max, clazz), defaultSupplier);
        }

        private <V extends Comparable<? super V>> ValueSpec rangeSpec(Supplier<V> defaultSupplier, V min, V max,
            Class<V> clazz) {
            if (min.compareTo(max) > 0) throw new IllegalArgumentException("Limites trocados: " + min + ", " + max);
            Range<V> range = new Range<>(clazz, min, max);
            // Os espaços antes do texto existem no original e aparecem no arquivo e na tela.
            comment(" Default: " + defaultSupplier.get());
            comment(" Range: " + range);
            return spec(defaultSupplier, range, clazz, range);
        }

        public IntValue defineInRange(String path, int defaultValue, int min, int max) {
            return defineInRange(split(path), defaultValue, min, max);
        }

        public IntValue defineInRange(List<String> path, int defaultValue, int min, int max) {
            return defineInRange(path, () -> defaultValue, min, max);
        }

        public IntValue defineInRange(List<String> path, Supplier<Integer> defaultSupplier, int min, int max) {
            List<String> full = add(path, rangeSpec(defaultSupplier, min, max, Integer.class));
            return new IntValue(this, full, defaultSupplier);
        }

        public LongValue defineInRange(String path, long defaultValue, long min, long max) {
            return defineInRange(split(path), () -> defaultValue, min, max);
        }

        public LongValue defineInRange(List<String> path, Supplier<Long> defaultSupplier, long min, long max) {
            List<String> full = add(path, rangeSpec(defaultSupplier, min, max, Long.class));
            return new LongValue(this, full, defaultSupplier);
        }

        public DoubleValue defineInRange(String path, double defaultValue, double min, double max) {
            return defineInRange(split(path), defaultValue, min, max);
        }

        public DoubleValue defineInRange(List<String> path, double defaultValue, double min, double max) {
            return defineInRange(path, () -> defaultValue, min, max);
        }

        public DoubleValue defineInRange(List<String> path, Supplier<Double> defaultSupplier, double min,
            double max) {
            List<String> full = add(path, rangeSpec(defaultSupplier, min, max, Double.class));
            return new DoubleValue(this, full, defaultSupplier);
        }

        // Sim ou não

        public BooleanValue define(String path, boolean defaultValue) {
            return define(split(path), defaultValue);
        }

        public BooleanValue define(List<String> path, boolean defaultValue) {
            return define(path, () -> defaultValue);
        }

        public BooleanValue define(String path, Supplier<Boolean> defaultSupplier) {
            return define(split(path), defaultSupplier);
        }

        public BooleanValue define(List<String> path, Supplier<Boolean> defaultSupplier) {
            Predicate<Object> validator = o -> o instanceof Boolean
                || o instanceof String s && (s.equalsIgnoreCase("true") || s.equalsIgnoreCase("false"));
            List<String> full = add(path, spec(defaultSupplier, validator, Boolean.class, null));
            return new BooleanValue(this, full, defaultSupplier);
        }

        // Enums

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue) {
            return defineEnum(split(path), defaultValue);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue) {
            return defineEnum(
                path,
                defaultValue,
                EnumGetMethod.NAME_IGNORECASE,
                Arrays.asList(
                    defaultValue.getDeclaringClass()
                        .getEnumConstants()));
        }

        @SafeVarargs
        public final <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, V... acceptable) {
            return defineEnum(split(path), defaultValue, EnumGetMethod.NAME_IGNORECASE, Arrays.asList(acceptable));
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, Collection<V> acceptable) {
            return defineEnum(split(path), defaultValue, EnumGetMethod.NAME_IGNORECASE, acceptable);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue,
            EnumGetMethod converter, Collection<V> acceptable) {
            Class<V> clazz = defaultValue.getDeclaringClass();
            comment(
                "Allowed Values: " + acceptable.stream()
                    .map(Enum::name)
                    .collect(Collectors.joining(", ")));
            Predicate<Object> validator = o -> {
                if (o == null) return false;
                try {
                    return acceptable.contains(o instanceof Enum<?> ? o : converter.get(o, clazz));
                } catch (IllegalArgumentException | ClassCastException e) {
                    return false;
                }
            };
            Supplier<V> defaultSupplier = () -> defaultValue;
            List<String> full = add(path, spec(defaultSupplier, validator, clazz, null));
            return new EnumValue<>(this, full, defaultSupplier, converter, clazz);
        }

        // Detalhes do próximo valor ou grupo

        /** Acrescenta linhas ao comentário. */
        public Builder comment(String line) {
            comment.add(Objects.requireNonNull(line));
            return this;
        }

        public Builder comment(String... lines) {
            for (String line : lines) comment(line);
            return this;
        }

        public Builder translation(String key) {
            translationKey = key;
            return this;
        }

        public Builder worldRestart() {
            restartType = RestartType.WORLD;
            return this;
        }

        public Builder gameRestart() {
            restartType = RestartType.GAME;
            return this;
        }

        // Grupos

        public Builder push(String path) {
            return push(split(path));
        }

        public Builder push(List<String> path) {
            currentPath.addAll(path);
            List<String> here = List.copyOf(currentPath);
            if (!comment.isEmpty()) levelComments.put(here, String.join("\n", comment));
            comment.clear();
            if (translationKey != null) levelTranslationKeys.put(here, translationKey);
            translationKey = null;
            if (restartType != RestartType.NONE)
                throw new IllegalStateException("Um grupo não pode pedir para reiniciar: " + here);
            return this;
        }

        public Builder pop() {
            return pop(1);
        }

        public Builder pop(int count) {
            if (count > currentPath.size()) throw new IllegalArgumentException(
                "Não dá para sair de " + count + " grupos estando em " + currentPath);
            for (int i = 0; i < count; i++) currentPath.remove(currentPath.size() - 1);
            return this;
        }

        public <T> Pair<T, ModConfigSpec> configure(Function<Builder, T> consumer) {
            T result = consumer.apply(this);
            return Pair.of(result, build());
        }

        public ModConfigSpec build() {
            Config tree = Config.of(LinkedHashMap::new, InMemoryFormat.withUniversalSupport());
            for (ConfigValue<?> value : values) tree.set(value.getPath(), value);
            ModConfigSpec built = new ModConfigSpec(
                spec,
                tree,
                Map.copyOf(levelComments),
                Map.copyOf(levelTranslationKeys));
            for (ConfigValue<?> value : values) value.owner = built;
            return built;
        }
    }

    /** Limites de um número. */
    public static class Range<V extends Comparable<? super V>> implements Predicate<Object> {

        private final Class<? extends V> clazz;
        private final V min;
        private final V max;

        private Range(Class<V> clazz, V min, V max) {
            this.clazz = clazz;
            this.min = min;
            this.max = max;
        }

        public Class<? extends V> getClazz() {
            return clazz;
        }

        public V getMin() {
            return min;
        }

        public V getMax() {
            return max;
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean test(Object value) {
            if (value instanceof Number n && min instanceof Number low && max instanceof Number high)
                // No arquivo um valor decimal pode estar escrito sem o ponto.
                return low.doubleValue() <= n.doubleValue() && n.doubleValue() <= high.doubleValue();
            if (!clazz.isInstance(value)) return false;
            return ((V) value).compareTo(min) >= 0 && ((V) value).compareTo(max) <= 0;
        }

        /** O limite mais próximo de um número de fora, ou o padrão para o que não é número. */
        Object correct(Object value, Object fallback) {
            if (!(value instanceof Number n) || !(max instanceof Number high)) return fallback;
            return n.doubleValue() > high.doubleValue() ? max : min;
        }

        @Override
        public String toString() {
            if (clazz == Integer.class) {
                if (max.equals(Integer.MAX_VALUE)) return "> " + min;
                if (min.equals(Integer.MIN_VALUE)) return "< " + max;
            }
            return min + " ~ " + max;
        }
    }

    /** Tudo o que se sabe de um valor, menos ele mesmo. */
    public static class ValueSpec {

        private final Supplier<?> defaultSupplier;
        private final Predicate<Object> validator;
        private final Class<?> clazz;
        private final Range<?> range;
        private final String comment;
        private final String translationKey;
        private final RestartType restartType;

        private ValueSpec(Supplier<?> defaultSupplier, Predicate<Object> validator, Class<?> clazz, Range<?> range,
            String comment, String translationKey, RestartType restartType) {
            this.defaultSupplier = defaultSupplier;
            this.validator = validator;
            this.clazz = clazz;
            this.range = range;
            this.comment = comment;
            this.translationKey = translationKey;
            this.restartType = restartType;
        }

        private ValueSpec(ValueSpec o) {
            this(o.defaultSupplier, o.validator, o.clazz, o.range, o.comment, o.translationKey, o.restartType);
        }

        public String getComment() {
            return comment;
        }

        public String getTranslationKey() {
            return translationKey;
        }

        /** @return os limites, ou {@code null} se não for um número limitado */
        @SuppressWarnings("unchecked")
        public <V extends Comparable<? super V>> Range<V> getRange() {
            return (Range<V>) range;
        }

        public RestartType restartType() {
            return restartType;
        }

        public boolean needsWorldRestart() {
            return restartType == RestartType.WORLD;
        }

        public Class<?> getClazz() {
            return clazz;
        }

        public boolean test(Object value) {
            return validator.test(value);
        }

        /** O valor válido que mais se parece com {@code value}. */
        public Object correct(Object value) {
            return range == null ? getDefault() : range.correct(value, getDefault());
        }

        public Object getDefault() {
            return defaultSupplier.get();
        }
    }

    /** Um valor da configuração. */
    public static class ConfigValue<T> implements Supplier<T> {

        private final Builder builder;
        private final List<String> path;
        private final Supplier<T> defaultSupplier;
        private volatile T cached;
        private ModConfigSpec owner;

        ConfigValue(Builder builder, List<String> path, Supplier<T> defaultSupplier) {
            this.builder = builder;
            this.path = path;
            this.defaultSupplier = defaultSupplier;
            builder.values.add(this);
        }

        public List<String> getPath() {
            return new ArrayList<>(path);
        }

        /** Valor em uso. Antes de o arquivo ser lido isto é um erro, como no original. */
        @Override
        public T get() {
            T value = cached;
            if (value == null) cached = value = getRaw();
            return value;
        }

        /** Valor que está no arquivo, mesmo que só passe a valer depois de reiniciar. */
        public T getRaw() {
            return getRaw(
                owner().loadedOrThrow()
                    .config(),
                path,
                defaultSupplier);
        }

        T getRaw(Config config, List<String> path, Supplier<T> defaultSupplier) {
            return config.getOrElse(path, defaultSupplier);
        }

        private ModConfigSpec owner() {
            if (owner == null) throw new IllegalStateException(
                String.join(".", path) + " foi usado antes de a configuração estar pronta");
            return owner;
        }

        public T getDefault() {
            return defaultSupplier.get();
        }

        public ValueSpec getSpec() {
            return owner().spec.getRaw(path);
        }

        public Builder next() {
            return builder;
        }

        /** Grava o arquivo inteiro. */
        public void save() {
            owner().save();
        }

        /** Muda o valor em uso, sem gravar. */
        public void set(T value) {
            Objects.requireNonNull(value);
            owner().loadedOrThrow()
                .config()
                .set(path, value);
            if (getSpec().restartType() == RestartType.NONE) cached = value;
        }

        public void clearCache() {
            cached = null;
        }
    }

    public static class BooleanValue extends ConfigValue<Boolean> implements java.util.function.BooleanSupplier {

        BooleanValue(Builder builder, List<String> path, Supplier<Boolean> defaultSupplier) {
            super(builder, path, defaultSupplier);
        }

        @Override
        Boolean getRaw(Config config, List<String> path, Supplier<Boolean> defaultSupplier) {
            Object value = config.get(path);
            // A validação aceita "true" entre aspas.
            return value == null ? defaultSupplier.get()
                : value instanceof Boolean b ? b : Boolean.parseBoolean(value.toString());
        }

        @Override
        public boolean getAsBoolean() {
            return get();
        }

        public boolean isTrue() {
            return getAsBoolean();
        }

        public boolean isFalse() {
            return !getAsBoolean();
        }
    }

    public static class IntValue extends ConfigValue<Integer> implements java.util.function.IntSupplier {

        IntValue(Builder builder, List<String> path, Supplier<Integer> defaultSupplier) {
            super(builder, path, defaultSupplier);
        }

        @Override
        Integer getRaw(Config config, List<String> path, Supplier<Integer> defaultSupplier) {
            Number value = config.get(path);
            return value == null ? defaultSupplier.get() : (Integer) value.intValue();
        }

        @Override
        public int getAsInt() {
            return get();
        }
    }

    public static class LongValue extends ConfigValue<Long> implements java.util.function.LongSupplier {

        LongValue(Builder builder, List<String> path, Supplier<Long> defaultSupplier) {
            super(builder, path, defaultSupplier);
        }

        @Override
        Long getRaw(Config config, List<String> path, Supplier<Long> defaultSupplier) {
            Number value = config.get(path);
            return value == null ? defaultSupplier.get() : (Long) value.longValue();
        }

        @Override
        public long getAsLong() {
            return get();
        }
    }

    public static class DoubleValue extends ConfigValue<Double> implements java.util.function.DoubleSupplier {

        DoubleValue(Builder builder, List<String> path, Supplier<Double> defaultSupplier) {
            super(builder, path, defaultSupplier);
        }

        @Override
        Double getRaw(Config config, List<String> path, Supplier<Double> defaultSupplier) {
            Number value = config.get(path);
            return value == null ? defaultSupplier.get() : (Double) value.doubleValue();
        }

        @Override
        public double getAsDouble() {
            return get();
        }
    }

    public static class EnumValue<T extends Enum<T>> extends ConfigValue<T> {

        private final EnumGetMethod converter;
        private final Class<T> clazz;

        EnumValue(Builder builder, List<String> path, Supplier<T> defaultSupplier, EnumGetMethod converter,
            Class<T> clazz) {
            super(builder, path, defaultSupplier);
            this.converter = converter;
            this.clazz = clazz;
        }

        @Override
        T getRaw(Config config, List<String> path, Supplier<T> defaultSupplier) {
            return config.getEnumOrElse(path, clazz, converter, defaultSupplier);
        }
    }
}
