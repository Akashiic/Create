package com.akashic.modern.core;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** O que o port usa do código do Et Futurum Requiem. O mod é opcional, por isso nada aqui o cita direto. */
public final class EtFuturum {

    private static final String PACKAGE = "ganymedes01.etfuturum.";
    private static final MethodHandle COMPOST_CHANCE = find(
        "api.CompostingRegistry",
        "getCompostChance",
        int.class,
        ItemStack.class);
    private static final MethodHandle ADD_TO_COMPOSTER = find(
        "blocks.BlockComposter",
        "addToComposter",
        boolean.class,
        World.class,
        int.class,
        int.class,
        int.class,
        ItemStack.class);

    private static final MethodHandle IS_WAX = find("blocks.IDegradable", "isWaxableMaterial", boolean.class, ItemStack.class);

    private EtFuturum() {}

    /** Se o item encera o cobre: o favo de mel ou o que a configuração do Et Futurum aceita no lugar dele. */
    public static boolean isWax(ItemStack stack) {
        if (IS_WAX == null || stack.isEmpty()) return false;
        try {
            return (boolean) IS_WAX.invokeExact(stack);
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    private static MethodHandle find(String owner, String name, Class<?> result, Class<?>... args) {
        try {
            return MethodHandles.publicLookup()
                .findStatic(Class.forName(PACKAGE + owner), name, MethodType.methodType(result, args));
        } catch (ClassNotFoundException e) {
            return null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Esta versão do Et Futurum Requiem não tem " + owner + "." + name, e);
        }
    }

    /** Chance, de 0 a 100, de o item subir o nível da composteira. Acima de 100 sobe mais de um. */
    public static int compostChance(ItemStack stack) {
        if (COMPOST_CHANCE == null || stack.isEmpty()) return 0;
        try {
            return (int) COMPOST_CHANCE.invokeExact(stack);
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    /** Põe um item na composteira, com o som e o nível novo. Não tira o item da pilha. */
    public static void addToComposter(World level, BlockPos pos, ItemStack stack) {
        if (ADD_TO_COMPOSTER == null) return;
        try {
            boolean added = (boolean) ADD_TO_COMPOSTER.invokeExact(level, pos.getX(), pos.getY(), pos.getZ(), stack);
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }
}
