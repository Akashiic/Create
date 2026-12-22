package com.akashic.modern;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ForkJoinPool;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public final class Util {

    public static final UUID NIL_UUID = new UUID(0, 0);

    private Util() {}

    public static long getMillis() {
        return getNanos() / 1000000L;
    }

    public static long getNanos() {
        return System.nanoTime();
    }

    public static <T> T make(Supplier<T> supplier) {
        return supplier.get();
    }

    public static <T> T make(T object, Consumer<? super T> action) {
        action.accept(object);
        return object;
    }

    public static <T, R> Function<T, R> memoize(Function<T, R> function) {
        Map<T, R> cache = new ConcurrentHashMap<>();
        return key -> cache.computeIfAbsent(key, function);
    }

    public static <T, U, R> BiFunction<T, U, R> memoize(BiFunction<T, U, R> function) {
        record Key<T, U>(T t, U u) {}
        Map<Key<T, U>, R> cache = new ConcurrentHashMap<>();
        return (t, u) -> cache.computeIfAbsent(new Key<>(t, u), k -> function.apply(k.t, k.u));
    }

    public static <T> T getRandom(List<T> values, Random random) {
        return values.get(random.nextInt(values.size()));
    }

    public static <T> T getRandom(T[] values, Random random) {
        return values[random.nextInt(values.length)];
    }

    public static <T> T lastOf(List<T> values) {
        return values.get(values.size() - 1);
    }

    public static <T> T findNextInIterable(Iterable<T> values, T current) {
        T first = null;
        boolean found = false;
        for (T v : values) {
            if (first == null) first = v;
            if (found) return v;
            found = v == current;
        }
        return first;
    }

    public static ExecutorService backgroundExecutor() {
        return ForkJoinPool.commonPool();
    }

    /** Anda {@code count} caracteres a partir de {@code position}, sem parar no meio de um par de substitutos. */
    public static int offsetByCodepoints(String text, int position, int count) {
        for (; count > 0 && position < text.length(); count--) position += Character.charCount(text.codePointAt(position));
        for (; count < 0 && position > 0; count++) position -= Character.charCount(text.codePointBefore(position));
        return position;
    }

    public static OS getPlatform() {
        String name = System.getProperty("os.name")
            .toLowerCase(java.util.Locale.ROOT);
        if (name.contains("win")) return OS.WINDOWS;
        if (name.contains("mac")) return OS.OSX;
        return name.contains("linux") || name.contains("unix") ? OS.LINUX : OS.UNKNOWN;
    }

    public enum OS {

        LINUX,
        SOLARIS,
        WINDOWS,
        OSX,
        UNKNOWN;

        public void openUri(URI uri) {
            try {
                if (this == LINUX) new ProcessBuilder("xdg-open", uri.toString()).start();
                else java.awt.Desktop.getDesktop()
                    .browse(uri);
            } catch (java.io.IOException e) {
                throw new IllegalStateException("Não foi possível abrir " + uri, e);
            }
        }

        public void openUri(String uri) {
            openUri(URI.create(uri));
        }

        public void openFile(java.io.File file) {
            openUri(file.toURI());
        }
    }
}
