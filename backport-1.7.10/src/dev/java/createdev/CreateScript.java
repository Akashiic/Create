package createdev;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.WorldServer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.capabilities.Capabilities;
import com.akashic.modern.neoforge.common.util.FakePlayer;
import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.Property;
import com.mojang.authlib.GameProfile;

/**
 * Roteiro que mexe no Create de verdade. O mod de prova é compilado sem ele, então os blocos e itens vêm pelo nome e o
 * resto por reflexão. As posições são contadas a partir da pista, que fica acima de qualquer terreno.
 */
abstract class CreateScript extends EventScript {

    final WorldServer world;
    final FakePlayer player;
    final int x;
    final int y;
    final int z;

    CreateScript(MinecraftServer server, int floor, int dz) {
        world = server.worldServerForDimension(0);
        x = world.getSpawnPoint().posX;
        y = floor;
        z = world.getSpawnPoint().posZ + dz;
        player = new FakePlayer(
            world,
            new GameProfile(UUID.fromString("4ab4b8f2-9e0c-4b7e-a0a0-0c7d1f2b3a4d"), "[Prova do Create]"));
        player.setPosition(x, y + 1, z);
    }

    /** Se o jar tem o Create. */
    static boolean hasCreate() {
        return BuiltInRegistries.BLOCK.get(new ResourceLocation("create:depot")) instanceof ModernBlock;
    }

    final BlockPos at(int dx, int dy, int dz) {
        return new BlockPos(x + dx, y + dy, z + dz);
    }

    /** Põe um bloco escrito como {@code create:creative_motor[facing=up]}. */
    final BlockState put(int dx, int dy, int dz, String text) {
        BlockState state = state(text);
        world.setBlockAndUpdate(at(dx, dy, dz), state);
        return state;
    }

    static BlockState state(String text) {
        int open = text.indexOf('[');
        String name = open < 0 ? text : text.substring(0, open);
        Block block = BuiltInRegistries.BLOCK.get(new ResourceLocation(name));
        if (block == null || block == Blocks.air) throw new IllegalArgumentException("Bloco desconhecido: " + name);
        BlockState state = BlockState.of(block);
        if (open < 0) return state;
        for (String pair : text.substring(open + 1, text.length() - 1)
            .split(",")) {
            String[] kv = pair.split("=");
            state = with(state, ((ModernBlock) block).getStateDefinition().getProperty(kv[0]), kv[1]);
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value) {
        return state.setValue(property, property.getValue(value).orElseThrow());
    }

    final BlockState stateAt(int dx, int dy, int dz) {
        return world.getBlockState(at(dx, dy, dz));
    }

    /** Valor de uma propriedade do bloco, como texto. */
    final String property(int dx, int dy, int dz, String name) {
        BlockState state = stateAt(dx, dy, dz);
        Property<?> property = ((ModernBlock) state.getBlock()).getStateDefinition().getProperty(name);
        return String.valueOf(state.getValue(property)).toLowerCase(java.util.Locale.ROOT);
    }

    @SuppressWarnings("unchecked")
    final <T extends TileEntity> T be(int dx, int dy, int dz) {
        return (T) world.getTileEntity(x + dx, y + dy, z + dz);
    }

    /** Para usar a entidade de bloco como inventário ou tanque sem passar por uma variável. */
    @SuppressWarnings("unchecked")
    static <T> T cast(Object value) {
        return (T) value;
    }

    static Item item(String name) {
        Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(name));
        if (item == null) throw new IllegalArgumentException("Item desconhecido: " + name);
        return item;
    }

    static ItemStack stack(String name, int count) {
        return new ItemStack(item(name), count);
    }

    final void clear(int fromX, int toX, int fromY, int toY, int fromZ, int toZ) {
        for (int dy = toY; dy >= fromY; dy--) for (int dx = fromX; dx <= toX; dx++)
            for (int dz = fromZ; dz <= toZ; dz++) world.setBlock(x + dx, y + dy, z + dz, Blocks.air, 0, 3);
        for (Object e : world.getEntitiesWithinAABB(
            Entity.class,
            AxisAlignedBB.getBoundingBox(x + fromX - 2, 0, z + fromZ - 2, x + toX + 3, y + toY + 3, z + toZ + 3)))
            if (!(e instanceof net.minecraft.entity.player.EntityPlayer)) ((Entity) e).setDead();
    }

