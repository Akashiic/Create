package com.akashic.modern.world.inventory;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;

/** Tipo de menu. O servidor manda o número dele no registro, e o cliente cria o seu lado com {@link #create}. */
public class MenuType<T extends Container> {

    public static final MenuType<ChestMenu> GENERIC_9x1 = chest(1);
    public static final MenuType<ChestMenu> GENERIC_9x2 = chest(2);
    public static final MenuType<ChestMenu> GENERIC_9x3 = chest(3);
    public static final MenuType<ChestMenu> GENERIC_9x4 = chest(4);
    public static final MenuType<ChestMenu> GENERIC_9x5 = chest(5);
    public static final MenuType<ChestMenu> GENERIC_9x6 = chest(6);
    public static final MenuType<DispenserMenu> GENERIC_3x3 = register(
        "generic_3x3",
        new MenuType<>((MenuSupplier<DispenserMenu>) DispenserMenu::new));

    public static final MenuType<LecternMenu> LECTERN = register(
        "lectern",
        new MenuType<>((MenuSupplier<LecternMenu>) (id, inventory) -> new LecternMenu(id)));

    private final Factory<T> factory;

    public MenuType(MenuSupplier<T> constructor) {
        this((Factory<T>) (id, inventory, extra) -> constructor.create(id, inventory));
    }

    public MenuType(Factory<T> factory) {
        this.factory = factory;
    }

    private static MenuType<ChestMenu> chest(int rows) {
        MenuType<?>[] self = new MenuType<?>[1];
        MenuType<ChestMenu> type = new MenuType<>(
            (MenuSupplier<ChestMenu>) (id, inventory) -> new ChestMenu(self[0], id, inventory, rows));
        self[0] = type;
        return register("generic_9x" + rows, type);
    }

    private static <T extends Container> MenuType<T> register(String name, MenuType<T> type) {
        return Registry.register(BuiltInRegistries.MENU, new ResourceLocation(name), type);
    }

    /** O tipo registrado com o nome dado, ou {@code null}. */
    public static MenuType<?> byName(ResourceLocation name) {
        return BuiltInRegistries.MENU.get(name);
    }

    public T create(int id, InventoryPlayer inventory) {
        return create(id, inventory, null);
    }

    /** @param extra o que o servidor escreveu ao abrir */
    public T create(int id, InventoryPlayer inventory, RegistryFriendlyByteBuf extra) {
        return factory.create(id, inventory, extra);
    }

    @Override
    public String toString() {
        return "MenuType[" + BuiltInRegistries.MENU.getKey(this) + "]";
    }

    @FunctionalInterface
    public interface MenuSupplier<T extends Container> {

        T create(int id, InventoryPlayer inventory);
    }

    @FunctionalInterface
    public interface Factory<T extends Container> {

        T create(int id, InventoryPlayer inventory, RegistryFriendlyByteBuf extra);
    }
}
