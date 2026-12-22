package com.akashic.modern.neoforged.fml;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.neoforged.bus.EventBus;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforged.bus.api.SubscribeEvent;
import com.akashic.modern.neoforged.fml.common.EventBusSubscriber;
import com.akashic.modern.neoforged.fml.common.Mod;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import com.akashic.modern.neoforged.fml.loading.FMLLoader;
import com.akashic.modern.neoforged.neoforgespi.language.IModInfo;
import com.akashic.modern.neoforged.neoforgespi.language.ModInfo;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.discovery.ASMDataTable;
import cpw.mods.fml.relauncher.Side;

/** Acha as classes com {@link Mod} e {@link EventBusSubscriber} no jar, cria os mods e inscreve os ouvintes deles. */
public final class ModScanner {

    /** Classe anotada, ainda sem carregar. */
    private record Found(String className, String modId, Set<Side> sides) {}

    private static final ClassLoader LOADER = ModScanner.class.getClassLoader();

    private final Map<String, IModInfo> declared = new LinkedHashMap<>();

    /**
     * Descreve um mod que não tem mcmod.info próprio. Os mods são criados na ordem em que forem declarados aqui, e
     * depois os outros em ordem alfabética.
     */
    public ModScanner declare(String modId, String displayName, String version) {
        declared.put(modId, new ModInfo(modId, displayName, "", version));
        return this;
    }

    /** Cria todos os mods. Chame uma vez só, durante o preInit, com a tabela que o FML entrega no evento. */
    public void construct(ASMDataTable table) {
        Side side = FMLLoader.getDist();
        Map<String, List<Found>> mods = new LinkedHashMap<>();
        for (String id : declared.keySet()) mods.put(id, new ArrayList<>());
        Map<String, List<Found>> others = new TreeMap<>();
        for (Found f : find(table, Mod.class, "value", "dist"))
            (mods.containsKey(f.modId) ? mods : others).computeIfAbsent(f.modId, k -> new ArrayList<>())
                .add(f);
        mods.putAll(others);
        mods.values()
            .removeIf(List::isEmpty);
        List<Found> subscribers = find(table, EventBusSubscriber.class, "modid", "value");

        for (Map.Entry<String, List<Found>> e : mods.entrySet()) {
            ModContainer container = ModContainer.modern(describe(e.getKey()));
            ModList.get()
                .add(container);
            ModLoadingContext context = ModLoadingContext.get();
            ModContainer before = context.swapActiveContainer(container);
            try {
                // Primeiro as classes dos dois lados, depois as que são de um só.
                e.getValue()
                    .sort(
                        Comparator.comparingInt((Found f) -> -f.sides.size())
                            .thenComparing(Found::className));
                for (Found f : e.getValue()) if (f.sides.contains(side)) create(f, container, side);
                List<RuntimeException> failures = new ArrayList<>();
                for (Found f : subscribers) {
                    if (!f.sides.contains(side) || !owner(f, mods).equals(e.getKey())) continue;
                    try {
                        subscribe(f, container);
                    } catch (IllegalStateException failure) {
                        failures.add(failure);
                    }
                }
                // Avisa de todas de uma vez, e não só da primeira.
                if (!failures.isEmpty()) {
                    IllegalStateException all = new IllegalStateException(
                        "Ouvintes que não carregaram: " + failures.stream()
                            .map(x -> x.getMessage() + " (" + x.getCause() + ")")
                            .toList(),
                        failures.get(0));
                    throw all;
                }
            } finally {
                context.swapActiveContainer(before);
            }
        }
        ModLoader.dispatchParallelEvent("construção", FMLConstructModEvent::new);
    }

    private IModInfo describe(String modId) {
        IModInfo info = declared.get(modId);
        if (info != null) return info;
        cpw.mods.fml.common.ModContainer legacy = Loader.instance()
            .getIndexedModList()
            .get(modId);
        return legacy != null ? ModList.describe(legacy) : new ModInfo(modId, modId, "", "");
    }

    private static List<Found> find(ASMDataTable table, Class<?> annotation, String idField, String sidesField) {
        // A ordem da tabela depende da ordem dos arquivos no jar, então põe em ordem alfabética.
        Set<String> names = new TreeSet<>();
        for (ASMDataTable.ASMData data : table.getAll(annotation.getName())) names.add(data.getClassName());
        List<Found> found = new ArrayList<>();
        for (String name : names) {
            Map<String, Object> values = annotations(name).getOrDefault(annotation.getName(), Map.of());
            Set<Side> sides = EnumSet.noneOf(Side.class);
            if (values.get(sidesField) instanceof List<?> list) {
                for (Object v : list) sides.add(Side.valueOf(((ClassAnnotations.EnumValue) v).name()));
            } else sides = EnumSet.of(Side.CLIENT, Side.SERVER);
            found.add(new Found(name, (String) values.getOrDefault(idField, ""), sides));
        }
        return found;
    }

    private static Map<String, Map<String, Object>> annotations(String className) {
        try (InputStream in = LOADER.getResourceAsStream(className.replace('.', '/') + ".class")) {
            if (in == null) throw new IOException("arquivo não encontrado");
            return ClassAnnotations.read(in.readAllBytes());
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler " + className, e);
        }
    }

    /** Mod dono de uma classe: o que ela diz, ou o que tem a classe principal no pacote mais próximo. */
    private static String owner(Found f, Map<String, List<Found>> mods) {
        if (!f.modId.isEmpty()) return f.modId;
        String best = null;
        int longest = -1;
        for (Map.Entry<String, List<Found>> e : mods.entrySet()) for (Found main : e.getValue()) {
            int common = commonPackages(f.className, main.className);
            if (common > longest) {
                longest = common;
                best = e.getKey();
            }
        }
        if (best == null) throw new IllegalStateException("Nenhuma classe com @Mod para receber " + f.className);
        return best;
    }

    private static int commonPackages(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        int n = 0;
        while (n < x.length - 1 && n < y.length - 1 && x[n].equals(y[n])) n++;
        return n;
    }

    private static Class<?> load(Found f) {
        try {
            return Class.forName(f.className, true, LOADER);
        } catch (ClassNotFoundException | LinkageError e) {
            throw new IllegalStateException("Não foi possível carregar " + f.className, e);
        }
    }

    private static void create(Found f, ModContainer container, Side side) {
        Constructor<?>[] constructors = load(f).getConstructors();
        if (constructors.length != 1)
            throw new IllegalStateException(f.className + " tem de ter exatamente um construtor público");
        Class<?>[] types = constructors[0].getParameterTypes();
        Object[] arguments = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            if (types[i] == IEventBus.class) arguments[i] = container.getEventBus();
            else if (types[i] == ModContainer.class) arguments[i] = container;
            else if (types[i] == Side.class) arguments[i] = side;
            else throw new IllegalStateException(f.className + " pede no construtor um valor desconhecido: " + types[i]);
        }
        try {
            constructors[0].newInstance(arguments);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("O mod " + f.modId + " falhou ao iniciar", e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Não foi possível criar " + f.className, e);
        }
    }

    private static void subscribe(Found f, ModContainer container) {
        Method[] methods;
        try {
            methods = load(f).getMethods();
        } catch (LinkageError e) {
            throw new IllegalStateException("Não foi possível ler os métodos de " + f.className, e);
        }
        for (Method method : methods) {
            if (!method.isAnnotationPresent(SubscribeEvent.class)) continue;
            boolean ofMod = IModBusEvent.class.isAssignableFrom(EventBus.eventType(method));
            ((EventBus) (ofMod ? container.getEventBus() : NeoForge.EVENT_BUS)).registerMethod(method);
        }
    }
}