    /** Conta o item no que a máquina mostra aos outros blocos. */
    final int inside(int dx, int dy, int dz, Item item) {
        IItemHandler items = world.getCapability(Capabilities.ItemHandler.BLOCK, at(dx, dy, dz), (Direction) null);
        int n = 0;
        if (items != null) for (int i = 0; i < items.getSlots(); i++) {
            ItemStack stack = items.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() == item) n += stack.stackSize;
        }
        return n;
    }

    static int count(IInventory inventory, Item item) {
        int n = 0;
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() == item) n += stack.stackSize;
        }
        return n;
    }

    final int dropped(int dx, int dy, int dz, double radius, Item item) {
        int n = 0;
        for (Object e : world.getEntitiesWithinAABB(EntityItem.class, around(dx, dy, dz, radius))) {
            ItemStack stack = ((EntityItem) e).getEntityItem();
            if (!((EntityItem) e).isDead && stack.getItem() == item) n += stack.stackSize;
        }
        return n;
    }

    final AxisAlignedBB around(int dx, int dy, int dz, double radius) {
        double cx = x + dx + 0.5, cy = y + dy + 0.5, cz = z + dz + 0.5;
        return AxisAlignedBB
            .getBoundingBox(cx - radius, cy - radius, cz - radius, cx + radius, cy + radius, cz + radius);
    }

    final <T extends Entity> T spawn(T entity, double dx, double dy, double dz) {
        entity.setPosition(x + dx, y + dy, z + dz);
        world.spawnEntityInWorld(entity);
        return entity;
    }

    /** Clique direito na face de cima, a não ser que se diga outra. */
    final boolean rightClick(ItemStack held, int dx, int dy, int dz, Direction side) {
        player.inventory.setInventorySlotContents(player.inventory.currentItem, held);
        float px = 0.5F + side.getStepX() * 0.5F, py = 0.5F + side.getStepY() * 0.5F, pz = 0.5F + side.getStepZ() * 0.5F;
        return player.theItemInWorldManager
            .activateBlockOrUseItem(player, world, held, x + dx, y + dy, z + dz, side.get3DDataValue(), px, py, pz);
    }

    final ItemStack held() {
        return player.inventory.getCurrentItem();
    }

    // Reflexão

    static Class<?> type(String name) {
        try {
            return Class.forName("com.simibubi.create." + name);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Lê um campo, até de quem o herda. {@code target} pode ser a classe, para os estáticos. */
    @SuppressWarnings("unchecked")
    static <T> T get(Object target, String name) {
        for (Class<?> c = target instanceof Class<?> s ? s : target.getClass(); c != null; c = c.getSuperclass()) try {
            Field field = c.getDeclaredField(name);
            field.setAccessible(true);
            return (T) field.get(target);
        } catch (NoSuchFieldException e) {
            // Está em uma das classes mães.
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException("Sem o campo " + name + " em " + target);
    }

    /** Chama o método com este nome e número de argumentos. */
    @SuppressWarnings("unchecked")
    static <T> T call(Object target, String name, Object... args) {
        for (Class<?> c = target instanceof Class<?> s ? s : target.getClass(); c != null; c = c.getSuperclass())
            for (Method method : c.getDeclaredMethods()) {
                if (!method.getName()
                    .equals(name) || method.getParameterCount() != args.length || method.isBridge()) continue;
                try {
                    method.setAccessible(true);
                    return (T) method.invoke(target, args);
                } catch (IllegalArgumentException e) {
                    // Outro com o mesmo nome.
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(name, e.getCause() == null ? e : e.getCause());
                }
            }
        throw new IllegalStateException("Sem o método " + name + " em " + target);
    }
}
